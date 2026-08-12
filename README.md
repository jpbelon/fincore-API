# FinCore API

REST API for digital banking operations built with **Java 21 and Spring Boot**.

FinCore implements customer and bank account management, deposits, withdrawals, transfers, transaction history, JWT authentication, role-based authorization, automated tests, containerization with Docker and Continuous Integration with GitHub Actions.

---

## Features

* Customer management
* Bank account management
* Deposits and withdrawals
* Transfers between accounts
* Transaction history
* Transaction pagination, sorting and filtering
* Request validation
* Standardized API error responses
* User registration and login
* JWT authentication
* Role-based authorization
* Customer account ownership validation
* Administrative account blocking
* Password hashing with BCrypt
* OpenAPI / Swagger documentation
* Unit tests with JUnit
* Service tests with Mockito
* Docker containerization
* Docker Compose orchestration
* Continuous Integration with GitHub Actions

---

## Technologies

* Java 21
* Spring Boot
* Spring Web
* Spring Data JPA
* PostgreSQL
* Spring Security
* OAuth2 Resource Server
* JWT
* BCrypt
* Bean Validation
* JUnit 5
* Mockito
* Maven
* Docker
* Docker Compose
* OpenAPI
* Swagger UI
* Git
* GitHub
* GitHub Actions

---

## Architecture

FinCore follows a layered architecture where each layer has a specific responsibility.

### Architecture Diagram

```mermaid
flowchart TD
    Client["Client / Postman / Front-end"]
    Controller["Controller"]
    Service["Service"]
    Repository["Repository"]
    Database[("PostgreSQL")]

    Client -->|"HTTP Request"| Controller
    Controller --> Service
    Service --> Repository
    Repository --> Database

    Database --> Repository
    Repository --> Service
    Service --> Controller
    Controller -->|"HTTP Response / JSON"| Client
```

### Controller

Responsible for:

* receiving HTTP requests
* validating request data
* calling the appropriate service
* returning HTTP responses

### Service

Responsible for:

* application logic
* business rules
* coordinating domain objects
* interacting with repositories

### Repository

Responsible for:

* database access
* persistence
* queries

Repositories are implemented using Spring Data JPA.

### Domain

Contains the main business entities and business rules of the banking system.

### DTO

Request and response DTOs separate the external API contract from internal domain entities.

The request flow is:

```text
HTTP Request
     |
     v
Request DTO
     |
     v
Controller
     |
     v
Service
     |
     v
Domain
     |
     v
Repository
     |
     v
PostgreSQL
```

The response follows the opposite direction:

```text
PostgreSQL
     |
     v
Repository
     |
     v
Service
     |
     v
Response DTO
     |
     v
Controller
     |
     v
JSON Response
```

---

## Project Structure

```text
src/main/java/com/jpbelon/fincore
|
|-- config
|-- controller
|-- domain
|-- dto
|   |-- request
|   `-- response
|-- exception
|-- handler
|-- repository
`-- service
```

### Packages

* `config` — Spring Security, JWT and OpenAPI configuration
* `controller` — REST API endpoints
* `domain` — entities and business rules
* `dto/request` — objects received by the API
* `dto/response` — objects returned by the API
* `exception` — custom business exceptions
* `handler` — centralized API exception handling
* `repository` — database access using Spring Data JPA
* `service` — application and business logic

---

## Database Model

FinCore uses PostgreSQL as its relational database.

The main persisted entities are:

* `User`
* `Customer`
* `Account`
* `Transaction`

### Database Diagram

```mermaid
erDiagram

    USER {
        Long id PK
        String email
        String password
        Role role
    }

    CUSTOMER {
        Long id PK
        String name
        String email
    }

    ACCOUNT {
        Long id PK
        String accountNumber
        BigDecimal balance
        boolean blocked
        Long customerId FK
    }

    TRANSACTION {
        Long id PK
        TransactionType type
        BigDecimal amount
        LocalDateTime date
        Long accountId FK
    }

    CUSTOMER ||--o{ ACCOUNT : owns
    ACCOUNT ||--o{ TRANSACTION : contains
```

---

## Customer

Represents a banking customer.

Main information:

```text
Customer
|-- id
|-- name
`-- email
```

A customer can own one or more bank accounts.

---

## Account

Represents a bank account.

Main information:

```text
Account
|-- id
|-- accountNumber
|-- balance
|-- customer
`-- blocked
```

Each account belongs to a customer.

An account contains business rules for:

* deposits
* withdrawals
* transfers
* balance validation
* blocked-account validation

---

## Transaction

Represents a financial transaction.

Supported transaction types:

```text
DEPOSIT
WITHDRAWAL
TRANSFER_IN
TRANSFER_OUT
```

A transaction contains information such as:

