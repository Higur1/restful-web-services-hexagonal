# Restful Web Services — Hexagonal Architecture

[![CI](https://github.com/Higur1/restful-web-services-hexagonal/actions/workflows/ci.yml/badge.svg)](https://github.com/Higur1/restful-web-services-hexagonal/actions/workflows/ci.yml)

**English** · [Português](README.pt-BR.md)

REST API built with **Java 21** and **Spring Boot 4**, organized with **hexagonal (ports and adapters) architecture** and clean-architecture principles. It manages users and posts, with JWT authentication, domain validation, internationalized error messages and a test suite that covers every layer.

> Study project focused on architecture, testing and API design best practices.

## Highlights

- **Hexagonal architecture**: domain, application and infrastructure layers kept separate — the domain has no framework dependencies.
- **Use cases as first-class citizens**: `CreateUser`, `GetFeed`, `ActivatePost`, `Login` and others, one class per operation.
- **Domain validation that accumulates violations**: instead of failing on the first error, validators collect every field violation and return them all at once in a structured error response.
- **Internationalization (i18n)**: error messages in English and Brazilian Portuguese (`messages.properties` / `messages_pt_BR.properties`).
- **Phone validation with libphonenumber** in E.164 format, independent of locale.
- **JWT authentication** with Spring Security and BCrypt password hashing.
- **Flyway migrations** with `ddl-auto: validate` — the schema is versioned, never auto-generated.
- **API versioning**: users exposed under both `/api/v1` and `/api/v2`.
- **Soft delete**: users and posts are deactivated/activated instead of being physically removed.
- **Tests in every layer**: 43 test classes covering domain, application use cases and infrastructure, with **Testcontainers** (real PostgreSQL) for integration tests and **JaCoCo** for coverage.
- **CI with GitHub Actions** running the test suite on every push and pull request.

## Tech stack

| Area | Technologies |
|---|---|
| Language / runtime | Java 21 |
| Framework | Spring Boot 4 (WebMVC, Data JPA, Security, Actuator) |
| Database | PostgreSQL, Flyway |
| Auth | JWT (jjwt), BCrypt |
| Docs | springdoc-openapi (Swagger UI), HATEOAS |
| Tests | JUnit 5, Testcontainers, spring-security-test, JaCoCo |
| Build / CI | Maven, GitHub Actions |

## Architecture

```
src/main/java/io/github/higur/restful_web_services/
├── domain/           # Entities, enums, validators, repository ports (no framework)
│   ├── user/
│   ├── post/
│   └── shared/
├── application/      # Use cases and mappers
│   ├── auth/
│   ├── user/
│   └── post/
└── infrastructure/   # Adapters: HTTP controllers, persistence, security, i18n, seed
    ├── user/
    ├── post/
    └── shared/
```

The dependency rule points inward: infrastructure depends on application, application depends on domain, and the domain depends on nothing.

## API overview

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/auth/login` | Authenticate and receive a JWT |
| POST | `/api/v1/users` · `/api/v2/users` | Create user |
| GET | `/api/v1/users` · `/api/v2/users` | List users (paginated) |
| GET | `/api/v1/users/{id}` · `/api/v2/users/{id}` | Get user by id |
| PUT | `/api/v1/users/{id}` · `/api/v2/users/{id}` | Update user |
| DELETE | `/api/v1/users/{id}` · `/api/v2/users/{id}` | Deactivate user (soft delete) |
| PATCH | `/api/v1/users/{id}/activate` · `/api/v2/users/{id}/activate` | Activate user |
| POST | `/api/v1/posts` | Create post (authenticated) |
| GET | `/api/v1/posts` | Feed (paginated) |
| GET | `/api/v1/posts/{id}` | Get post by id |
| GET | `/api/v1/posts/user/{userId}` | Posts by user (paginated) |
| PATCH | `/api/v1/posts/{id}/activate` | Activate post |
| PATCH | `/api/v1/posts/{id}/deactivate` | Deactivate post |

A ready-to-import Postman collection is included: `restful-web-services.postman_collection.json`.

## Running locally

### Prerequisites

- Java 21
- PostgreSQL running locally (or via Docker)
- Maven (or use the included wrapper `./mvnw`)

### Configuration

Configuration is read from environment variables — no credentials are committed:

| Variable | Description |
|---|---|
| `DB_URL` | JDBC URL, e.g. `jdbc:postgresql://localhost:5432/restful_web_services` |
| `DB_USERNAME` | Database user |
| `DB_PASSWORD` | Database password |
| `JWT_KEY` | Secret used to sign JWT tokens |

See `src/main/resources/application-dev-example.yml` for a template. The real `application-dev.yml` and `.env` files are git-ignored.

### Run

```bash
./mvnw spring-boot:run
```

Flyway applies the migrations on startup. Swagger UI is available at `/swagger-ui.html` and the health endpoint at `/actuator/health`.

### Tests

```bash
./mvnw test
```

Integration tests use Testcontainers, so Docker must be running. JaCoCo coverage report is generated under `target/site/jacoco/`.

## What I practiced here

- Separating business rules from framework code, and testing each layer in isolation
- Designing error responses that help API consumers (all field violations at once, localized)
- Versioning an API without duplicating use cases
- Treating the database schema as code with Flyway + Hibernate validation
- Keeping secrets out of the repository from day one

## Author

**Higor Hungria** — backend developer focused on Java and Spring Boot.
[GitHub](https://github.com/Higur1) · [LinkedIn](https://www.linkedin.com/in/higorhungria/)
