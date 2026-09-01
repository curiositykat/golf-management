# Controller Endpoint Rules

Use this guide when adding or changing Spring Boot controller endpoints in this repository. Optimize every endpoint for extensibility, maintainability, and clear separation of responsibilities.

## Core Architecture

Follow the existing layered flow:

```text
Controller -> Service -> Repository
```

Controllers must only handle HTTP concerns: routing, request validation, response status, and delegation to services. Do not place business logic, database access, entity mapping, transaction handling, or normalization rules in controllers.

## Endpoint Design

New endpoints must use resource-based REST paths while preserving the established API base path unless API versioning is deliberately introduced.

- Use `BaseController.GOLF_MANAGEMENT_BASE_PATH` as the class-level base mapping for each entity controller.
- Use nouns for resources, not verbs in paths.
- Use HTTP verbs to express actions:
  - `POST /v1/players` creates a player.
  - `GET /v1/players/{playerId}` retrieves a player.
  - `PUT` or `PATCH` updates a resource.
  - `DELETE /v1/players/{playerId}` removes a resource.

Do not change existing endpoint paths unless the API contract explicitly calls for it.

## Controller Implementation Rules

- Annotate controller classes with `@RestController`.
- Create one controller per aggregate, named `<Entity>Controller`, and extend `BaseController`.
- Put `@RequestMapping(BaseController.GOLF_MANAGEMENT_BASE_PATH)` on the class.
- Use constructor injection for service dependencies.
- Keep handler methods small and readable.
- Accept request DTOs from `model/request`.
- Return response DTOs from `model/response`.
- Validate request bodies with `@Valid`.
- Validate path and query parameters with Jakarta Validation where applicable.
- Return `ResponseEntity<T>` when status codes need to be explicit.
- Never return JPA entities directly.
- Never inject repositories into controllers.
- Never call mappers from controllers unless there is a specific existing pattern requiring it.

## Status Codes

Use consistent HTTP status codes:

- `201 Created` for successful creation.
- `200 OK` for successful reads and updates with a response body.
- `204 No Content` for successful deletes without a body.
- `400 Bad Request` for validation failures.
- `404 Not Found` when a requested resource does not exist.
- `409 Conflict` for duplicate or conflicting resources.
- `500 Internal Server Error` only for unexpected failures.

Expected application errors should be represented by custom exceptions and handled in `GlobalExceptionHandler`.

## DTO and Validation Rules

Each endpoint must have explicit request and response models when it accepts or returns structured data. Keep validation annotations on request DTO fields, not inside controller methods.

Use clear field names that match API intent. Avoid leaking persistence implementation details such as entity relationships, lazy-loaded fields, or internal IDs that are not part of the API contract.

## Testing Checklist

Every new controller endpoint must include focused controller tests under `src/test/java` using `@WebMvcTest`, `MockMvc`, `ObjectMapper`, and a mocked service.

Cover these scenarios:

- Successful request returns the expected status and response body.
- Invalid request data returns `400 Bad Request`.
- Not-found service error returns `404 Not Found`.
- Conflict or duplicate service error returns `409 Conflict`.
- The controller delegates to the service and does not implement business logic.

Run tests before completing endpoint work:

```powershell
.\gradlew.bat test
```

## Agent Completion Checklist

Before marking controller endpoint work complete, verify:

- The route uses the shared base path and is resource-based.
- The controller is thin and delegates to a service.
- Request validation is handled by DTO annotations.
- Responses use response DTOs, not entities.
- Expected errors are handled through `GlobalExceptionHandler`.
- Controller tests cover success, validation failure, and expected service errors.
- `.\gradlew.bat test` has been run or any inability to run it is documented.
