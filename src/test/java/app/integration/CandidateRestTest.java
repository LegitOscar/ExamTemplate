package app.integration;

import app.dtos.CandidateDTO;
import app.dtos.SkillDTO;
import app.entities.SkillCategory;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

public class CandidateRestTest extends IntegrationTestBase {

    @Test
    void testCreateCandidate() {

        CandidateDTO dto = CandidateDTO.builder()
                .name("Alice Johnson")
                .email("alice@example.com")
                .phone(5551234)
                .education("Computer Science")
                .build();

        given()
                .contentType(ContentType.JSON)
                .body(dto)
                .when()
                .post("/candidates")
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("name", equalTo("Alice Johnson"));
    }

    @Test
    void testGetAllCandidates() {
        when()
                .get("/candidates")
                .then()
                .statusCode(200)
                .body("$", notNullValue());
    }

    @Test
    void testAddSkillToCandidate() {

        // 1. Create a skill first
        SkillDTO skill = SkillDTO.builder()
                .name("Java")
                .category(SkillCategory.PROG_LANG)
                .build();

        int skillId =
                given()
                        .contentType(ContentType.JSON)
                        .body(skill)
                        .when()
                        .post("/skills")
                        .then()
                        .statusCode(201)
                        .extract()
                        .path("id");

        // 2. Create candidate
        CandidateDTO candidate = CandidateDTO.builder()
                .name("Bob Developer")
                .email("bob@example.com")
                .phone(1234567)
                .education("Software Engineering")
                .build();

        int candId =
                given()
                        .contentType(ContentType.JSON)
                        .body(candidate)
                        .when()
                        .post("/candidates")
                        .then()
                        .statusCode(201)
                        .extract()
                        .path("id");

        // 3. Add skill to candidate
        given()
                .when()
                .put("/candidates/" + candId + "/skills/" + skillId)
                .then()
                .statusCode(200)
                .body("skills.name", hasItem("Java"));
    }

    @Test
    void testGetCandidateById() {

        // Create candidate
        CandidateDTO dto = CandidateDTO.builder()
                .name("Chris Tester")
                .email("chris@example.com")
                .phone(2222222)
                .education("IT Academy")
                .build();

        int id =
                given()
                        .contentType(ContentType.JSON)
                        .body(dto)
                        .when()
                        .post("/candidates")
                        .then()
                        .statusCode(201)
                        .extract()
                        .path("id");

        // Fetch candidate
        when()
                .get("/candidates/" + id)
                .then()
                .statusCode(200)
                .body("name", equalTo("Chris Tester"));
    }
}
