# Shipyard

A self-hosted Platform-as-a-Service: connect a GitHub repo, and Shipyard builds it, packages it
as a Docker image, runs it, and gives it a public URL.

The control plane decides what should happen. The execution plane does the work. See
[docs/SPEC.md](docs/SPEC.md) for the full specification and roadmap.

## Status

| Phase | Deliverable                                | State       |
| ----- | ------------------------------------------ | ----------- |
| 1     | Spring Boot control plane + PostgreSQL     | ✅ done      |
| 2     | Project and repository APIs                | next        |
| 3–10  | GitHub, builds, containers, routing, …     | planned     |

## Layout

```
control-plane/   Spring Boot 4.1 · Java 25 · Flyway · JPA
docs/            Specification
docker-compose.yml   Local PostgreSQL 18
```

## Running locally

Requires JDK 25 and Docker.

```sh
docker compose up -d --wait          # PostgreSQL on :5432
cd control-plane
./mvnw spring-boot:run               # control plane on :8080
curl localhost:8080/actuator/health  # {"status":"UP",...}
```

Override the database with `SHIPYARD_DB_URL`, `SHIPYARD_DB_USER`, `SHIPYARD_DB_PASSWORD`, and the
port with `SHIPYARD_PORT`.

## Tests

```sh
cd control-plane && ./mvnw verify
```

Integration tests start a throwaway PostgreSQL via Testcontainers, so Docker must be running.
