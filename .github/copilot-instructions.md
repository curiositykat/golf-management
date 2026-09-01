# Copilot Instructions

## Project Context
This is a backend REST API project built using Java and Spring Boot.  
The application follows a layered architecture and interacts with a MySQL database using Spring Data JPA (Hibernate).

---

## Tech Stack
- Language: Java 17+
- Framework: Spring Boot
- Build Tool: Gradle
- ORM: Spring Data JPA (Hibernate)
- Database: MySQL
- API: REST APIs using Spring MVC
- Testing: JUnit 5, Mockito, Spring Boot Test
- Utilities: Lombok (use only when it improves readability)

---

## Architecture Enforcement
- Follow strict layering: **Controller → Service → Repository (DAO)**
- Controllers must:
    - Handle request/response only
    - Perform input validation
    - NOT contain business logic
- Services must:
    - Contain all business logic
    - Handle transactions when required
- Repositories must:
    - Only handle database access
    - Use Spring Data JPA interfaces where possible

### DTO & Mapping Rules
- Never expose JPA entities directly in API responses
- Use separate DTOs for:
    - Request objects
    - Response objects
- Use dedicated mapper classes for:
    - Entity ↔ DTO conversion
- Keep mapping logic out of controllers and services

---

## API Design Rules
- Follow RESTful conventions
- Use versioned endpoints: `/v1/...`
- Use meaningful resource-based naming (e.g., `/players`)
- Return appropriate HTTP status codes:
    - 201 → Create
    - 200 → Success
    - 400 → Validation errors
    - 404 → Resource not found
    - 500 → Server errors
    - 204 → No content (for delete operations)
    - 409 → Conflict (for duplicate entries)
    - 503 → Service unavailable (for external service failures)
- Use consistent response structures for APIs
- Do not return raw entities

---

## Database & JPA Rules
- Use Spring Data JPA repositories
- Do not write raw SQL unless necessary
- Respect existing schema, constraints, and relationships
- Avoid N+1 query issues (use fetch strategies when needed)
- Use transactions in service layer where required
- Do not hardcode database configuration

---

## Error Handling
- Use global exception handling with `@ControllerAdvice`
- Return consistent error response objects
- Do not expose internal exception details or stack traces
- Handle validation errors properly

---

## Testing Rules
- Use JUnit 5 (`@Test`)
- Use Mockito for unit testing
- Use:
    - `@WebMvcTest` for controller tests
    - `@SpringBootTest` for integration tests
- Use `MockMvc` for API testing
- Do not use outdated testing frameworks (e.g., JUnit 4)
- Tests should be focused, readable, and behavior-driven

---

## Security Guidelines
- Never generate or expose secrets, credentials, or tokens
- Avoid logging sensitive data
- Validate and sanitize all user inputs
- Follow secure coding practices

---

## Code Quality Expectations
- Write clean, readable, and maintainable code
- Use meaningful variable and method names
- Prefer simplicity over complexity
- Follow SOLID principles where applicable
- Avoid code duplication
- Use proper logging (SLF4J / Log4j)
- Avoid hardcoded values; use configuration where needed
- Keep methods small and focused
- Write production-ready code, not prototype-level code

---

## Response Preference
When generating code:
- Follow all architecture and design rules above
- Keep responses concise but production-quality
- Prefer best practices over shortcuts
- Ensure consistency with existing project structure