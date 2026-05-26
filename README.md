# Lectio

Personal reading & knowledge hub. Built as a rolling learning lab for modern
Java + Spring Boot.

## Quick start

```bash
# 1. JDK 25 + Docker required (Docker for Testcontainers)
java -version   # → 25

# 2. Run tests (downloads everything on first run)
./gradlew test

# 3. Run the app locally (Testcontainers boots Postgres automatically)
# In IntelliJ: run `TestLectioApplication` from src/test/.../dev/lectio/
```

The app starts on `http://localhost:8080`.

```bash
# Create an article
curl -X POST http://localhost:8080/api/articles \
  -H 'Content-Type: application/json' \
  -d '{
    "url": "https://martinfowler.com/articles/microservices.html",
    "title": "Microservices",
    "author": "Martin Fowler"
  }'

# List
curl http://localhost:8080/api/articles
```

## Project conventions, roadmap, and Claude Code rules

All of that lives in [`CLAUDE.md`](./CLAUDE.md). Read it first.
