package dev.lectio;

import org.springframework.boot.SpringApplication;

/**
 * Run this from the IDE for local development.
 * It starts the app with a Testcontainers Postgres instead of requiring
 * a manual docker-compose. Hot-reload via Spring DevTools works as usual.
 */
public class TestLectioApplication {

    public static void main(String[] args) {
        SpringApplication.from(LectioApplication::main)
                .with(TestcontainersConfiguration.class)
                .run(args);
    }
}
