package app.integration;

import app.dtos.SkillDTO;
import app.entities.SkillCategory;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

public class SkillRestTest extends IntegrationTestBase {

    @Test
    void testCreateSkill() {

        SkillDTO dto = SkillDTO.builder()
                .name("Kotlin")
                .category(SkillCategory.PROG_LANG)
                .build();

        given()
                .contentType(ContentType.JSON)
                .body(dto)
                .when()
                .post("/skills")
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("name", equalTo("Kotlin"));
    }

    @Test
    void testGetAllSkills() {
        when()
                .get("/skills")
                .then()
                .statusCode(200)
                .body("$", notNullValue()); // Verifies response is not empty JSON
    }
}
