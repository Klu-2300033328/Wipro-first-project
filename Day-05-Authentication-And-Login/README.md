# Day 05 — Session Authentication & Login Page

## What Was Covered
- Added the `AppUser` JPA entity (`users` table) and `AppUserRepository` with `@JsonIgnore` on `passwordHash`.
- Implemented `PasswordHasher` using salted `PBKDF2WithHmacSHA256` (65,536 iterations, 16-byte random salt) and constant-time hash verification (`MessageDigest.isEqual`).
- Built `AuthController` (`/api/auth/login`, `/api/auth/register`, `/api/auth/logout`, `/api/auth/me`) using server-side `HttpSession` with `request.changeSessionId()` for session fixation protection.
- Added `AuthFilter` to redirect unauthenticated visits to `/` or `/index.html` to `/login.html`, redirect signed-in visits to `/login.html` back to `/`, guard `/app.js` and `/api/students/**` with `401 Unauthorized`, and prevent cached back-navigation with `Cache-Control: no-store`.
- Built the matching split-layout login/register page (`login.html` / `login.js`) with Sign in / Create account tabs, field-level validation, password show/hide toggle, and a one-click demo admin fill button.
- Verified end-to-end auth flow (`302` redirect when logged out, `401` on unauthorized API access and wrong password, `200` on login/`/me`/`/api/students`/`/`, `204` on logout, `401` post-logout).

## Files Included
- `src/main/java/com/example/studentmanagement/model/AppUser.java`
- `src/main/java/com/example/studentmanagement/repository/AppUserRepository.java`
- `src/main/java/com/example/studentmanagement/security/PasswordHasher.java`
- `src/main/java/com/example/studentmanagement/security/AuthFilter.java`
- `src/main/java/com/example/studentmanagement/controller/AuthController.java`
- `src/main/resources/static/login.html`
- `src/main/resources/static/login.js`

## Demo Credentials
- **Email:** `admin@campus.edu`
- **Password:** `admin123`

## Screenshots
Place login page and authenticated dashboard screenshots inside `screenshots/`.

## Running the Full App
From the repository root:
```bash
cd student-management
mvn spring-boot:run
```
Open `http://localhost:8080` (redirects automatically to `/login.html`).
