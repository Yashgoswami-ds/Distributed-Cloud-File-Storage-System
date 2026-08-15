# 🔐 CloudVault — Auth Service

The **Auth Service** is responsible for authentication and authorization in CloudVault.

It manages users, passwords, roles, login, JWT-based authentication, and access control.

---

## 🎯 Responsibilities

The Auth Service handles:

* User registration
* User login
* Password hashing using BCrypt
* JWT token generation
* JWT token validation
* JWT authentication filter
* User identity management
* Role management
* Authentication and security configuration

The service does **not** handle file uploads, file metadata, file sharing, or notifications.

---

# 🏗️ Current Architecture

```text
auth-service
│
├── src
│   └── main
│       ├── java
│       │   └── com.cloudvault.auth
│       │       │
│       │       ├── config
│       │       │   └── SecurityConfig.java
│       │       │
│       │       ├── controller
│       │       │   └── AuthController.java
│       │       │
│       │       ├── dto
│       │       │   ├── RegisterRequest.java
│       │       │   ├── LoginRequest.java
│       │       │   ├── AuthResponse.java
│       │       │   └── UserResponse.java
│       │       │
│       │       ├── entity
│       │       │   └── User.java
│       │       │
│       │       ├── repository
│       │       │   └── UserRepository.java
│       │       │
│       │       ├── security
│       │       │   └── JwtAuthenticationFilter.java
│       │       │
│       │       └── service
│       │           ├── AuthService.java
│       │           └── JwtService.java
│       │
│       └── resources
│           └── application.properties
│
├── Dockerfile
└── pom.xml
```

---

# 👤 User Entity

Users are stored in PostgreSQL.

Current structure:

```text
User
├── id
├── name
├── email
├── password
└── role
```

Example:

```text
id       → 1
name     → Yash
email    → yash@example.com
password → BCrypt hashed password
role     → USER
```

### Important

Passwords must **never** be stored as plain text.

Passwords are stored using:

```java
passwordEncoder.encode(password)
```

Passwords are also never returned through API responses.

---

# 📡 API Endpoints

## 1. Register User

```http
POST /api/auth/register
```

Request:

```json
{
  "name": "Yash",
  "email": "yash@example.com",
  "password": "Yash@12345"
}
```

Expected response:

```http
201 Created
```

Example:

```json
{
  "id": 1,
  "name": "Yash",
  "email": "yash@example.com",
  "role": "USER"
}
```

Password is never returned.

---

## 2. Login

```http
POST /api/auth/login
```

Request:

```json
{
  "email": "yash@example.com",
  "password": "Yash@12345"
}
```

Example response:

```json
{
  "token": "JWT_TOKEN",
  "user": {
    "id": 1,
    "name": "Yash",
    "email": "yash@example.com",
    "role": "USER"
  }
}
```

The returned JWT must be sent with protected requests:

```http
Authorization: Bearer <JWT_TOKEN>
```

---

## 3. Get Current User

```http
GET /api/auth/me
```

Requires:

```http
Authorization: Bearer <JWT_TOKEN>
```

Example response:

```json
{
  "id": 1,
  "name": "Yash",
  "email": "yash@example.com",
  "role": "USER"
}
```

This endpoint has been tested successfully with JWT authentication.

---

# 🔐 Security

Spring Security is configured using stateless authentication.

Public endpoints:

```text
POST /api/auth/register
POST /api/auth/login
```

Protected endpoints require authentication:

```text
GET /api/auth/me
```

Current security flow:

```text
Register
   ↓
Validate Request
   ↓
Check Email
   ↓
Hash Password with BCrypt
   ↓
Save User
```

Login:

```text
Login Request
     ↓
Find User by Email
     ↓
Verify Password
     ↓
Generate JWT
     ↓
Return JWT + User
```

Protected API:

```text
Client
 ↓
Authorization: Bearer <JWT>
 ↓
JwtAuthenticationFilter
 ↓
Validate JWT
 ↓
Extract Email
 ↓
Authenticate Request
 ↓
Controller
```

---

# 🔑 JWT Authentication

JWT functionality is currently implemented.

Components:

```text
security
│
└── JwtAuthenticationFilter

service
│
└── JwtService
```

### JWT Responsibilities

`JwtService` handles:

* JWT generation
* Token expiration
* Token signing
* Token validation
* Email extraction

`JwtAuthenticationFilter`:

* Reads the `Authorization` header
* Extracts the Bearer token
* Validates the JWT
* Extracts the user's email
* Creates the Spring Security authentication
* Stores authentication in `SecurityContext`

---

# 👥 Roles

Current role:

```text
USER
```

The database/entity is designed to support roles.

Planned roles:

```text
USER
ADMIN
```

Future authorization:

```text
USER
 ├── Upload files
 ├── Download own files
 └── Share files

ADMIN
 ├── User management
 └── System administration
```

Role-based authorization will be implemented in a later phase.

---

# 🗄️ Database

Database:

```text
PostgreSQL
```

Database name:

```text
cloudvault
```

Table:

```text
users
```

Current columns:

```text
id
name
email
password
role
```

Hibernate manages the development schema using:

```properties
spring.jpa.hibernate.ddl-auto=update
```

For production, database migrations should eventually be handled using:

* Flyway
* Liquibase

---

# 🧩 Validation

Registration requests currently validate:

### Name

```java
@NotBlank
```

### Email

```java
@NotBlank
@Email
```

### Password

```java
@NotBlank
```

