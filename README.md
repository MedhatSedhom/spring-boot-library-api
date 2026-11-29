# Spring Boot Library API

![CI](https://github.com/MedhatSedhom/spring-boot-library-api/actions/workflows/ci.yml/badge.svg)

A REST API for a small lending library: a book catalogue plus borrowing and returning, with stock tracking so a book can't be lent out when no copies are left.

**Stack:** Java 21 · Spring Boot 3 · Spring Data JPA · H2 (dev) / PostgreSQL (prod) · Bean Validation · OpenAPI/Swagger · JUnit 5 + MockMvc · Docker · GitHub Actions

## What it shows

- Layered design: controllers, a transactional service, JPA entities and repositories
- Business rules in the domain (`Book.checkOut()`, `Loan.markReturned()`), not scattered in controllers
- Input validation with clear `400` messages, plus `404` and `409` responses as RFC 7807 problem details
- Injected `Clock` so date logic is testable
- Integration tests that exercise the real HTTP layer and database
- Same build in CI and in the Docker image

## Run it

```bash
mvn spring-boot:run
# Swagger UI: http://localhost:8080/swagger-ui.html
```

With Docker and PostgreSQL:

```bash
docker build -t library-api .
docker run -p 8080:8080 \
  -e DB_URL=jdbc:postgresql://host.docker.internal:5432/library \
  -e DB_USER=postgres -e DB_PASSWORD=secret library-api
```

The app starts with a made-up demo catalogue of four books.

## Endpoints

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/books?q=` | List books, search by title or author |
| GET | `/api/books/{id}` | Get one book |
| POST | `/api/books` | Add a book (validated) |
| GET | `/api/loans?active=true` | List loans, or only those still out |
| POST | `/api/loans` | Borrow a book (`bookId`, `memberName`, optional `days`, default 14) |
| POST | `/api/loans/{id}/return` | Return a book |

```bash
curl -X POST localhost:8080/api/loans -H 'Content-Type: application/json' \
  -d '{"bookId":3,"memberName":"Sam Rivera"}'
```

## Tests

```bash
mvn test
```

Covers listing and search, creation, validation errors, duplicate ISBNs, 404s, the full borrow and return flow (including "no copies left" and "already returned"), and the OpenAPI document.

## Roadmap

- Members as their own resource, with loan limits
- Overdue report and late fees
- Pagination, Flyway migrations, Testcontainers for PostgreSQL
