package app.restassured;

import app.config.ApplicationConfig;
import app.config.HibernateConfig;
import app.controllers.PlaceholderEOneController;
import app.dtos.PlaceholderEOneDTO;
import app.entities.PlaceholderEOne;
import app.routes.*;
import app.security.routes.SecurityRoutes;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.javalin.http.HttpStatus;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import io.restassured.response.ResponseBody;
import org.junit.jupiter.api.*;

import jakarta.persistence.EntityManagerFactory;
import java.time.LocalDate;
import java.util.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * TEMPLATE: RestAssured test for PlaceholderEOne (kan bruges til enhver entitet)
 *
 *  Formål:
 *  - Test REST endpoints (GET, POST, PUT, DELETE)
 *  - Test JSON output og DTO'er
 *  - Test statuskoder og fejl
 *
 * ⚙Krav:
 *  - Du har en Controller, DTO, DAO og entitet
 *  - ApplicationConfig og HibernateConfig er korrekt sat op
 *  - Security routes virker (valgfrit)
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class PlaceholderEOneTest {

    private static final String BASE_URL = "http://localhost:7777/api";
    private static final ObjectMapper jsonMapper = new ObjectMapper();

    private static ApplicationConfig appConfig;
    private static EntityManagerFactory emfTest;
    private static String securityToken;

    private Map<String, PlaceholderEOne> entities;

    // -------------------------------------------------------
    // SETUP FØR ALLE TESTS
    // -------------------------------------------------------
    @BeforeAll
    void setUpAll() {
        RestAssured.baseURI = BASE_URL;
        jsonMapper.findAndRegisterModules(); // nødvendig for fx LocalDate

        HibernateConfig.setTestMode(true);

        emfTest = HibernateConfig.getEntityManagerFactory();
        RestRoutes restRoutes = new RestRoutes();

        appConfig = ApplicationConfig.
                getInstance()
                .initiateServer()
                .checkSecurityRoles()
                .setGeneralExceptionHandling()
                .setRoute(restRoutes.getOpenRoutes())
                .setRoute(SecurityRoutes.getSecurityRoutes())
                .setRoute(SecurityRoutes.getSecuredRoutes())
                .setRoute(restRoutes.placeholderEOneRoutes) // Ret til korrekt endpointgruppe
                .setCORS()
                .setApiExceptionHandling()
                .startServer(7777);
    }

    // -------------------------------------------------------
    // STOP SERVER EFTER TESTS
    // -------------------------------------------------------
    @AfterAll
    void afterAll() {
        HibernateConfig.setTestMode(false);
        appConfig.stopServer();
    }

    // -------------------------------------------------------
    //  SETUP FØR HVERT TESTCASE
    // -------------------------------------------------------
    @BeforeEach
    void setUpEach() {
        // Her kan du kalde din TestUtils-klasse eller manuelt oprette testdata
        // Fx:
        // new TestUtils().createUsersAndRoles(emfTest);
        // entities = new TestUtils().createPlaceholderEOneEntities(emfTest);
    }

    // -------------------------------------------------------
    //  LOGIN (JWT)
    // -------------------------------------------------------
    private static void login(String username, String password) {
        ObjectNode objectNode = jsonMapper.createObjectNode()
                .put("username", username)
                .put("password", password);

        String loginInput = objectNode.toString();

        securityToken = given()
                .contentType("application/json")
                .body(loginInput)
                .when().post("/auth/login")
                .then()
                .extract().path("token");

        System.out.println("TOKEN ---> " + securityToken);
    }

    // -------------------------------------------------------
    // SIMPLE TESTS
    // -------------------------------------------------------
    @Test
    @DisplayName("Server er oppe")
    void testServerIsUp() {
        given()
                .when().get("/open/placeholderEOne")
                .then().statusCode(200);
    }

    @Test
    @DisplayName("Hent alle PlaceholderEOnes")
    void getAll() {
        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/placeholderEOne")
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(0)); // forventer >= 0 elementer
    }

    @Test
    @DisplayName("Hent én PlaceholderEOne med ID")
    void getOneById() {
        int testId = 1; // Ret evt. til eksisterende test-id
        given()
                .when()
                .get("/placeholderEOne/" + testId)
                .then()
                .statusCode(anyOf(is(200), is(404))); // Hvis ingen data, kan den returnere 404
    }

    // -------------------------------------------------------
    // POST / PUT / DELETE TESTS
    // -------------------------------------------------------
    @Test
    @DisplayName("Opret ny PlaceholderEOne")
    void testPostPlaceholderEOne() throws Exception {
        login("admin", "admin123");

        PlaceholderEOneDTO dto = new PlaceholderEOneDTO();
        dto.setName("TestName");
        dto.setAddress("TestAddress 123");
        dto.setType(PlaceholderEOne.PlaceholderType.TYPE_A); // fx enumværdi

        String requestBody = jsonMapper.writeValueAsString(dto);

        given()
                .header("Authorization", "Bearer " + securityToken)
                .contentType(ContentType.JSON)
                .body(requestBody)
                .when()
                .post("/placeholderEOne")
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("name", equalTo("TestName"));
    }

    @Test
    @DisplayName("Opdater PlaceholderEOne")
    void testPutPlaceholderEOne() throws Exception {
        int id = 1; // Ret til et gyldigt id
        PlaceholderEOneDTO dto = new PlaceholderEOneDTO();
        dto.setName("UpdatedName");
        dto.setAddress("NewAddress 99");
        dto.setType(PlaceholderEOne.PlaceholderType.TYPE_B);

        String body = jsonMapper.writeValueAsString(dto);

        given()
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .put("/placeholderEOne/" + id)
                .then()
                .statusCode(anyOf(is(200), is(404)));
    }

    @Test
    @DisplayName("Slet PlaceholderEOne")
    void testDeletePlaceholderEOne() {
        int id = 1; // Ret til gyldigt id
        given()
                .when()
                .delete("/placeholderEOne/" + id)
                .then()
                .statusCode(anyOf(is(200), is(204), is(404)));
    }

    // -------------------------------------------------------
    // JSONPATH / DTO VALIDATION
    // -------------------------------------------------------
    @Test
    @DisplayName("Test JSON-path og DTO parsing")
    void testJsonPathParsing() {
        Response response = given().when().get("/open/placeholderEOne");
        JsonPath jsonPath = response.jsonPath();

        List<Map<String, Object>> list = jsonPath.getList("$");
        System.out.println("LIST: " + list);

        assertThat(list, notNullValue());
    }

    // Kan jeg oprette en ny person i databasen gennem mit API, og får jeg det rigtige svar tilbage?
    @Test
    @DisplayName("Test POST of Entity Person to Database")
    public void postTest() throws JsonProcessingException {
        login("admin", "admin123");
        Person p1 = new Person("Helge", "Hansen","mail@mail.com", LocalDate.of(2002, 4, 23 ));
        PersonDTO pdto = new PersonDTO(p1);
//        jsonMapper.findAndRegisterModules(); // In order to use java 8 LocalDate
        String requestBody = jsonMapper.writeValueAsString(pdto);
        System.out.println("REQUEST BODY: " + requestBody);

        given()
                .accept("application/json")
                .header("Authorization", "Bearer "+securityToken)
                .header("Content-type", ContentType.JSON)
                .and()
                .body(requestBody)
                .when()
                .post("/person")
                .then()
                .assertThat()
                .statusCode(201)
                .body("id", notNullValue())
                .body("firstName", equalTo("Helge"))
                .body("email", equalTo("mail@mail.com"));
    }


