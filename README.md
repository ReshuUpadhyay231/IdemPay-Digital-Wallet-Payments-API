# IdemPay: Digital Wallet & Payments API

A Spring Boot 3 backend for a digital wallet and payment system with full feature set including user management, wallet operations, P2P transfers with idempotency, and admin reporting.

## Features

- User registration and login with JWT authentication
- Role-based access control (USER / ADMIN)
- Wallet top-up and balance management
- P2P transfers with atomicity and idempotency
- Paginated and filterable transaction history
- Admin reporting (totals, top users, daily volume)
- DTO validation and global exception handling
- Flyway-managed schema migrations
- Swagger / OpenAPI documentation
- Docker and Docker Compose setup

## Tech Stack

| Area | Technology |
|------|------------|
| Language | Java 17+ |
| Framework | Spring Boot 3.x |
| Security | Spring Security, JWT (jjwt) |
| Persistence | Spring Data JPA, Hibernate |
| Database | PostgreSQL |
| Migrations | Flyway |
| API docs | springdoc-openapi (Swagger UI) |
| Testing | JUnit 5, Mockito, MockMvc, Testcontainers, JaCoCo |
| Build | Maven |
| Containers | Docker, Docker Compose |

## Folder Structure

```
idempay-wallet-api/
├── pom.xml
├── Dockerfile
├── docker-compose.yml
├── .gitignore
├── README.md
└── src/
    ├── main/
    │   ├── java/com/idempay/
    │   │   ├── IdemPayApplication.java
    │   │   ├── config/
    │   │   ├── security/
    │   │   ├── controller/
    │   │   ├── service/
    │   │   ├── repository/
    │   │   ├── entity/
    │   │   ├── dto/
    │   │   ├── mapper/
    │   │   ├── exception/
    │   │   └── util/
    │   └── resources/
    │       ├── application.yml
    │       ├── db/migration/
    │       └── application-test.yml
    └── test/
        ├── java/com/idempay/
        ├── test/resources/
        └── integration/
```

## Build and Run

1. **Build the project**:
```bash
mvn clean verify
```

2. **Run with Docker Compose**:
```bash
docker-compose up --build
```

3. **Access the application**:
   - API: http://localhost:8080/api/v1
   - Swagger UI: http://localhost:8080/swagger-ui.html

## Testing

Run all tests with:
```bash
mvn test
```

Check test coverage with:
```bash
mvn jacoco:report
```

The report will be available at `target/site/jacoco/index.html`.

## Project Structure Details

### Entity Classes
- `User`: Represents a registered user
- `Wallet`: Manages user's balance with optimistic locking
- `Transaction`: Records all financial operations
- `IdempotencyKey`: Prevents duplicate payments using client-supplied keys
- `Role`: Enum for USER and ADMIN roles
- `TransactionType`: Enum for TOP_UP, TRANSFER_DEBIT, TRANSFER_CREDIT
- `TransactionStatus`: Enum for SUCCESS and FAILED

### API Endpoints

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| POST | `/auth/register` | Public | Register user and create wallet |
| POST | `/auth/login` | Public | Returns JWT token |
| GET | `/wallet` | USER | Current user's balance |
| POST | `/wallet/top-up` | USER | Add money to wallet |
| POST | `/transfers` | USER | P2P transfer (requires Idempotency-Key header) |
| GET | `/transactions` | USER | Paginated history |
| GET | `/admin/summary` | ADMIN | Total users, volume, transaction counts |
| GET | `/admin/transactions` | ADMIN | All transactions, paginated |
| GET | `/admin/users` | ADMIN | User list, paginated |

## Security

- Passwords hashed with BCrypt
- Stateless JWT sessions with token validation on every request
- JWT contains sub (email), role, iat, exp (1 hour)
- Public endpoints: `/auth/**`, Swagger, health
- Protected endpoints: `/admin/**` requires ROLE_ADMIN

## Money Rules

- Use BigDecimal only, never double
- Scale 2, RoundingMode.HALF_UP
- Database CHECK (balance >= 0) acts as last safety net

## Docker

- Dockerfile builds a multi-stage image with Maven for build and JRE for runtime
- Docker Compose sets up PostgreSQL and the Spring Boot app
- Healthchecks ensure proper service startup order

## Configuration

- `application.yml` uses environment variables for configuration
- JWT_SECRET should be set as a long random base64 string (not committed to repo)
- Database URL, user, and password are configured via environment variables

## License

MIT License