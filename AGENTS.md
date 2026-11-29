# AGENTS.md

## Project

CFP Manager — Quarkus REST API (Java 25) for the Call for Papers lifecycle of tech events. Speakers register and submit talk proposals; coordinators register events, open CFPs and triage proposals.

## Stack

Quarkus 3.40 · quarkus-rest (JAX-RS) · Hibernate ORM with Panache · PostgreSQL · Flyway · JUnit 5 + REST Assured.

## Commands

```shell
./mvnw quarkus:dev                  # dev mode (live coding, Dev UI at /q/dev/)
./mvnw test                         # unit tests
./mvnw verify -DskipITs=false       # unit + integration tests (ITs are skipped by default)
./mvnw package                      # build → target/quarkus-app/quarkus-run.jar
./mvnw package -Dnative             # native executable
```

Dev/test use Quarkus Dev Services: a PostgreSQL container starts automatically (requires Docker/Podman). Prod config: `DATABASE_URL`, `DATABASE_USER`, `DATABASE_PASSWORD` env vars.

## Architecture

BCE (Boundary/Control/Entity), organized feature-first under `com.dearrudam`. Each business capability is a top-level package split into three layers.

Each feature package contains:

- `boundary` — presentation: JAX-RS resources mounted under `/api`, request/response DTO records, entity↔DTO mappers, feature exception mappers.
- `control` — business logic: use-case classes named after their responsibility (never `*Control`, `*Service` or `*Manager` suffixes) that orchestrate entities and enforce domain rules.
- `entity` — domain and persistence: plain JPA entities and `PanacheRepository` beans.

Dependencies point inward: `boundary → control → entity`. The entity layer never depends on control or boundary, and the boundary never exposes entities — DTO mapping happens at the resource. Cross-cutting code shared by all features (exception mappers, error envelope) lives in `shared`.

```text
src/main/java/com/dearrudam/
  <bc>/        boundary/ · control/ · entity/
  shared/      cross-cutting concerns
```

Tests mirror the BCE package structure under `src/test/java`.

## Conventions

- Java 25 idioms; see `.agents/skills/java-conventions` (records, `var`, package-private over `private`, AssertJ for tests).
- Aim for clean, idiomatic, well-crafted code — load `.agents/skills/java-distiller` to simplify, modernize and beautify Java code.
- Entities are plain JPA classes with public fields; data access goes through `PanacheRepository` beans — repository pattern, no active record. `@Transactional` on control write methods, never on entities or repositories.
- REST resources exchange **DTOs** (records) for input and output — never expose Panache entities in the API; map entity ↔ DTO at the resource boundary.
- Input DTOs use bean validation (`@NotBlank`, `@Email`, …) — requires the `quarkus-hibernate-validator` extension.
- Error responses share a consistent JSON shape: `{ "error": "...", "field": "..." }` — `field` is included for input validation errors.
- REST resources are mounted under the versioned API base declared in the system doc (`/api/v{major}`, currently `/api/v1`).
- Protected endpoints use `@Authenticated` (or `@RolesAllowed`); the caller's identity comes from the JWT `upn` claim via `JsonWebToken` — pass it to control methods, never let control depend on `JsonWebToken`.
- **Schema is owned by Flyway**: add `V<n>__<description>.sql` in `src/main/resources/db/migration`. Hibernate runs with `schema-management.strategy=validate` — entity mappings must match the migrated schema or startup fails.
- Before writing Quarkus code, load extension patterns via the `quarkus-agent` MCP `quarkus_skills` tool.
- Code, comments and docs in English.

## SDD4J

Spec source:
- format: `package-info.java` (Markdown doc comments, `///`)
- source root: `src/main/java`
- requirements style: EARS
- trace ids: `R<n>.<m>`

Spec language:
- default: `en`

Architecture layout:
- skill: `sdd4j-bce`
- scope: primary project architecture
- base package: `com.dearrudam`
- capability package pattern: `com.dearrudam.<capability>` — the spec lives in the component root `package-info.java`
- layer packages: `boundary`, `control`, `entity`; layer-level `package-info.java` files are plain package docs, not specs
- exceptions: `com.dearrudam.shared` is cross-cutting infrastructure, not a capability — no spec
- test package mirrors main package: true

Stack:
- skill: `quarkus` (no dedicated stack skill installed; conventions in this file, Quarkus patterns via the `quarkus-agent` MCP)
- build tool: Maven (`./mvnw`)
- verification command: `./mvnw test` — full suite incl. ITs: `./mvnw verify -DskipITs=false`

HTTP contract:
- project-local SDD4J extension: the system doc at `src/main/java/com/dearrudam/package-info.java` owns global HTTP rules, including `{apiBase}`, serialization, authentication, error shape, and API versioning policy
- each capability spec may include `## HTTP binding` after `## Requirements` and before `## Entities`; it owns endpoint-specific representations, methods, paths relative to `{apiBase}`, request/response types, success statuses, and error statuses
- do not duplicate global HTTP rules in capability specs; capability specs define only endpoint-specific bindings and behavioral exceptions
- OpenAPI is generated from the implementation as a projection/documentation artifact, not maintained as a separate source of truth

Traceability:
- trace convention: per-capability `{Capability}Requirement` annotation with a nested `Rn` enum, generated in the component root package (e.g. `com.dearrudam.user.UserRequirement`); enum constants (e.g. `R1_2`) resolve to the literal `Rn.m` id via `toString()`
- requirement id must resolve to its exact runner-visible `Rn.m` form through a display name, case label, symbol, or annotation consumed by the test/reporting infrastructure
- a normalized Java identifier such as `R1_2` is valid only when the configured infrastructure resolves and displays it as `R1.2`
- JavaDoc and comments alone do not count
