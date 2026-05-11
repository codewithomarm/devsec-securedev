# secure-demo-api

Spring Boot REST API — educational project demonstrating the contrast between the insecure PHP app and a production-grade secure implementation.

---

## Stack

| Layer | Technology |
|-------|-----------|
| Language | Java 21 |
| Framework | Spring Boot 3.3 |
| Security | Spring Security + JWT (jjwt 0.12) |
| Validation | Jakarta Bean Validation (Hibernate Validator) |
| Sanitization | OWASP Java HTML Sanitizer |
| ORM | Spring Data JPA + Hibernate |
| Database | PostgreSQL 16 |
| Container | Docker + Docker Compose |

---

## Quick Start (WSL2 + Docker)

```bash
# 1. Clone / place the project
cd secure-demo-api

# 2. Start everything (builds the image + starts Postgres)
docker compose up --build

# 3. API is available at http://localhost:8080
```

> **Note:** The Angular frontend runs separately on `http://localhost:4200`.

---

## API Endpoints

### Public

| Method | Path | Body | Description |
|--------|------|------|-------------|
| POST | `/api/auth/register` | `RegisterRequest` | Create account → returns JWT |
| POST | `/api/auth/login` | `LoginRequest` | Login → returns JWT |

### Protected (requires `Authorization: Bearer <token>`)

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/user/me` | Returns `{ username }` for the home page |
| POST | `/api/user/logout` | Acknowledges logout (client discards token) |

### Request / Response shapes

**RegisterRequest**
```json
{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "Secret1!"
}
```

**LoginRequest**
```json
{
  "username": "john_doe",
  "password": "Secret1!"
}
```

**AuthResponse** (201 / 200)
```json
{
  "token": "<JWT>",
  "username": "john_doe"
}
```

**ErrorResponse** (4xx / 5xx)
```json
{
  "status": 422,
  "message": "Validation failed",
  "timestamp": "2024-10-01T12:00:00Z",
  "fieldErrors": {
    "username": "Username may only contain letters, digits, underscores and hyphens",
    "password": "Password must contain at least one uppercase letter..."
  }
}
```

---

## The Three Security Practices

### 1. Input Validation

**Where:** `RegisterRequest.java`, `LoginRequest.java`, `AppUserRepository.java`

- Jakarta Bean Validation annotations (`@NotBlank`, `@Size`, `@Pattern`, `@Email`) reject non-conforming input **before** it reaches the service or database layer.
- The `@Pattern` on `username` is an **allow-list**: only `[a-zA-Z0-9_\-]` are permitted, blocking SQL injection characters and HTML/script tags at the gate.
- Spring Data JPA generates **parameterized PreparedStatements** — user input is never concatenated into SQL strings (eliminates SQL injection structurally).
- The controller uses `@Valid` to trigger validation; on failure Spring throws `MethodArgumentNotValidException` which is handled by `GlobalExceptionHandler`.

### 2. Sanitization

**Where:** `SanitizationService.java`

- Every string field passes through the OWASP Java HTML Sanitizer before persistence.
- The policy is **allow-nothing** — all HTML tags and attributes are stripped. Result is always plain text.
- `email` is additionally normalised to lowercase to prevent duplicate registrations.
- Passwords are intentionally **not** sanitized — only hashed with BCrypt (sanitizing passwords could silently drop legitimate special characters).
- Angular's template engine provides a third layer of output encoding on the frontend.

### 3. Error Handling

**Where:** `GlobalExceptionHandler.java`, `JwtService.java`, `AuthService.java`, `application.yml`

- `application.yml` sets `include-stacktrace: never` and `include-exception: false` — Spring Boot's auto-config never emits stack traces.
- `GlobalExceptionHandler` is a `@RestControllerAdvice` that catches every exception and maps it to a structured `ErrorResponse` JSON body. The client always receives `{ status, message, timestamp }`.
- Internal exception details (SQL state, class names, jjwt messages) are **logged server-side only** and never forwarded to the client.
- Login returns a generic `"Invalid credentials"` on any failure — it never reveals whether the username or password was wrong (prevents user-enumeration).
- Unexpected exceptions (`Exception.class` handler) log the full stack trace server-side but return only `"An unexpected error occurred"` to the client.

---

## Database Schema

```sql
CREATE TABLE app_user (
    id            UUID         NOT NULL DEFAULT gen_random_uuid(),
    username      VARCHAR(30)  NOT NULL,
    email         VARCHAR(254) NOT NULL,
    password_hash VARCHAR(72)  NOT NULL,
    CONSTRAINT pk_app_user PRIMARY KEY (id),
    CONSTRAINT uq_app_user_username UNIQUE (username),
    CONSTRAINT uq_app_user_email    UNIQUE (email)
);
```

**Security notes:**
- UUID primary key — no sequential integer that leaks record count or enables ID enumeration.
- `password_hash` — only the BCrypt hash is stored; plain-text password never touches the database.
- Unique constraints at the DB level as a last line of defence (service layer checks first).

---

## Project Structure

```
src/main/java/com/securedemo/
├── SecureDemoApiApplication.java
├── config/
│   └── SecurityConfig.java          ← CORS, JWT filter chain, BCrypt bean
├── controller/
│   ├── AuthController.java          ← POST /api/auth/register, /login
│   └── UserController.java          ← GET /api/user/me, POST /api/user/logout
├── dto/
│   ├── request/
│   │   ├── RegisterRequest.java     ← Bean Validation (Practice 1)
│   │   └── LoginRequest.java
│   └── response/
│       ├── AuthResponse.java
│       ├── HomeResponse.java
│       └── ErrorResponse.java       ← Structured error envelope (Practice 3)
├── exception/
│   ├── Exceptions.java              ← Domain exception classes
│   └── GlobalExceptionHandler.java  ← Centralized error mapping (Practice 3)
├── model/
│   └── AppUser.java                 ← JPA entity
├── repository/
│   └── AppUserRepository.java       ← Parameterized queries only
├── security/
│   ├── JwtService.java              ← Token generation + validation
│   ├── JwtAuthenticationFilter.java ← Request-level JWT processing
│   └── UserDetailsServiceImpl.java  ← Spring Security bridge
└── service/
    ├── AuthService.java             ← Register + login logic (all 3 practices)
    ├── UserService.java             ← Home page data
    └── SanitizationService.java     ← OWASP sanitizer (Practice 2)
```