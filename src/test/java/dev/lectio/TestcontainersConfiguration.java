package dev.lectio;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Shared Testcontainers setup. Imported by integration tests via @Import,
 * and also used by TestLectioApplication for local dev runs.
 *
 * Note on PostgreSQLContainer location:
 * Testcontainers 2.0 moved this class to org.testcontainers.postgresql,
 * but the old org.testcontainers.containers location still works and is
 * currently the most reliable choice with Spring Boot 4's @ServiceConnection
 * (see spring-projects/spring-boot#47639 for R2DBC discovery issue with the
 * new location). We'll migrate when that's resolved.
 */
@TestConfiguration(proxyBeanMethods = false)
@SuppressWarnings("deprecation")
public class TestcontainersConfiguration {

    @Bean
    @ServiceConnection
    PostgreSQLContainer<?> postgresContainer() {
        return new PostgreSQLContainer<>(DockerImageName.parse("postgres:16-alpine"))
                .withReuse(true);
    }
}
