# Inventory API

Simple brownfield Spring Boot inventory management API used to demonstrate a PostgreSQL startup race.

## Stack

- Java 21
- Spring Boot 3.5
- Gradle
- PostgreSQL 16
- Docker Compose
- Spring Data JPA

## Architecture

Controllers → Services → Repositories → Entities for:

- Products (`/api/products`)
- Warehouses (`/api/warehouses`)
- Inventory (`/api/inventory`)

Sample records are inserted on first successful startup via `DataLoader`.

## Intentional startup race

This project is configured to fail on a fresh database volume:

1. PostgreSQL is limited to **0.5 CPU** and **256 MB RAM**
2. A **15-second** delay runs during first-time PostgreSQL initialisation (`db/init/00-delay.sh`)
3. The app uses plain `depends_on` (**no health check**)
4. HikariCP fails fast (**no connection retries**)

Reproduce with:

```bash
docker compose down -v
docker compose up --build
```

Expected result: `inventory-app` attempts to connect before PostgreSQL is ready and exits with a database connection error.

## Run with Docker Compose

```bash
docker compose up --build
```

API base URL: `http://localhost:8080`

## Run locally (with Dockerised PostgreSQL only)

```bash
docker compose up postgres
./gradlew bootRun
```

## Build and test

```bash
./gradlew build
```

## Example requests

```bash
curl http://localhost:8080/api/products
curl http://localhost:8080/api/warehouses
curl http://localhost:8080/api/inventory
```

Create a product:

```bash
curl -X POST http://localhost:8080/api/products \
  -H 'Content-Type: application/json' \
  -d '{"name":"USB Hub","description":"4-port USB-C hub","sku":"UH-001","price":24.50}'
```

## Future improvements (not implemented yet)

These will be added live later:

- PostgreSQL health checks and Compose startup dependencies
- Flyway migrations
- Controlled database startup retries
- Delayed migration / readiness testing against a 45-second deadline
- Broader automated tests and GitHub Actions CI
