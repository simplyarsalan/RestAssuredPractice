package tests;

import base.BaseTest;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * ──────────────────────────────────────────────────────────────────────────────
 * TOPIC: RequestSpecification & ResponseSpecification
 * Covers: reusable specs, spec merging, DRY validation
 * ──────────────────────────────────────────────────────────────────────────────
 */
public class RequestSpecificationTests extends BaseTest {

    /**
     * CONCEPT: Custom RequestSpecification
     * Build a child spec on top of the base spec using addRequestSpecification().
     * This avoids duplicating base URI / content-type in every test.
     */
    @Test
    public void testCustomRequestSpec() {
        RequestSpecification pagedSpec = new RequestSpecBuilder()
                .addRequestSpecification(requestSpec)   // inherit base
                .addQueryParam("_limit", 5)             // layer additional params
                .addHeader("X-Test-Suite", "practice")
                .build();

        given()
            .spec(pagedSpec)
        .when()
            .get("/posts")
        .then()
            .statusCode(200)
            .body("size()", equalTo(5));
    }

    /**
     * CONCEPT: ResponseSpecification
     * Define expected response properties once; reuse across many tests.
     * Avoids copy-pasting the same .statusCode(200).contentType(JSON) everywhere.
     */
    @Test
    public void testCustomResponseSpec() {
        ResponseSpecification singlePostSpec = new ResponseSpecBuilder()
                .expectStatusCode(200)
                .expectContentType(ContentType.JSON)
                .expectBody("id",    notNullValue())
                .expectBody("title", not(emptyOrNullString()))
                .build();

        given()
            .spec(requestSpec)
        .when()
            .get("/posts/1")
        .then()
            .spec(singlePostSpec);   // apply the spec — then add more assertions below if needed
    }

    /**
     * CONCEPT: RequestSpec + ResponseSpec used together
     * The two specs separate "how to call" from "what to expect" — clean and readable.
     */
    @Test
    public void testBothSpecsTogether() {
        ResponseSpecification userSpec = new ResponseSpecBuilder()
                .expectStatusCode(200)
                .expectBody("email", containsString("@"))
                .build();

        given()
            .spec(requestSpec)
        .when()
            .get("/users/2")
        .then()
            .spec(userSpec)
            .body("username", not(emptyOrNullString()));  // additional assertion on top
    }
}
