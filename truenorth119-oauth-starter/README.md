# TrueNorth119: registration and persistent login upgrade

**Purpose:** Upgrade the original working `truenorth119-oauth-starter` (Spring Boot 4.1.2, Java 21, React and MySQL). This ZIP contains **changed/new files only**; it is **not** a standalone complete project. The `truenorth119-api` module is unchanged.

## 0. Protect your progress
Back up or commit the current working project before copying files. Do not overwrite customizations blindly; compare changes. Never commit account passwords, MySQL credentials, session cookies or JWTs.

## 1. Create the auth database in Workbench
Run `database/003_auth_accounts.sql` once with an admin MySQL account. It creates a separate `truenorth119_auth` database so your existing `truenorth119` data stays untouched. Then, using your administrative connection, create a MySQL user (choose a unique strong password):

```sql
CREATE USER 'truenorth_auth'@'localhost' IDENTIFIED BY 'CHOOSE-A-STRONG-PASSWORD';
GRANT SELECT, INSERT, UPDATE ON truenorth119_auth.* TO 'truenorth_auth'@'localhost';
```

If user exists already, `ALTER USER ... IDENTIFIED BY ...` instead of CREATE USER. Run these commands privately; do not commit a script with the real password.

## 2. Copy files into existing starter
Copy the included `truenorth119-auth/` files over the matching paths in your project:

- `truenorth119-auth/pom.xml` (new JDBC, MySQL, Thymeleaf, Validation dependencies)
- `truenorth119-auth/src/main/resources/application.yml` (new auth DB connection)
- `truenorth119-auth/src/main/java/com/truenorth119/auth/SecurityConfig.java` (MySQL-backed UserDetailsService; keeps OAuth2 registered clients and PKCE; adds stable UUID subject)
- `truenorth119-auth/src/main/java/com/truenorth119/auth/RegistrationForm.java` (new)
- `truenorth119-auth/src/main/java/com/truenorth119/auth/RegistrationController.java` (new)
- `truenorth119-auth/src/main/resources/templates/register.html` (new)
- `truenorth119-auth/src/main/resources/templates/registration-success.html` (new)

Optional: copy `truenorth119-web/src/main.jsx`, or add a link to `http://127.0.0.1:9000/register` to your existing React sign-in screen manually. The REST API does not change.

## 3. Run in Git Bash
From your existing `truenorth119-auth` directory:

```bash
export AUTH_DB_USERNAME="truenorth_auth"
read -r -s -p "Authorization DB password: " AUTH_DB_PASSWORD
echo
export AUTH_DB_PASSWORD
mvn clean spring-boot:run
```

Keep the terminal running. In a browser open `http://127.0.0.1:9000/register`.

## 4. Register a user
Create a username (3–30 lowercase letters/digits/underscores), email and unique password (12–72 chars and at most 72 UTF-8 bytes). After registration, follow the link to React. Click **Sign in** and use the new username and password. The `demo` user no longer exists.

## 5. Verify persistence and API
Run in MySQL Workbench:

```sql
SELECT subject_id, username, email, enabled, created_at
FROM truenorth119_auth.auth_accounts;
```

The actual password is stored as a BCrypt hash in `password_hash`. Do not display hashes in logs or web responses. If React is already running, refresh it. Log out of the existing demo session before logging in again. If needed clear the local React session in browser dev tools (not necessary if signout works). Your auth signing keys still rotate when the auth server restarts, so old tokens expire/are invalidated.

Start the API in its own terminal as before (it still uses `DB_USERNAME` and `DB_PASSWORD`, which are different from the new `AUTH_DB_...` credentials), then use **Create / load MySQL profile**. The new auth JWT has a stable UUID `sub`, and the `users` profile is matched by `auth_issuer` + `auth_subject` as before.

## 6. What is and isn't complete
- Included: signup form with validation and CSRF; unique MySQL accounts; BCrypt password hashes; login against MySQL; stable `sub` UUID; private auth DB.
- Not included: verified email; password reset; MFA; login/registration rate limiting; persistent OAuth2 authorizations/client registrations; persistent signing keys; real account deletion; password-change UI; audit logs; production HTTPS; backend-for-frontend for web; mobile client registration. This is **local development only** and not safe to expose publicly.
- Database scripts are plain SQL as requested; no Flyway or other migration tool.

If compilation fails, share the earliest Maven error, not just BUILD FAILURE. The package has been reviewed against Spring Security 7.1 docs, but the Java services could not be compiled inside this environment (Maven dependencies unavailable).

Official references:
https://docs.spring.io/spring-security/reference/7.1/servlet/authentication/passwords/jdbc.html
https://docs.spring.io/spring-security/reference/7.1/servlet/authentication/passwords/form.html
https://docs.spring.io/spring-security/reference/7.1/servlet/oauth2/authorization-server/core-model-components.html
