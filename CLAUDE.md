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
- **JUnit 5 + Testcontainers 2.0 + TestRestTemplate** for tests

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
- **Constructor injection** only. No `@Autowired` on fields (except in tests).
- **Records for DTOs.** Entities stay classes (JPA requires it).
- **No Lombok.** Java 25 has enough sugar.
- **One public top-level type per file.** Don't pile records/classes into one
  source file — javac warns with `[auxiliaryclass]` and the linter complains.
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
  Run through the real HTTP stack with `TestRestTemplate`. Unit tests are for
  pure logic (parsers, formatters) — not for things that touch Spring.
- **Avoid `@MockitoBean`** unless mocking an external HTTP service. If you find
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

## Known gotchas in the current stack

These are real footguns we hit during Increment 0. Don't reintroduce them.

### 1. Spring Boot 4 is fully modular — auto-config lives in starters
`flyway-core` alone is **not enough** in Boot 4. The starter
`spring-boot-starter-flyway` must be present for migrations to run at startup.
Same pattern for many other libs: H2, Liquibase, etc. When adding a new
technology, **always use the corresponding starter**, not raw libraries.

### 2. Testcontainers 2.0 broke artifact names and class packages
- Old: `org.testcontainers:junit-jupiter` → New: `org.testcontainers:testcontainers-junit-jupiter`
- Old: `org.testcontainers:postgresql`    → New: `org.testcontainers:testcontainers-postgresql`
- `PostgreSQLContainer` moved to `org.testcontainers.postgresql` package.
  We currently keep the old `org.testcontainers.containers` import because of
  Spring Boot bug [#47639](https://github.com/spring-projects/spring-boot/issues/47639)
  with `@ServiceConnection` and R2DBC. Migrate later.

### 3. TestRestTemplate moved in Spring Boot 4
- Old package: `org.springframework.boot.test.web.client.TestRestTemplate`
- New package: `org.springframework.boot.resttestclient.TestRestTemplate`
- New deps required: `spring-boot-resttestclient` (test) + `spring-boot-restclient` (test)
- **No longer auto-wired by `@SpringBootTest`** — add `@AutoConfigureTestRestTemplate`
  to the test class.

### 4. RestAssured + Java 24+ is broken
Don't use RestAssured. It pulls Groovy 3 transitively, which has known
incompatibilities with Java 24+ (NPE in `Class.isAssignableFrom` from the Groovy
metaclass cache). Use `TestRestTemplate` (or `MockMvcTester` for unit-style
controller tests) instead.

### 5. PostgreSQLContainer deprecation warning
The old `org.testcontainers.containers.PostgreSQLContainer` import works but is
deprecated. We use `@SuppressWarnings("deprecation")` on
`TestcontainersConfiguration` until the Spring Boot bug above is fixed.

### 6. Gradle 8.14 can't *run* on Java 25 — use a toolchain split
Gradle 8.14 only supports running on Java ≤24. On Java 25 its bundled Groovy
script compiler dies with `Unsupported class file major version 69` before
configuration even starts. The build script's `JavaLanguageVersion.of(25)`
toolchain handles compile + test, but **the Gradle daemon itself must run on
JDK 21 (or 24)**.
- Locally: keep `JAVA_HOME` pointed at JDK 21; Gradle auto-detects JDK 25
  from standard install paths for the toolchain.
- CI: install both JDKs via `actions/setup-java@v4` multi-version syntax,
  and pass
  `-Porg.gradle.java.installations.fromEnv=JAVA_HOME_25_X64,JAVA_HOME_21_X64`
  on the `gradlew` invocation so Gradle finds the toolchain candidates.
- Don't bump Gradle to 9.x silently to fix this — that's an ask-first change
  (see the "Things Claude should not do" list).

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

This project is built in 7 weekend-sized increments. Current: **Increment 1**.

| #  | Increment                          | Status |
|----|------------------------------------|--------|
| 0  | Bootstrap: CRUD + Postgres + tests | ✅ done |
| 1  | Hardened tests + CI + GitHub Actions | 🚧 next |
| 2  | Article fetching + virtual threads | ⏳ |
| 3  | Observability (OTel + Grafana)     | ⏳ |
| 4  | Spring Security + JWT              | ⏳ |
| 5  | Kubernetes deploy (k3d + Helm)     | ⏳ |
| 6  | Spring AI summaries via Ollama (Qwen 2.5 7B) | ⏳ |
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
- Add RestAssured (use TestRestTemplate; see gotcha #4 above).
- Switch from JPA to JDBC or vice versa.
- Add a new module/subproject.
- Modify Flyway migrations that are already committed.
- Add reactive types (`Mono`, `Flux`) to a non-reactive endpoint.
- Switch from `dockerd (moby)` to `containerd` in Rancher Desktop — our build
  expects `docker compose` v2 commands.

If unsure, ask in the chat before changing.

## Local environment notes

- **Dev machine:** Dell Latitude 5521, i7-11850H, 32GB RAM (no dedicated GPU)
- **OS:** Windows 11 Enterprise
- **Container runtime:** Rancher Desktop with `dockerd (moby)` engine
- **AI inference (for Increment 6):** Ollama in container, Qwen 2.5 7B,
  ~6.6 tokens/sec on CPU (validated). Run `docker compose up -d` from
  the `ollama/` folder when needed.
