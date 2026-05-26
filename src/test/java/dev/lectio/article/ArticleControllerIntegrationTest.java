package dev.lectio.article;

import dev.lectio.TestcontainersConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test using TestRestTemplate (Spring Boot 4 location:
 * org.springframework.boot.resttestclient).
 *
 * Why TestRestTemplate and not RestAssured? RestAssured depends on Groovy 3
 * which has known incompatibilities with Java 24+ (NPE in Class.isAssignableFrom
 * from the Groovy metaclass cache). TestRestTemplate is native Spring Boot.
 *
 * In Spring Boot 4, TestRestTemplate is no longer auto-wired by default with
 * @SpringBootTest — we must add @AutoConfigureTestRestTemplate.
 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
@Import(TestcontainersConfiguration.class)
class ArticleControllerIntegrationTest {

    @Autowired TestRestTemplate restTemplate;
    @Autowired ArticleRepository repository;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    @Test
    @SuppressWarnings("unchecked")
    void createArticle_returns201WithLocationAndBody() {
        var payload = Map.of(
                "url", "https://martinfowler.com/articles/microservices.html",
                "title", "Microservices",
                "author", "Martin Fowler"
        );

        ResponseEntity<Map> response = restTemplate.postForEntity(
                "/api/articles", payload, Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getHeaders().getLocation()).isNotNull();
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("title")).isEqualTo("Microservices");
        assertThat(response.getBody().get("status")).isEqualTo("PENDING");
    }

    @Test
    @SuppressWarnings("unchecked")
    void createArticle_withInvalidUrl_returns400() {
        var payload = Map.of(
                "url", "not-a-url",
                "title", "x"
        );

        ResponseEntity<Map> response = restTemplate.postForEntity(
                "/api/articles", payload, Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("title")).isEqualTo("Validation failed");
    }

    @Test
    void getArticle_notFound_returns404() {
        var randomId = UUID.fromString("00000000-0000-0000-0000-000000000000");

        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/articles/" + randomId, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
