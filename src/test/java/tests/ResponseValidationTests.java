package tests;

import base.BaseTest;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * ──────────────────────────────────────────────────────────────────────────────
 * TOPIC: Response Validation
 * Covers: status codes, response time, body matchers, array assertions,
 *         content type, nested field checks
 * ──────────────────────────────────────────────────────────────────────────────
 */
public class ResponseValidationTests extends BaseTest {

    /**
     * CONCEPT: Status code validation for different HTTP verbs
     * 200 GET, 201 POST, 404 not-found — know your HTTP semantics.
     */
    @Test
    public void testStatusCodeVariants() {
        // 200 OK
        given().spec(requestSpec).when().get("/posts/1").then().statusCode(200);

        // 404 Not Found (non-existent resource)
        given().spec(requestSpec).when().get("/posts/99999").then().statusCode(404);

        // 201 Created
        given()
            .spec(requestSpec)
            .body("{\"title\":\"t\",\"body\":\"b\",\"userId\":1}")
        .when()
            .post("/posts")
        .then()
            .statusCode(201);
    }

    /**
     * CONCEPT: Response time assertion
     * .time(lessThan(N)) asserts the entire round-trip is under N milliseconds.
     */
    @Test
    public void testResponseTime() {
        given()
            .spec(requestSpec)
        .when()
            .get("/posts/1")
        .then()
            .time(lessThan(5000L));
    }

    /**
     * CONCEPT: Body field assertions using Hamcrest matchers
     * Key matchers: equalTo, not, notNullValue, emptyOrNullString,
     *               containsString, instanceOf, greaterThan, lessThan
     */
    @Test
    public void testBodyFieldAssertions() {
        given()
            .spec(requestSpec)
        .when()
            .get("/posts/1")
        .then()
            .statusCode(200)
            // field "body" is the JSON key — same name as the RA method, but RA resolves context correctly
            .body("id",     equalTo(1))
            .body("userId", equalTo(1))
            .body("title",  not(emptyOrNullString()))
            .body("body",   not(emptyOrNullString()))
            .body("title",  instanceOf(String.class));
    }

    /**
     * CONCEPT: Validating array / list responses
     * hasSize(), everyItem(), greaterThan() — applied to the root JSON array.
     */
    @Test
    public void testArrayResponseValidation() {
        given()
            .spec(requestSpec)
        .when()
            .get("/posts")
        .then()
            .statusCode(200)
            .body("",        hasSize(100))                         // root array has 100 items
            .body("id",      everyItem(notNullValue()))            // every id is present
            .body("userId",  everyItem(lessThanOrEqualTo(10)))     // userId 1-10 for all posts
            .body("title",   everyItem(not(emptyOrNullString()))); // no blank titles
    }

    /**
     * CONCEPT: Content type validation
     * contentType() is shorthand for .header("Content-Type", containsString(...))
     */
    @Test
    public void testContentTypeValidation() {
        given()
            .spec(requestSpec)
        .when()
            .get("/posts/1")
        .then()
            .contentType("application/json");
    }

    /**
     * CONCEPT: Validating nested fields
     * Use dot notation: "address.city", "company.name"
     */
    @Test
    public void testNestedFieldValidation() {
        given()
            .spec(requestSpec)
        .when()
            .get("/users/1")
        .then()
            .statusCode(200)
            .body("address.city",       not(emptyOrNullString()))
            .body("address.geo.lat",    not(emptyOrNullString()))
            .body("company.name",       not(emptyOrNullString()))
            .body("email",              containsString("@"));
    }
}