```text
Transaction
|-- id
|-- type
|-- amount
|-- date
`-- account
```

Each transaction belongs to an account.

---

## User

Represents an authentication identity.

```text
User
|-- id
|-- email
|-- password hash
`-- role
```

Passwords are never stored as plain text.

They are encoded using BCrypt through Spring Security's `PasswordEncoder`.

`User` is responsible for authentication and authorization, while `Customer` represents the banking customer.

The current model does not define a direct JPA relationship between `User` and `Customer`.

---

## Roles

The application supports two roles:

```text
ROLE_CUSTOMER
ROLE_ADMIN
```

Roles are stored in the user and included in the JWT.

Spring Security converts the JWT role into an authority that can be used to control access to protected operations.

---

## Authentication

Users can register and authenticate using the authentication endpoints.

### Registration

```text
POST /auth/register
       |
       v
Email + Password
       |
       v
PasswordEncoder
       |
       v
BCrypt Hash
       |
       v
User saved
```

Passwords are stored only as hashes.

### Login

```text
POST /auth/login
       |
       v
Email + Password
       |
       v
UserRepository
       |
       v
PasswordEncoder.matches()
       |
       v
JwtService
       |
       v
JWT generated
       |
       v
Client
```

A successful login returns a JWT.

Example:

```json
{
  "token": "eyJhbGciOi..."
}
```

---

## JWT Authentication

Protected requests must send the JWT through the `Authorization` header.

```http
Authorization: Bearer <token>
```

The authentication flow is:

```text
HTTP Request
     |
     v
Bearer Token
     |
     v
Spring Security
     |
     v
JwtDecoder
     |
     v
JWT Validation
     |
     v
Authenticated User
     |
     v
Controller
```

The token contains information such as:

```text
subject -> user email
role    -> user role
issuedAt
expiresAt
```

The JWT is signed using an HMAC SHA-256 secret key.

---

## Authorization

Authentication answers:

```text
Who are you?
```

Authorization answers:

```text
What are you allowed to do?
```

FinCore uses role-based authorization together with account ownership validation.

### ROLE_CUSTOMER

A customer can:

* access their own account
* deposit into their own account
* withdraw from their own account
* transfer money from their own account
* view their own transaction history

A customer cannot use another customer's account.

Example:

```text
Authenticated user:
joao@email.com

Account owner:
maria@email.com

Result:
403 Forbidden
```

### ROLE_ADMIN

An administrator can perform administrative operations such as:

* list customers
* list global transactions
* block bank accounts

---

## Account Ownership

Having `ROLE_CUSTOMER` alone is not enough to access any account.

FinCore also verifies whether the authenticated user owns the requested account.

```text
JWT subject
     |
     v
Authenticated email
     |
     v
Account
     |
     v
Customer email
     |
     v
Compare ownership
```

If the authenticated user does not own the account:

```text
403 Forbidden
```

This prevents one customer from accessing or moving money from another customer's account.

---

## Account Blocking

Administrators can block accounts.

```text
PATCH /accounts/{id}/block
```

An account contains:

```text
blocked = false
```

by default.

After being blocked:

```text
blocked = true
```

Blocked accounts cannot perform financial operations.

---

## API Endpoints

### Authentication

| Method | Endpoint         | Description                  | Access |
| ------ | ---------------- | ---------------------------- | ------ |
| POST   | `/auth/register` | Register a new user          | Public |
| POST   | `/auth/login`    | Authenticate and receive JWT | Public |

### Customers

| Method | Endpoint          | Description         | Access        |
| ------ | ----------------- | ------------------- | ------------- |
| POST   | `/customers`      | Create a customer   | Authenticated |
| GET    | `/customers`      | List customers      | ADMIN         |
| GET    | `/customers/{id}` | Find customer by ID | Authenticated |

### Accounts

| Method | Endpoint                      | Description                     | Access           |
| ------ | ----------------------------- | ------------------------------- | ---------------- |
| POST   | `/accounts`                   | Create a bank account           | Authenticated    |
| GET    | `/accounts/{id}`              | Find own account                | CUSTOMER + owner |
| POST   | `/accounts/{id}/deposit`      | Deposit money                   | CUSTOMER + owner |
| POST   | `/accounts/{id}/withdraw`     | Withdraw money                  | CUSTOMER + owner |
| GET    | `/accounts/{id}/transactions` | Get account transaction history | CUSTOMER + owner |
| PATCH  | `/accounts/{id}/block`        | Block an account                | ADMIN            |

### Transfers

| Method | Endpoint     | Description                     | Access                          |
| ------ | ------------ | ------------------------------- | ------------------------------- |
| POST   | `/transfers` | Transfer money between accounts | CUSTOMER + source account owner |

Example request:

