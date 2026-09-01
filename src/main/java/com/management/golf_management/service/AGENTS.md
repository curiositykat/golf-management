# Service Package Guidelines

This package contains the application business logic for the golf management API. Create one aggregate-focused service named `<Entity>Service` (for example, `PlayerService` or `MatchService`); services coordinate workflows between controllers, repositories, and mappers.

## Service Responsibilities

- Keep services focused on application workflows and business rules.
- Accept request DTOs or simple domain inputs, and return response DTOs or domain results appropriate for the caller. Do not expose JPA entities to controllers.
- Delegate database access to repositories and API/entity conversion to mappers. Do not duplicate repository queries or mapping logic in services.
- Keep HTTP concerns out of services: do not use `ResponseEntity`, request-mapping annotations, servlet types, or controller-specific validation behavior.
- Raise domain-specific exceptions for expected business failures. Let `GlobalExceptionHandler` translate those exceptions into API error responses; do not catch exceptions solely to format HTTP responses.

## Dependencies and Transactions

- Use constructor injection with `final` dependencies for new or modified services. Do not use field injection.
- Mark write workflows with `@Transactional` and read-only workflows with `@Transactional(readOnly = true)`.
- Place transaction boundaries on public service operations. Keep private helper methods free of transaction annotations unless a distinct propagation policy is explicitly required.

## Testing Requirements

- Add or update focused JUnit 5 and Mockito unit tests for every service behavior change.
- Cover the successful workflow, expected domain failures, and relevant repository and mapper interactions.
- Mock repositories and mappers in service unit tests; do not require database access for unit-level behavior.
- Name tests after the behavior being verified, for example `registerPlayer_duplicateEmail_throws`.
