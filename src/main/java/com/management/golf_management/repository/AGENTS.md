# Repository Package Guidelines

Use this guide when adding or changing Spring Data JPA repositories in this package. Follow the root `AGENTS.md` persistence guidance for cross-layer responsibilities and schema-change documentation.

## Repository Design

- Create one interface per aggregate and name it `<Entity>Repository`, matching its `<Entity>Controller` and `<Entity>Service` counterparts; for example, `PlayerRepository`.
- Extend `JpaRepository<Entity, IdType>`. The `IdType` must exactly match the entity's declared `@Id` field type.
- Keep repositories limited to persistence access. Do not add business validation, DTO/entity mapping, transaction orchestration, exception translation, or HTTP concerns.
- Let services own transactions and translate an absent entity into the appropriate domain exception.
- Annotate repository interfaces with `@Repository` to follow the existing package pattern.

## Query Conventions

- Prefer Spring Data derived methods for clear lookups and existence checks, such as `existsByEmail`, `findByLastNameAndEmail`, and `findAllByStatus`.
- Return `Optional<T>` for a single result that may be absent. Use collection or page return types only when multiple results are expected.
- Use explicit JPQL only when joins, projections, or complex predicates cannot be expressed clearly through a derived method. Use named parameters for JPQL methods.
- Use native SQL only when required for MySQL-specific behavior and document why JPQL is insufficient.
- Avoid methods that load unbounded result sets. Accept `Pageable` for queries that can return many rows.
- Add explicit fetch plans only when they address a demonstrated lazy-loading or N+1 issue; do not make relationships eager by default.

## Schema and Query Safety

- Verify derived property paths against the entity's Java property names and verify JPQL against entity and field names, not database column names.
- Keep queries aligned with entity mappings, relationships, indexes, constraints, and the externally managed MySQL schema.
- Document any externally managed schema change required by a new query, constraint, index, or persistence behavior.

## Completion Checklist

- Confirm the repository generic ID type matches the entity `@Id` type.
- Review absence semantics, query method names, expected result cardinality, and pagination needs.
- Confirm the service layer owns transaction handling and domain error behavior.
- Run `.\gradlew.bat test`, or clearly report why it could not run.
