# First-time setup

Follow these steps once after unzipping the project.

## 1. Prerequisites

- **JDK 25** installed and on PATH (`java -version` → `25`)
- **Docker Desktop** running (for Testcontainers)
- **IntelliJ IDEA** (Community or Ultimate)
- **git**

## 2. Initialize git

```bash
cd lectio
git init
git add .
git commit -m "Initial bootstrap: Spring Boot 4.0.6 + Java 25 + Postgres + Testcontainers"
```

## 3. Generate the Gradle wrapper jar

The wrapper properties are included, but the `gradle-wrapper.jar` binary is not
(can't be reliably distributed via text). Generate it once:

**Option A — if you have Gradle installed system-wide:**
```bash
gradle wrapper
```

**Option B — via IntelliJ (recommended):**
1. Open IntelliJ → `File → Open` → select the `lectio` folder
2. IntelliJ detects the `build.gradle.kts` and offers to import as a Gradle
   project. Accept.
3. IntelliJ ships with its own Gradle and will set up the wrapper automatically
   on the first sync. You'll see `gradle-wrapper.jar` appear under
   `gradle/wrapper/`.

After this, `./gradlew` works from the terminal.

## 4. Verify the build

```bash
./gradlew check
```

First run downloads Spring Boot, Postgres image, and the test runner.
Expected output: `BUILD SUCCESSFUL` with 3 tests passed.

## 5. Run the app

In IntelliJ, right-click `src/test/java/dev/lectio/TestLectioApplication` →
`Run`. Testcontainers will boot a Postgres for you; the app starts on `:8080`.

## 6. Install Claude Code

```bash
npm install -g @anthropic-ai/claude-code
cd lectio
claude
```

Claude Code will pick up `CLAUDE.md` and `.claude/commands/*.md` automatically.
First thing to try once it's running:

```
/increment-status
```

That's it — you're ready for Increment 0's first real task.
