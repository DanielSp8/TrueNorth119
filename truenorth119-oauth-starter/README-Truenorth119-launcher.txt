TrueNorth119 one-command local launcher (Windows Git Bash)
========================================================

1. Make sure MySQL Server is running.
2. Copy start-truenorth119.sh into your existing truenorth119-oauth-starter folder,
   at the SAME LEVEL as the truenorth119-auth, truenorth119-api, and
   truenorth119-web subfolders.
3. Stop any existing copies of the auth, API, or React services before launching.
4. Open Git Bash in the truenorth119-oauth-starter folder.
5. Execute:

   bash start-truenorth119.sh

6. Enter your MySQL passwords when prompted. Neither password is displayed.
   If you installed the registration upgrade, the auth-server user is normally
   truenorth_auth. The application API user is normally truenorth_app.
7. The script builds the two Java applications, installs frontend dependencies
   if needed, starts OAuth2 on port 9000, the API on port 8080, and React on
   port 5173. It checks that each service responds before continuing.
8. Visit http://127.0.0.1:5173/ to use the application.
   If you installed the registration upgrade, you can create accounts at
   http://127.0.0.1:9000/register.
9. Keep Git Bash open. Press Ctrl+C to stop services started by the script.

If something fails, see the logs in:
   .truenorth119-logs/auth.log
   .truenorth119-logs/api.log
   .truenorth119-logs/web.log

The script does not write your database passwords to disk. It stores service
logs in the project folder; add the following line to your project .gitignore:

   .truenorth119-logs/

If a port is already in use, stop the original process before starting the
launcher. For local development only; do not deploy this startup pattern to a
public server.

Notes:
- Requires Java 21, Maven, Node.js, npm, curl, and the installed project.
- If the original demo version is installed instead of the database-backed
  registration upgrade, the script prompts for DEMO_PASSWORD instead.
- Environment variables DB_USERNAME and AUTH_DB_USERNAME can override the
  default database usernames if you customized them.
- The build uses `mvn -q -DskipTests package` for the two Java services; run
  your test suite separately as part of development.
