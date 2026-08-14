# 🔐 CloudVault — Auth Service

The **Auth Service** is responsible for authentication and authorization in CloudVault.

It manages users, passwords, roles, login, JWT-based authentication, and access control.

---

## 🎯 Responsibility

The Auth Service will handle:

* User registration
* User login
* Password hashing using BCrypt
* JWT token generation
* JWT token validation
* Role-based authorization
* User identity management
* Authentication-related exceptions
* Security configuration

The service should **not** handle file uploads, file metadata, file sharing, or notifications.

---

## 🏗️ Current Architecture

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
│       │       │   └── UserResponse.java
│       │       │
│       │       ├── entity
│       │       │   └── User.java
│       │       │
│       │       ├── repository
│       │       │   └── UserRepository.java
│       │       │
│       │       └── service
│       │           └── AuthService.java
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

Passwords must **never be stored as plain text**.

Always use:

```java
passwordEncoder.encode(password)
```

for storing passwords.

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

Password must **not** be returned in the response.

---

## 2. Login

### Status

🚧 To be implemented.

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

Expected response:

```json
{
  "accessToken": "JWT_TOKEN",
  "tokenType": "Bearer"
}
```

---

# 🔐 Security

Spring Security is already configured.

Current development configuration allows requests:

```java
.anyRequest().permitAll()
```

This is temporary.

The final implementation should use:

```text
Register
   ↓
Validate Request
   ↓
Check Email
   ↓
Hash Password
   ↓
Save User
```

Login:

```text
Login Request
     ↓
Find User by Email
     ↓
Compare Password
     ↓
Generate JWT
     ↓
Return Token
```

---

# 🔑 JWT Authentication

JWT authentication will be added to this service.

Required components:

```text
security
│
├── JwtService
├── JwtAuthenticationFilter
└── CustomUserDetailsService
```

### JWT Flow

```text
User
 ↓
Login
 ↓
Auth Service
 ↓
Validate Credentials
 ↓
Generate JWT
 ↓
Client
```

For protected APIs:

```text
Client
 ↓
Authorization: Bearer <JWT>
 ↓
JWT Filter
 ↓
Validate Token
 ↓
Extract User
 ↓
Authorize Request
```

---

# 👥 Roles

Initial roles:

```text
USER
ADMIN
```

Future roles can be added if required.

Example:

```text
USER
 ├── Upload files
 ├── Download own files
 └── Share files

ADMIN
 ├── User management
 └── System administration
```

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

Hibernate currently manages schema development using:

```properties
spring.jpa.hibernate.ddl-auto=update
```

For production, database migrations should eventually be handled using **Flyway or Liquibase**.

---

# 🧩 Validation

Registration requests must validate:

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

Future password policy should enforce:

* Minimum length
* Uppercase character
* Lowercase character
* Number
* Special character

---

# ⚠️ Exception Handling

Current duplicate-email handling is temporary:

```java
throw new RuntimeException("Email already registered");
```

This should be replaced with custom exceptions.

Planned structure:

```text
exception
│
├── EmailAlreadyExistsException
├── UserNotFoundException
├── InvalidCredentialsException
└── GlobalExceptionHandler
```

Example response:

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

The following work is planned for this service:

### Authentication

* [x] User registration
* [x] Request validation
* [x] Password BCrypt hashing
* [x] Email uniqueness check
* [x] User response DTO
* [ ] Login API
* [ ] Password verification
* [ ] JWT generation
* [ ] JWT validation
* [ ] JWT authentication filter
* [ ] Custom UserDetailsService
* [ ] Refresh tokens
* [ ] Logout/token invalidation strategy

### Authorization

* [x] Role field
* [ ] Role-based authorization
* [ ] `USER` role
* [ ] `ADMIN` role
* [ ] Protected endpoints

### Error Handling

* [ ] Custom exceptions
* [ ] Global exception handler
* [ ] Standard API error response

### Security Hardening

* [ ] Password policy
* [ ] Rate limiting for login
* [ ] Brute-force protection
* [ ] Account lock strategy
* [ ] Secure JWT configuration
* [ ] CORS configuration
* [ ] Production security configuration

### Testing

* [ ] Registration unit tests
* [ ] Login unit tests
* [ ] Repository tests
* [ ] Controller tests
* [ ] Security tests
* [ ] Integration tests with PostgreSQL/Testcontainers

---

# 🧪 Testing

For registration:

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

Build only Auth Service:

```powershell
docker compose up -d --build auth-service
```

View logs:

```powershell
docker compose logs --tail 50 auth-service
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
7. Use custom exceptions instead of generic `RuntimeException`.
8. Keep authentication logic inside Auth Service.
9. Do not directly modify another service's database tables.
10. Add tests for new authentication functionality.

---

# 🔄 Expected Layered Architecture

```text
Controller
    ↓
Service
    ↓
Repository
    ↓
PostgreSQL
```

For security:

```text
Request
   ↓
Controller
   ↓
AuthService
   ↓
PasswordEncoder / JWT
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

Example:

```text
feat(auth): implement login endpoint
feat(auth): add JWT authentication
fix(auth): handle duplicate email
test(auth): add registration tests
```

---

# 🎯 Goal of Auth Service

The final Auth Service should provide a secure authentication system for all CloudVault services.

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