```json
{
  "sourceAccountId": 1,
  "destinationAccountId": 2,
  "amount": 300.00
}
```

A successful transfer follows this flow:

```text
Source Account
      |
      v
Validate ownership
      |
      v
Validate amount
      |
      v
Validate balance
      |
      v
Debit source account
      |
      v
Credit destination account
      |
      +------------------+
      |                  |
      v                  v
TRANSFER_OUT         TRANSFER_IN
```

### Transactions

| Method | Endpoint        | Description              | Access |
| ------ | --------------- | ------------------------ | ------ |
| GET    | `/transactions` | List global transactions | ADMIN  |

The endpoint supports:

* pagination
* sorting
* transaction type filtering

---

## Validation

Request DTOs use Bean Validation.

Examples of validation rules include:

* required fields
* valid email
* minimum password length
* positive transaction amounts

Invalid requests return:

```text
400 Bad Request
```

---

## Error Handling

FinCore uses a centralized exception handler.

```text
Exception
    |
    v
GlobalExceptionHandler
    |
    v
ErrorResponse
    |
    v
HTTP Response
```

The application contains custom exceptions for scenarios such as:

* customer not found
* account not found
* duplicate email
* insufficient balance
* invalid amount
* invalid transfer
* invalid credentials
* forbidden operations
* blocked account

Example error response:

```json
{
  "timestamp": "2026-08-12T00:00:00",
  "status": 404,
  "error": "Account not found",
  "path": "/accounts/999"
}
```

---

## HTTP Status Codes

The API uses standard HTTP status codes.

Examples:

```text
200 OK
201 Created
400 Bad Request
401 Unauthorized
403 Forbidden
404 Not Found
409 Conflict
```

---

## API Documentation

FinCore uses OpenAPI and Swagger UI for interactive API documentation.

After starting the application, Swagger UI is available at:

```text
http://localhost:8080/swagger-ui/index.html
```

The OpenAPI specification is available at:

```text
http://localhost:8080/v3/api-docs
```

Swagger allows developers to explore and test the available API endpoints.

---

## Database

FinCore uses PostgreSQL as its relational database.

Spring Data JPA and Hibernate are used for persistence.

Main tables include:

```text
users
customers
accounts
transactions
```

Entity relationships are managed using JPA annotations such as:

```text
@Entity
@Id
@GeneratedValue
@ManyToOne
@JoinColumn
```

---

## Pagination and Filtering

Transaction queries support pagination.

Example:

```http
GET /transactions?page=0&size=10
```

Sorting can also be used.

Example:

```http
GET /transactions?page=0&size=10&sort=date,desc
```

Transactions can also be filtered by type.

Examples:

```http
GET /transactions?type=DEPOSIT
```

```http
GET /transactions?type=TRANSFER_OUT
```

---

## Automated Tests

The project uses:

* JUnit 5
* Mockito

Tests focus on important business rules rather than trying to achieve artificial 100% coverage.

### Account Domain Tests

`AccountTest` verifies important domain rules such as:

* valid deposit
* valid withdrawal
* insufficient balance

The tests use the Arrange → Act → Assert pattern:

```text
Arrange
   |
   v
Act
   |
   v
Assert
```

### Customer Service Tests

`CustomerServiceTest` verifies scenarios such as:

* successful customer creation
* duplicate email
* finding customer by ID
* customer not found

### Account Service Tests

`AccountServiceTest` verifies:

* account creation
* customer existence
* account existence
* deposit coordination
* transaction registration
* account ownership
* account blocking

### Transfer Service Tests

`TransferServiceTest` verifies:

* valid transfer
* missing account
* insufficient balance
* invalid amount
* transfer to the same account
* source-account ownership

Repositories are mocked with Mockito so service tests do not require a real database.

```text
                REAL

          TransferService

             /       \
            v         v

          MOCK       MOCK

      AccountRepo  TransactionRepo
```

---

## Running Tests

### Maven

```bash
mvn test
```

### Maven Wrapper — Windows

```powershell
.\mvnw.cmd test
```

### Maven Wrapper — Linux/macOS

```bash
./mvnw test
```

---

## Docker

FinCore can run inside a Docker container.

The project uses a multi-stage Docker build.

```text
Maven + Java 21
       |
       v
Compile project
       |
       v
Generate JAR
       |
       v
Java 21 Runtime
       |
       v
FinCore Container
```

The `Dockerfile` is located in the project root.

---

## Docker Compose

Docker Compose orchestrates the complete application environment.