A stronger password policy will be added later.

Planned policy:

* Minimum length
* Uppercase character
* Lowercase character
* Number
* Special character

---

# ⚠️ Exception Handling

Basic exception handling currently exists through service-level exceptions.

For example, duplicate emails are currently detected before registration.

Current implementation:

```java
if (userRepository.existsByEmail(request.getEmail())) {
    throw new RuntimeException("Email already Registered");
}
```

### Planned improvement

Replace generic exceptions with custom exceptions:

```text
exception
│
├── EmailAlreadyExistsException
├── UserNotFoundException
├── InvalidCredentialsException
└── GlobalExceptionHandler
```

And return standardized error responses:

```json
{
  "timestamp": "2026-08-14T20:00:00Z",
  "status": 409,
  "error": "EMAIL_ALREADY_EXISTS",
  "message": "Email is already registered"
}
```

---

# 🚧 Remaining Work

The following features are planned for future development.

## Authentication

* [x] User registration
* [x] Request validation
* [x] Password BCrypt hashing
* [x] Email uniqueness check
* [x] User response DTO
* [x] Login API
* [x] Password verification
* [x] JWT generation
* [x] JWT validation
* [x] JWT authentication filter
* [ ] Custom UserDetailsService
* [ ] Refresh tokens
* [ ] Logout/token invalidation strategy

## Authorization

* [x] Role field
* [x] USER role
* [x] Protected endpoints
* [ ] ADMIN role
* [ ] Role-based authorization

## Error Handling

* [ ] Custom exceptions
* [ ] Global exception handler
* [ ] Standard API error response

## Security Hardening

* [ ] Password policy
* [ ] Rate limiting for login
* [ ] Brute-force protection
* [ ] Account lock strategy
* [ ] CORS configuration
* [ ] Production security configuration
* [ ] Secure JWT configuration improvements

## Testing

* [ ] Registration unit tests
* [ ] Login unit tests
* [ ] Repository tests
* [ ] Controller tests
* [ ] Security tests
* [ ] Integration tests
* [ ] PostgreSQL/Testcontainers tests

---

# 🧪 Testing

## Registration

```http
POST http://localhost:8081/api/auth/register
```

Example:

```json
{
  "name": "Test User",
  "email": "test@example.com",
  "password": "Test@12345"
}
```

Verify PostgreSQL:

```sql
SELECT id, name, email, password, role
FROM users;
```

The password should look similar to:

```text
$2a$10$...
```

It must never appear as:

```text
Test@12345
```

---

## Login

```http
POST http://localhost:8081/api/auth/login
```

After successful login, copy the returned JWT.

Use it for protected APIs:

```http
Authorization: Bearer <JWT_TOKEN>
```

---

## Protected Endpoint

```http
GET http://localhost:8081/api/auth/me
```

With:

```http
Authorization: Bearer <JWT_TOKEN>
```

Expected:

```http
200 OK
```

---

# 🐳 Docker

Auth Service runs on:

```text
8081
```

PostgreSQL runs inside Docker and is accessed by the service using:

```text
DB_HOST=postgres
DB_PORT=5432
```

### Build only Auth Service

```powershell
docker compose up -d --build auth-service
```

### View logs

```powershell
docker compose logs --tail 50 auth-service
```

### Check container status

```powershell
docker compose ps
```

---

# 🛠️ Development Rules

When working on Auth Service:

1. Do not store plain-text passwords.
2. Do not return passwords from APIs.
3. Use DTOs instead of exposing entities directly.
4. Controllers should contain minimal business logic.
5. Business logic belongs in the service layer.
6. Database access belongs in repositories.
7. Use custom exceptions instead of generic `RuntimeException` as the service matures.
8. Keep authentication logic inside Auth Service.
9. Do not directly modify another service's database tables.
10. Add tests for new authentication functionality.
11. Keep JWT secrets outside source code.
12. Use environment variables for production secrets and credentials.

---

# 🔄 Layered Architecture

Application flow:

```text
Controller
    ↓
Service
    ↓
Repository
    ↓
PostgreSQL
```

Security flow:

```text
Request
   ↓
Security Filter
   ↓
JWT Validation
   ↓
SecurityContext
   ↓
Controller
   ↓
Service
   ↓
Repository
   ↓
Database
```

---

# 🤝 For Contributors

Before adding a new feature:

```text
1. Understand the existing DTO
2. Check the entity
3. Check repository methods
4. Implement business logic in service
5. Expose API through controller
6. Add validation
7. Add exception handling
8. Add tests
9. Test locally
10. Commit changes
```

Use small, focused commits.

Examples:

```text
feat(auth): implement login endpoint
feat(auth): add JWT authentication
feat(auth): add protected user endpoint
fix(auth): handle duplicate email
test(auth): add registration tests
```

---

# 🎯 Goal of Auth Service

The final Auth Service will provide a secure identity and authentication layer for all CloudVault services.

```text
                 ┌─────────────────┐
                 │      Client     │
                 └────────┬────────┘
                          │
                          ▼
                 ┌─────────────────┐
                 │  Auth Service   │
                 ├─────────────────┤
                 │ Registration    │
                 │ Login           │
                 │ JWT             │
                 │ Authorization   │
                 └────────┬────────┘
                          │
                          ▼
                 ┌─────────────────┐
                 │   PostgreSQL    │
                 │     Users       │
                 └─────────────────┘
```

The Auth Service provides the identity layer that other CloudVault services will rely on for secure user authentication and authorization.
