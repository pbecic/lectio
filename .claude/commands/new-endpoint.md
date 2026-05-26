---
description: Scaffold a new REST endpoint following the project's package-by-feature conventions.
argument-hint: <feature-name> <http-method> <path>
---

Add a new endpoint with the following constraints (re-read CLAUDE.md if needed):

**Arguments**: $ARGUMENTS

Steps, in this exact order:

1. Propose the change in plain text first — what files you'll touch, what each
   does. Wait for my "go" before writing code.
2. If new persistence is needed, write the Flyway migration first
   (`V{next}__...sql`) and show me before applying.
3. Add or extend the entity. UUID PK, `TIMESTAMPTZ`, no field injection.
4. Add the repository method (Spring Data query method or `@Query`).
5. Add the service method with `@Transactional` (read-only if applicable).
6. Add the controller method. Validate input with `@Valid`. Return
   `ResponseEntity` only when status/headers matter; otherwise plain DTO.
7. Add an integration test in the matching `src/test/.../<feature>/` package
   using `@SpringBootTest` + Testcontainers + RestAssured. Cover happy path
   and at least one error case.
8. Run `./gradlew check` and report.

Do not introduce Lombok, reactive types, or new dependencies.