// Virker mit GET endpoint, og bliver dataen fra databasen korrekt konverteret til DTO’er
    @Test
    @DisplayName("Test converting json path to DTOs")
    public void getAllParents() throws Exception {
        Person p1 = (Person) entities.get("Person1");
        Person p2 = (Person) entities.get("Person2");
        List<PersonDTO> personsDTOs;

        personsDTOs = given()
                .contentType("application/json")
                .when()
                .get("/person")
                .then()
                .extract()
                .body()
                .jsonPath()
                .getList("", PersonDTO.class);

        PersonDTO p1DTO = new PersonDTO(p1);
        PersonDTO p2DTO = new PersonDTO(p2);
        assertThat(personsDTOs, hasItems(p1DTO, p2DTO)); // remember to override equals in PersonDTO

    }

// Kan jeg hente én person fra mit API, og returnerer serveren de korrekte data?
    @Test
    @DisplayName("Test logging response")
    public void testPrintResponse() {
        Person person = (Person) entities.get("Person3");
        Response response = given().when().get("/person/" + person.getId());
        ResponseBody body = response.getBody();
        System.out.println(body.prettyPrint());

        response
                .then()
                .assertThat()
                .body("firstName", equalTo(person.getFirstName()));
    }

   // error handling test

    @Test
    @DisplayName("Test get a 404 status code when person not found")
    public void testError() {
        given()
                .contentType(ContentType.JSON)
//                .pathParam("id", p1.getId()).when()
                .get("/person/{id}", 999999999)
                .then()
                .log().body()
                .assertThat()
                .statusCode(HttpStatus.NOT_FOUND_404);
//                .body("code", equalTo(404))
//                .body("message", equalTo("The Parent entity with ID: 999999999 Was not found"));
    }

    // -------------------------------------------------------
    //  Eksempler på Hamcrest matchers (til eksamen)
    // -------------------------------------------------------
    @Test
    @DisplayName("Eksempel på Hamcrest matchers")
    void testHamcrestBasics() {
        String name = "Template";
        assertThat(name, not(emptyString()));
        assertThat(5, greaterThanOrEqualTo(5));
        assertThat(Arrays.asList("A", "B", "C"), hasSize(3));
    }

    @Test
    @DisplayName("Test hamcrest matcher: not, is, containsString")
    public void testMoreReadable() {
        System.out.println("Use the IS, NOT etc keywords for readability");
        String str1 = "text";
        String str2 = "texts";
        String str3 = "texts";
        String str4 = "These are several texts in one sentence";
        assertThat(str1, not(str2));
        assertThat(str2, is(str3));
        assertThat(str4, containsString(str2));
    }

    @Test
    @DisplayName("Test hamcrest matcher: samePropertyValuesAs")
    public void testCompareObjects() {
        System.out.println("Check if 2 instances has same property values (EG. use compare properties rather than objects");
        PlaceholderEOne person1 = new PlaceholderEOne("Abraham", "Henriksen", "a-henriksen@mail.com", LocalDate.of(2006, 2, 23));
        PlaceholderEOne person2 = new PlaceholderEOne("Benjamin", "Henriksen", "b-henriksen@mail.com", LocalDate.of(2006, 2, 23));
        PlaceholderEOne person3 = new PlaceholderEOne("Abraham", "Henriksen", "a-henriksen@mail.com", LocalDate.of(2006, 2, 23));
        assertThat(person1, samePropertyValuesAs(person3));
    }
}
