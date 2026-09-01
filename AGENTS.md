# Repository Guidelines

## Project Structure & Module Organization

This is a Java 21 Spring Boot REST API using Gradle. Application code lives under `src/main/java/com/management/golf_management`.

- `controller/`: one Spring MVC REST controller per aggregate, named `<Entity>Controller`. See `controller/AGENTS.md` for controller-specific conventions.
- `service/`: aggregate-specific business logic and transaction boundaries, named `<Entity>Service`.
- `repository/`: aggregate-specific Spring Data JPA database access, named `<Entity>Repository`.
- `model/dto/`: JPA entities and domain objects.
- `model/request/` and `model/response/`: API request and response DTOs.
- `mapper/`: conversion between API DTOs and entities.
- `exception/`: custom exceptions and global API error handling.
- `utils/`: shared helpers and enums.
- `src/main/resources/`: application configuration.
- `src/test/java/`: JUnit, Mockito, and Spring MVC tests mirroring main package structure.

## Build, Test, and Development Commands

Use the Gradle wrapper from the repository root:

```powershell
.\gradlew.bat build
```

Builds the project and runs all tests.

```powershell
.\gradlew.bat test
```

Runs the JUnit test suite only.

```powershell
.\gradlew.bat bootRun
```

Starts the API locally, using the Spring configuration in `src/main/resources`.

## Coding Style & Naming Conventions

Use standard Java formatting with 4-space indentation. Keep classes focused and package them by layer. Name classes by responsibility, such as `PlayerService`, `PlayerRepository`, `PlayerRegisterRequest`, and `PlayerRegisterResponse`.

Follow the existing layered architecture: controllers handle HTTP request/response concerns, services contain business logic, repositories handle persistence, and mappers handle DTO/entity conversion. Do not expose JPA entities directly from controllers.

Use Lombok where it improves readability, but avoid hiding complex behavior behind generated methods.

## Testing Guidelines

Tests use JUnit 5, Mockito, Spring Boot Test, MockMvc, and Spring MVC test slices. Name test classes after the unit under test, for example `PlayerServiceTest` or `PlayerControllerTest`.

Prefer focused behavior tests with method names that describe the scenario, such as `registerPlayer_duplicateEmail_throws`. Use `@WebMvcTest` for controller behavior, Mockito for service unit tests, and `@SpringBootTest` for broader integration coverage.

Run `.\gradlew.bat test` before submitting changes.

## Persistence Guidelines

Use these rules when adding or changing JPA entities, Spring Data repositories, or other database-facing code.

### Responsibilities and Boundaries

- Keep database access in `repository/`, business rules and transaction boundaries in `service/`, and HTTP concerns in `controller/`.
- Do not inject repositories into controllers or expose JPA entities from controllers. Use request/response DTOs and mappers at API boundaries.
- Use constructor injection with `final` dependencies. Put `@Transactional` on public service operations: read-only for reads and standard transactions for writes.

### JPA Mappings

- Map tables and columns explicitly with `@Table` and `@Column`; keep names, nullability, lengths, precision, scale, and unique constraints aligned with the database schema.
- Model entity relationships explicitly. Use `FetchType.LAZY` for `@ManyToOne` associations unless an eager load is specifically required and justified.
- Persist application enums with `@Enumerated(EnumType.STRING)`.
- Match identifier types and generation strategies to the corresponding database columns. Do not change an existing mapping casually, because it can invalidate persisted data or queries.

### Repository Queries

- Extend `JpaRepository` with the entity type and its actual identifier type.
- Prefer Spring Data derived query methods for straightforward lookups and existence checks.
- Use explicit JPQL only when joins, projections, or complex predicates make a derived method unclear. Use native SQL only when database-specific behavior is necessary.
- Keep repository methods focused on persistence access; do not place validation, mapping, transaction orchestration, or HTTP behavior in repositories.

### Schema Changes

- When a change affects tables, columns, constraints, indexes, or enum storage, document the required externally managed MySQL schema change in the implementation or pull request.
- Do not add Flyway migrations unless the task explicitly changes this repository's schema-management policy.
- Keep entity mappings and repository queries synchronized with the documented schema change.

### Persistence Completion Checklist

- Verify entity mappings, relationship ownership, lazy-loading implications, and repository method names against the intended schema.
- Confirm new or changed persistence workflows remain behind services and continue using DTOs and mappers at API boundaries.
- Document any required external schema change.
- Run `.\gradlew.bat test`, or clearly report why it could not run.

## Commit & Pull Request Guidelines

Recent commits use short imperative messages, for example `Update JDK version.` or `Add MCP config.` Keep commits concise and scoped to one logical change.

Pull requests should include a brief summary, testing performed, and any database/configuration changes. Link related issues when available. For API changes, include affected endpoints and sample request/response details when useful.

## Security & Configuration Tips

Do not commit secrets, database passwords, or local credentials. Keep environment-specific values in external configuration. Validate request DTOs with Jakarta Validation and return consistent errors through global exception handling.