```text
Docker Compose
|
|-- FinCore API
|
`-- PostgreSQL
```

The API communicates with PostgreSQL through the internal Docker network.

Inside Docker Compose, the database URL is:

```text
jdbc:postgresql://postgres:5432/fincore
```

The hostname:

```text
postgres
```

comes from the PostgreSQL service name defined in `docker-compose.yml`.

---

## Environment Variables

The application requires environment variables for sensitive configuration.

```text
DB_PASSWORD
JWT_SECRET
```

Sensitive values must never be committed to GitHub.

### Windows PowerShell

```powershell
$env:DB_PASSWORD="your-postgres-password"
$env:JWT_SECRET="your-base64-jwt-secret"
```

The JWT secret must be a valid Base64 encoded secret.

A 32-byte secret can be generated on Windows PowerShell with:

```powershell
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
[Convert]::ToBase64String($bytes)
```

---

## Running with Docker Compose

### Requirements

* Docker
* Docker Compose

Configure the environment variables first.

Then start the complete system:

```bash
docker compose up --build
```

This starts:

```text
FinCore API
+
PostgreSQL
```

The API becomes available at:

```text
http://localhost:8080
```

Swagger:

```text
http://localhost:8080/swagger-ui/index.html
```

The PostgreSQL Docker instance is exposed locally on:

```text
localhost:5433
```

Stop the application with:

```bash
docker compose down
```

To remove containers and database volumes:

```bash
docker compose down -v
```

> `-v` removes the PostgreSQL Docker volume and therefore deletes the Docker database data.

---

## Running Locally

### Requirements

* Java 21
* Maven
* PostgreSQL

Configure the PostgreSQL database and required environment variables.

### Windows

```powershell
.\mvnw.cmd spring-boot:run
```

### Linux/macOS

```bash
./mvnw spring-boot:run
```

The application starts by default at:

```text
http://localhost:8080
```

---

## Continuous Integration

FinCore uses **GitHub Actions** for Continuous Integration.

The workflow is located at:

```text
.github/workflows/ci.yml
```

Every push or pull request to the `main` branch triggers the CI pipeline.

```text
Push / Pull Request
        |
        v
GitHub Actions
        |
        v
Ubuntu Runner
        |
        +----------------+
        |                |
        v                v
    Java 21          PostgreSQL
        |
        v
      Build
        |
        v
      Tests
        |
        v
Success / Failure
```

The pipeline:

1. checks out the repository
2. configures Java 21
3. starts a temporary PostgreSQL container
4. builds the Maven project
5. executes automated tests
6. reports success or failure

Sensitive JWT configuration is provided through GitHub Repository Secrets.

---

## GitHub Actions Secret

The CI workflow requires:

```text
JWT_SECRET
```

This value is stored in:

```text
Repository
    |
    v
Settings
    |
    v
Secrets and variables
    |
    v
Actions
    |
    v
Repository secrets
```

The secret value is never stored directly inside `ci.yml`.

---

## Development Flow

A typical development flow for the project is:

```text
Code
 |
 v
Local Tests
 |
 v
Git Commit
 |
 v
Git Push
 |
 v
GitHub Actions
 |
 v
Build + Tests
 |
 +----------+
 |          |
 v          v
PASS       FAIL
```

This helps detect regressions when new code is pushed to the repository.

---

## Main Project Files

```text
fincore-api/
|
|-- .github/
|   `-- workflows/
|       `-- ci.yml
|
|-- src/
|   |-- main/
|   |   `-- java/
|   |
|   `-- test/
|       `-- java/
|
|-- .dockerignore
|-- .gitignore
|-- Dockerfile
|-- docker-compose.yml
|-- pom.xml
|-- mvnw
|-- mvnw.cmd
`-- README.md
```

---

## Current Capabilities

At its current stage, FinCore demonstrates:

```text
Java and Object-Oriented Programming
                |
                v
Spring Boot REST API
                |
                v
Layered Architecture
                |
                v
PostgreSQL + JPA
                |
                v
DTOs + Validation
                |
                v
Centralized Error Handling
                |
                v
Swagger / OpenAPI
                |
                v
Spring Security
                |
                v
JWT Authentication
                |
                v
Role-Based Authorization
                |
                v
JUnit + Mockito
                |
                v
Docker
                |
                v
Docker Compose
                |
                v
GitHub Actions CI
```

---

## Project Purpose

FinCore was developed as a backend portfolio project focused on applying important software engineering concepts in a complete REST API.

The project demonstrates practical knowledge of:

* object-oriented programming
* REST APIs
* layered architecture
* relational databases
* persistence
* authentication
* authorization
* business rule validation
* automated testing
* containerization
* Continuous Integration

---

## Future Improvements

Possible future improvements include:

* integration tests with Testcontainers
* refresh tokens
* token revocation
* account unblock functionality
* more granular administrative permissions
* Flyway database migrations
* improved audit logging
* API versioning
* production deployment
* improved observability and monitoring

These improvements are intentionally outside the current project scope.

---

## License

This project was developed for educational and portfolio purposes.
