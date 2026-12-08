# Copilot instructions

## Project overview

This is a Java 21 / Spring Boot REST API for TaskFlow. The README is the primary reference for endpoint behavior, local setup, and the sample data.

HTTP controllers accept and return DTOs, delegate work to services, and map domain models with the explicit mapper classes. Services coordinate repositories and related lookups. Keep business invariants in the domain model: for example, `Task` owns title/date validation and status transitions; services translate domain exceptions into application-level errors. `GlobalExceptionHandler` maps typed exceptions and validation failures to HTTP responses.

Authentication is stateless JWT. `SecurityConfig` owns URL-level rules and the 401/403 handlers; project deletion adds the data-dependent owner check with `@PreAuthorize` and `ProjectSecurity`. Preserve the distinction between unauthenticated (401) and authenticated-but-forbidden (403), and keep `DispatcherType.ERROR` permitted so routing errors retain their real status. The small browser UI is served from `src/main/resources/static/`; its GET routes are explicitly permitted in the security chain.

The default local runtime uses H2; Docker Compose runs the API with PostgreSQL 16. Tests use in-memory H2 for Spring integration contexts and repository slices, while the optional Testcontainers test exercises PostgreSQL.

## Build and test

Run commands from the repository root:

```bash
mvn test
mvn verify
mvn -Dtest=TaskServiceTest test
mvn -Dtest=TaskServiceTest#methodName test
mvn test -Ddocker.tests=true
mvn spring-boot:run
docker compose up --build
```

`mvn verify` generates the JaCoCo report and enforces a 70% line-coverage minimum. The Docker integration test requires Docker and is excluded from the normal test run. There is no dedicated lint command configured in `pom.xml`.

## Codebase conventions

- Keep HTTP contracts in request/response DTOs; do not expose JPA/domain entities directly. Request validation is applied at controller boundaries with `@Valid`, and mapping is handled by the existing mapper classes.
- Preserve the API's response semantics: creates return `201` with a `Location`, `PUT` replaces the resource, task status changes use the dedicated `PATCH` endpoint, and deletes return `204`.
- Keep task rules in the `Task` domain model and route failures through the existing typed exceptions and `GlobalExceptionHandler`; do not duplicate those rules in controllers.
- Project ownership is derived from the authenticated username, not client-supplied owner IDs. Keep the owner authorization check on the project-delete path and preserve the `ADMIN` exception.
- Keep the fast H2 test suite Docker-independent. The `docker.tests` Maven property activates the `docker-it` profile, which adds `*IT.java` tests and fixes the Docker API version for Testcontainers.
- JaCoCo is configured in the `cobertura` Maven profile so Eclipse/m2e tests do not require its `argLine`; retain that profile boundary when changing coverage configuration.
