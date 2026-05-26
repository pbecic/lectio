# CLAUDE.md

This file is read by Claude Code on every session. It tells Claude what this
project is, what conventions to follow, and what *not* to do.

Keep it short, opinionated, and current. When you change a convention, update
this file in the same commit.

---

## What this project is

**Lectio** is a personal reading & knowledge hub. You feed it URLs of articles
and blog posts; it fetches and stores them, lets you tag and annotate, and
generates AI summaries on demand.

This is also a **learning lab** — a project rebuilt every 3–6 months as the
Java/Spring ecosystem evolves. Code clarity beats cleverness. Modern idioms
beat "what we did in 2018".

## Stack

- **Java 25** (LTS) — use language features freely: records, sealed types,
  pattern matching, text blocks, virtual threads.
- **Spring Boot 4.0.6** on Spring Framework 7
- **PostgreSQL 16** (via Testcontainers in tests and local dev)
- **Flyway** for migrations — **never** use `ddl-auto: update`.
- **Gradle 8.14** with Kotlin DSL
- **JUnit 5 + Testcontainers + RestAssured** for tests

## Project layout

```
src/main/java/dev/lectio/
  ├─ LectioApplication.java     # @SpringBootApplication entry point
  ├─ article/                   # Article aggregate (entity, repo, service, controller, DTOs)
  ├─ tag/                       # Tag entity (referenced from article)
  ├─ common/                    # Cross-cutting: GlobalExceptionHandler, etc.
  └─ config/                    # @Configuration classes only

src/main/resources/
  ├─ application.yml
  └─ db/migration/V*.sql        # Flyway migrations, never edited after merge

src/test/java/dev/lectio/
  ├─ TestcontainersConfiguration.java   # shared @TestConfiguration with @ServiceConnection
  ├─ TestLectioApplication.java         # local dev launcher with Testcontainers
  └─ article/                           # tests live next to the package they test
```

## Conventions

### Code style
- **Package by feature**, not by layer. `article/` contains entity + repo +
  service + controller. Avoid `controllers/`, `services/`, `repositories/`.
- **Constructor injection** only. No `@Autowired` on fields.
- **Records for DTOs.** Entities stay classes (JPA requires it).
- **No Lombok.** Java 25 has enough sugar.
- **Package-private by default.** Public only what crosses package boundaries.
- **Validation at the edge** — `@Valid` on controller params, never inside services.
- **`@Transactional` on service methods**, not on controllers or repositories.
  `readOnly = true` for queries.
- **`open-in-view: false`** — always. Detect lazy-loading issues at test time.

### Error handling
- Throw domain exceptions (e.g. `ArticleNotFoundException`). Handle them
  centrally in `GlobalExceptionHandler` and return `ProblemDetail` (RFC 7807).
- Never return raw `Map<String, String>` error bodies.

### Database
- **UUIDs for primary keys**, generated in the application (`UUID.randomUUID()`),
  not by the DB. Easier for distributed scenarios and tests.
- **`TIMESTAMPTZ`** for all timestamps. Store UTC. The JVM is configured to
  use UTC in `application.yml`.
- One Flyway migration per logical change. Filename: `V{n}__short_description.sql`.
- **Never modify a merged migration.** Add a new one.

### Testing
- **Default to integration tests with Testcontainers.** Spin up a real Postgres.
  Run through the real HTTP stack with RestAssured. Unit tests are for pure
  logic (parsers, formatters) — not for things that touch Spring.
- **Avoid `@MockBean`** unless mocking an external HTTP service. If you find
  yourself mocking three layers, the test is testing the wrong thing.
- **Each test cleans its own state** (e.g. `repository.deleteAll()` in
  `@BeforeEach`). Do not rely on `@DirtiesContext` — it's slow.
- **Run via Testcontainers locally too**: launch `TestLectioApplication` from
  the IDE. No `docker-compose up` needed for dev work.

### Spring Boot 4 specifics
- Virtual threads are **enabled** (`spring.threads.virtual.enabled: true`).
  Write blocking code (`RestClient`, JDBC) — virtual threads make it free.
  **Do not reach for WebFlux/reactive** without a concrete reason; we want to
  feel the pain points if any.
- Prefer `RestClient` over `RestTemplate` or `WebClient` for new HTTP code.
- Use `@HttpExchange` declarative interfaces for external API clients
  (Increment 2 will introduce one).

## Commands

```bash
# Run tests
./gradlew test

# Run all checks (compile, test, lint)
./gradlew check

# Run the app locally with a Testcontainers Postgres
# (use TestLectioApplication from IntelliJ — it boots Postgres + the app)

# Build
./gradlew bootJar
```

## Roadmap

This project is built in 7 weekend-sized increments. Current: **Increment 0**.

| #  | Increment                          | Status |
|----|------------------------------------|--------|
| 0  | Bootstrap: CRUD + Postgres + tests | 🚧 in progress |
| 1  | Hardened tests + CI                | ⏳ next |
| 2  | Article fetching + virtual threads | ⏳ |
| 3  | Observability (OTel + Grafana)     | ⏳ |
| 4  | Spring Security + JWT              | ⏳ |
| 5  | Kubernetes deploy (k3d + Helm)     | ⏳ |
| 6  | Spring AI summaries via Claude     | ⏳ |
| 7  | GraalVM native image               | ⏳ |

## Working with Claude Code on this repo

When asking Claude Code to make changes:

1. **Be concrete.** "Add a `markRead` endpoint that returns 204" beats
   "improve the API".
2. **Prefer one-feature-at-a-time prompts.** Adding an endpoint, a migration,
   and a test in one prompt is fine. Restructuring three packages in one
   prompt is not.
3. **Always ask for the migration first**, then the entity, then the repo,
   then the service, then the controller, then the test. The order matters
   because earlier files inform later ones.
4. **Run `./gradlew check` after every change.** If Claude proposes a change,
   verify it builds before continuing.
5. **Read the diff before committing.** Claude is fast but not always right.

### Things Claude should *not* do without asking
- Bump Spring Boot, Java, or any major dependency version.
- Add Lombok, MapStruct, or any code-generation library.
- Switch from JPA to JDBC or vice versa.
- Add a new module/subproject.
- Modify Flyway migrations that are already committed.
- Add reactive types (`Mono`, `Flux`) to a non-reactive endpoint.

If unsure, ask in the chat before changing.
