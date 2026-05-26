plugins {
    java
    id("org.springframework.boot") version "4.0.6"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "dev.lectio"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    // Web + validation
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-validation")

    // Persistence
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")

    // Spring Boot 4 changed Flyway integration: flyway-core alone no longer
    // triggers auto-configuration. The starter is now required for migrations
    // to run automatically at startup.
    implementation("org.springframework.boot:spring-boot-starter-flyway")
    implementation("org.flywaydb:flyway-database-postgresql")
    runtimeOnly("org.postgresql:postgresql")

    // Actuator for health + future observability
    implementation("org.springframework.boot:spring-boot-starter-actuator")

    // Dev convenience
    developmentOnly("org.springframework.boot:spring-boot-devtools")

    // --- Test ---
    // Spring Boot 4 introduced RestTestClient as the modern fluent API for
    // integration tests, replacing TestRestTemplate which is heading toward
    // deprecation. Requires two extra deps (resttestclient + restclient).
    // We avoid RestAssured: it depends on Groovy 3 which has known
    // incompatibilities with Java 24+ (NPE in Class.isAssignableFrom from
    // the Groovy metaclass cache).
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.boot:spring-boot-resttestclient")
    testImplementation("org.springframework.boot:spring-boot-restclient")
    testImplementation("org.springframework.boot:spring-boot-testcontainers")
    // Testcontainers 2.0 renamed all module artifacts to use the `testcontainers-` prefix.
    testImplementation("org.testcontainers:testcontainers-junit-jupiter")
    testImplementation("org.testcontainers:testcontainers-postgresql")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test> {
    useJUnitPlatform()
}

tasks.withType<JavaCompile> {
    options.compilerArgs.addAll(listOf("-Xlint:all", "-parameters"))
}
