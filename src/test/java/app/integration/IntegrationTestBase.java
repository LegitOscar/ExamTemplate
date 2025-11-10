package app.integration;

import app.config.ApplicationConfig;
import app.config.HibernateConfig;
import io.javalin.Javalin;
import io.restassured.RestAssured;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import static io.restassured.RestAssured.given;

import io.restassured.http.ContentType;
import java.util.Map;

public abstract class IntegrationTestBase {

    protected static Javalin app;

    @BeforeAll
    static void setup() {
        // Ensure TestContainers database is used
        HibernateConfig.setTest(true);

        // Start server on port 0 → OS picks a free port
        app = ApplicationConfig.startServer(0);

        // Configure RestAssured to hit that server
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = app.port();
        RestAssured.basePath = "/api";
    }

    protected String loginAndGetToken(String username, String password) {
        return given()
                .contentType(ContentType.JSON)
                .body(Map.of("username", username, "password", password))
                .post("/auth/login")
                .then()
                .statusCode(200)
                .extract()
                .path("token");
    }


    @AfterAll
    static void teardown() {
        if (app != null) {
            app.stop();
        }
    }
}
