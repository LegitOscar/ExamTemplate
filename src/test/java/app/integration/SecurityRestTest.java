package app.integration;

import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

public class SecurityRestTest extends IntegrationTestBase {

    @Test
    void testCannotAccessProtectedEndpointWithoutToken() {
        when()
                .get("/candidates")
                .then()
                .statusCode(401); // <- unauthorized expected
    }

    @Test
    void testLoginAndAccessProtectedEndpoint() {
        // Register user first
        given()
                .contentType(ContentType.JSON)
                .body("{\"username\": \"john\", \"password\": \"pass123\"}")
                .post("/auth/register")
                .then()
                .statusCode(201);

        // Login and get token
        String token = loginAndGetToken("john", "pass123");

        // Access protected endpoint
        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/candidates")
                .then()
                .statusCode(200);
    }

    @Test
    void testUserCannotAccessAdminEndpoint() {
        // Register & login
        given()
                .contentType(ContentType.JSON)
                .body("{\"username\": \"mike\", \"password\": \"pass123\"}")
                .post("/auth/register")
                .then()
                .statusCode(201);

        String token = loginAndGetToken("mike", "pass123");

        // Try an admin-only endpoint
        given()
                .header("Authorization", "Bearer " + token)
                .get("/protected/admin_demo")
                .then()
                .statusCode(403);
    }

}
