#!/usr/bin/env bash
# TrueNorth119 local development launcher (Git Bash / Windows)
# Place this file beside truenorth119-auth, truenorth119-api, and truenorth119-web.
# Starts auth (9000), API (8080), and React/Vite (5173) in ONE terminal.
# Ctrl+C stops the processes started by this script.

set -Eeuo pipefail
umask 077

ROOT="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
AUTH_DIR="$ROOT/truenorth119-auth"
API_DIR="$ROOT/truenorth119-api"
WEB_DIR="$ROOT/truenorth119-web"
LOG_DIR="$ROOT/.truenorth119-logs"
PIDS=()
NAMES=()

fail() { printf '\nERROR: %s\n' "$*" >&2; exit 1; }

cleanup() {
    trap - EXIT INT TERM
    if ((${#PIDS[@]})); then
        printf '\nStopping TrueNorth119 services...\n'
        local i
        for ((i=${#PIDS[@]}-1; i>=0; i--)); do
            kill "${PIDS[i]}" 2>/dev/null || true
        done
        for ((i=${#PIDS[@]}-1; i>=0; i--)); do
            wait "${PIDS[i]}" 2>/dev/null || true
        done
        printf 'Stopped.\n'
    fi
}
trap cleanup EXIT
trap 'exit 130' INT
trap 'exit 143' TERM

[[ -f "$AUTH_DIR/pom.xml" ]] || fail "Cannot find $AUTH_DIR/pom.xml. Put this script in your truenorth119-oauth-starter folder."
[[ -f "$API_DIR/pom.xml" ]] || fail "Cannot find $API_DIR/pom.xml."
[[ -f "$WEB_DIR/package.json" ]] || fail "Cannot find $WEB_DIR/package.json."
for cmd in java mvn node npm curl; do
    command -v "$cmd" >/dev/null 2>&1 || fail "Missing command: $cmd. Install it and restart Git Bash."
done

# Prevent port collisions with previously started copies of the app.
port_in_use() {
    curl --silent --output /dev/null --connect-timeout 1 --max-time 2 "http://127.0.0.1:$1/" 2>/dev/null
}
for port in 9000 8080 5173; do
    if port_in_use "$port"; then
        fail "Port $port is already serving HTTP. Stop the existing app (Ctrl+C in its terminal) before using this launcher."
    fi
done

mkdir -p "$LOG_DIR"
printf '\nTrueNorth119 local launcher\nProject: %s\n\n' "$ROOT"
printf 'Make sure MySQL Server is running.\n'

# Support both the newer MySQL-backed registration upgrade and the original demo version.
if grep -q 'AUTH_DB_USERNAME' "$AUTH_DIR/src/main/resources/application.yml"; then
    AUTH_MODE='database'
    AUTH_USER="${AUTH_DB_USERNAME:-truenorth_auth}"
    AUTH_PASS="${AUTH_DB_PASSWORD:-}"
    if [[ -z "$AUTH_PASS" ]]; then
        read -r -s -p "MySQL password for auth user ($AUTH_USER): " AUTH_PASS
        printf '\n'
    fi
    [[ -n "$AUTH_PASS" ]] || fail 'Authorization database password cannot be empty.'
else
    AUTH_MODE='demo'
    DEMO_PASS="${DEMO_PASSWORD:-}"
    if [[ -z "$DEMO_PASS" ]]; then
        read -r -s -p 'Local demo login password: ' DEMO_PASS
        printf '\n'
    fi
    [[ -n "$DEMO_PASS" ]] || fail 'Demo password cannot be empty.'
    printf 'NOTE: Your auth module appears to use the original demo account.\n'
fi

API_USER="${DB_USERNAME:-truenorth_app}"
API_PASS="${DB_PASSWORD:-}"
if [[ -z "$API_PASS" ]]; then
    read -r -s -p "MySQL password for app user ($API_USER): " API_PASS
    printf '\n'
fi
[[ -n "$API_PASS" ]] || fail 'Application database password cannot be empty.'

printf '\nBuilding the Java services (tests skipped for this local launch)...\n'
(cd "$AUTH_DIR" && mvn -q -DskipTests package) || fail 'Auth build failed. Run cd truenorth119-auth && mvn package to see the error.'
(cd "$API_DIR" && mvn -q -DskipTests package) || fail 'API build failed. Run cd truenorth119-api && mvn package to see the error.'

if [[ ! -f "$WEB_DIR/node_modules/vite/bin/vite.js" ]]; then
    printf '\nInstalling React dependencies...\n'
    (cd "$WEB_DIR" && npm install) || fail 'npm install failed in truenorth119-web.'
fi

find_jar() {
    local folder="$1" file
    for file in "$folder"/target/*.jar; do
        [[ -f "$file" ]] || continue
        case "$file" in
            */original-*|*-sources.jar|*-javadoc.jar|*-tests.jar) continue ;;
        esac
        printf '%s\n' "$file"
        return 0
    done
    return 1
}
AUTH_JAR="$(find_jar "$AUTH_DIR")" || fail 'No runnable auth JAR was created.'
API_JAR="$(find_jar "$API_DIR")" || fail 'No runnable API JAR was created.'

# Run each service with ONLY the environment variables it needs.
printf '\nStarting OAuth2 server on port 9000...\n'
if [[ "$AUTH_MODE" == database ]]; then
    (
        cd "$AUTH_DIR"
        export AUTH_DB_USERNAME="$AUTH_USER" AUTH_DB_PASSWORD="$AUTH_PASS"
        exec java -jar "$AUTH_JAR"
    ) > "$LOG_DIR/auth.log" 2>&1 &
else
    (
        cd "$AUTH_DIR"
        export DEMO_PASSWORD="$DEMO_PASS"
        exec java -jar "$AUTH_JAR"
    ) > "$LOG_DIR/auth.log" 2>&1 &
fi
AUTH_PID=$!
PIDS+=("$AUTH_PID"); NAMES+=("auth")

wait_for_url() {
    local label="$1" url="$2" expected="$3" pid="$4" log="$5"
    local attempt status
    for ((attempt=0; attempt<120; attempt++)); do
        if ! kill -0 "$pid" 2>/dev/null; then
            printf '\n%s exited before becoming ready. Last log lines:\n' "$label" >&2
            tail -n 35 "$log" >&2 || true
            return 1
        fi
        status="$(curl --silent --output /dev/null --write-out '%{http_code}' --connect-timeout 1 --max-time 2 "$url" 2>/dev/null || true)"
        if [[ "$status" == "$expected" ]]; then
            printf '  %s is ready (HTTP %s).\n' "$label" "$status"
            return 0
        fi
        sleep 1
    done
    printf '\n%s did not respond as expected. Last log lines:\n' "$label" >&2
    tail -n 35 "$log" >&2 || true
    return 1
}

wait_for_url 'OAuth2 server' 'http://127.0.0.1:9000/.well-known/openid-configuration' 200 "$AUTH_PID" "$LOG_DIR/auth.log" || fail 'OAuth2 server could not start.'

printf 'Starting Spring Boot API on port 8080...\n'
(
    cd "$API_DIR"
    export DB_USERNAME="$API_USER" DB_PASSWORD="$API_PASS"
    exec java -jar "$API_JAR"
) > "$LOG_DIR/api.log" 2>&1 &
API_PID=$!
PIDS+=("$API_PID"); NAMES+=("api")
wait_for_url 'Spring Boot API' 'http://127.0.0.1:8080/api/me' 401 "$API_PID" "$LOG_DIR/api.log" || fail 'Spring Boot API could not start.'

printf 'Starting React frontend on port 5173...\n'
(
    cd "$WEB_DIR"
    exec node ./node_modules/vite/bin/vite.js --host 127.0.0.1 --port 5173 --strictPort
) > "$LOG_DIR/web.log" 2>&1 &
WEB_PID=$!
PIDS+=("$WEB_PID"); NAMES+=("web")
wait_for_url 'React frontend' 'http://127.0.0.1:5173/' 200 "$WEB_PID" "$LOG_DIR/web.log" || fail 'React frontend could not start.'

printf '\n============================================\n'
printf 'TrueNorth119 is running!\n'
printf '  React:    http://127.0.0.1:5173/\n'
printf '  Register: http://127.0.0.1:9000/register  (if registration upgrade is installed)\n'
printf '  API:      http://127.0.0.1:8080/api/me\n'
printf '  Logs:     %s\n' "$LOG_DIR"
printf '============================================\n'
printf 'Leave this Git Bash window open. Press Ctrl+C to stop all three services.\n\n'

# Opens the React page on Windows; harmless if explorer.exe is unavailable.
if command -v explorer.exe >/dev/null 2>&1; then
    explorer.exe 'http://127.0.0.1:5173/' >/dev/null 2>&1 || true
fi

# Watch for unexpected shutdowns while keeping all services attached to this launcher.
while true; do
    sleep 2
    for i in "${!PIDS[@]}"; do
        if ! kill -0 "${PIDS[i]}" 2>/dev/null; then
            printf '\n%s stopped unexpectedly. See %s/%s.log\n' "${NAMES[i]}" "$LOG_DIR" "${NAMES[i]}" >&2
            tail -n 20 "$LOG_DIR/${NAMES[i]}.log" >&2 || true
            exit 1
        fi
    done
done
