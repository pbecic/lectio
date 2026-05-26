package dev.lectio.article;

import dev.lectio.TestcontainersConfiguration;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;

import java.util.Map;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
class ArticleControllerIntegrationTest {

    @LocalServerPort int port;
    @Autowired ArticleRepository repository;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        repository.deleteAll();
    }

    @Test
    void createArticle_returns201WithLocationAndBody() {
        var payload = Map.of(
                "url", "https://martinfowler.com/articles/microservices.html",
                "title", "Microservices",
                "author", "Martin Fowler"
        );

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(payload)
            .when()
                .post("/api/articles")
            .then()
                .statusCode(201)
                .header("Location", notNullValue())
                .body("title", equalTo("Microservices"))
                .body("status", equalTo("PENDING"));
    }

    @Test
    void createArticle_withInvalidUrl_returns400() {
        var payload = Map.of(
                "url", "not-a-url",
                "title", "x"
        );

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(payload)
            .when()
                .post("/api/articles")
            .then()
                .statusCode(400)
                .body("title", equalTo("Validation failed"));
    }

    @Test
    void getArticle_notFound_returns404() {
        RestAssured.given()
            .when()
                .get("/api/articles/00000000-0000-0000-0000-000000000000")
            .then()
                .statusCode(404);
    }
}
