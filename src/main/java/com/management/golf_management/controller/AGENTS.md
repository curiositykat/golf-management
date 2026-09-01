# Controller Package Guidelines

This package contains the REST API entry points for the golf management application. Create one controller per aggregate, named `<Entity>Controller` (for example, `PlayerController` or `MatchController`).

## Controller Responsibilities

- Keep controllers thin: handle HTTP request and response concerns, then delegate application workflows to services.
- Accept request DTOs and return response DTOs. Never expose JPA entities from endpoints.
- Apply Jakarta Validation to request bodies with `@Valid`. Keep business validation in the service layer.
- Use constructor injection with `final` dependencies. Do not introduce field injection.
- Use `ResponseEntity` and intentional HTTP status codes for endpoint responses.
- Let `GlobalExceptionHandler` translate exceptions into API error responses. Do not add endpoint-local `try`/`catch` blocks solely to format errors.
- Extend `BaseController` and use `BaseController.GOLF_MANAGEMENT_BASE_PATH` in each controller's class-level `@RequestMapping`. Keep `/golf-management` as the API entry-point base path unless API versioning is deliberately introduced.

## Testing Requirements

- Add or update a focused `@WebMvcTest` for every controller change.
- Use MockMvc to verify the success response and relevant validation or failure behavior.
- Mock service dependencies; controller tests must not require database access.

## OpenAPI Requirements

- Keep the generated OpenAPI contract current whenever an endpoint, request or response DTO, validation rule, exception mapping, or authentication requirement changes.
- Add `@Operation` and explicit `@ApiResponses` to every endpoint. Document parameters and schemas when Springdoc cannot infer their meaning clearly.
- Reuse the standard `ErrorResponse` schema and ensure documented HTTP statuses match `GlobalExceptionHandler` behavior.
- Update `OpenApiDocumentationTest` for every public contract change. Assert stable paths, operations, schemas, and response codes rather than the complete generated document.
- Treat the generated Springdoc contract as the source of truth. Do not manually maintain a second OpenAPI YAML file.
