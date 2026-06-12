package tests;

import base.BaseTest;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

/**
 * ──────────────────────────────────────────────────────────────────────────────
 * TOPIC: JSON Schema Validation
 * Covers: validating a response against a JSON Schema (.json) file stored
 *         in src/test/resources/schemas/
 *
 * Why schema validation?
 *   - Catches contract breaks (field removed, type changed) without knowing
 *     specific values — ideal for regression safety on 3rd-party APIs.
 * ──────────────────────────────────────────────────────────────────────────────
 */
public class JsonSchemaValidationTests extends BaseTest {

    /**
     * CONCEPT: Validate a single-object response against a schema
     * matchesJsonSchemaInClasspath() loads the file from the classpath
     * (src/test/resources) and validates every field type, required constraint,
     * and additional-properties rule.
     *
     * Schema: src/test/resources/schemas/post-schema.json
     */
    @Test
    public void testPostResponseMatchesSchema() {
        given()
            .spec(requestSpec)
        .when()
            .get("/posts/1")
        .then()
            .statusCode(200)
            .body(matchesJsonSchemaInClasspath("schemas/post-schema.json"));
    }

    /**
     * CONCEPT: Validate a user object (with nested objects) against a schema
     * The user schema defines address, geo, and company as nested objects —
     * the validator recursively checks their structure too.
     *
     * Schema: src/test/resources/schemas/user-schema.json
     */
    @Test
    public void testUserResponseMatchesSchema() {
        given()
            .spec(requestSpec)
        .when()
            .get("/users/1")
        .then()
            .statusCode(200)
            .body(matchesJsonSchemaInClasspath("schemas/user-schema.json"));
    }

    /**
     * CONCEPT: Schema validation + field value assertion combined
     * You can chain body(matchesJsonSchema...) with additional body(..., matcher)
     * assertions in the same then() block.
     */
    @Test
    public void testSchemaAndValueAssertionTogether() {
        given()
            .spec(requestSpec)
        .when()
            .get("/posts/5")
        .then()
            .statusCode(200)
            .body(matchesJsonSchemaInClasspath("schemas/post-schema.json"))  // structural check
            .body("id", org.hamcrest.Matchers.equalTo(5));                    // value check
    }
}
