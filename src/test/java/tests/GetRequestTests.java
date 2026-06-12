package tests;

import base.BaseTest;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.testng.Assert.*;

/**
 * ──────────────────────────────────────────────────────────────────────────────
 * TOPIC: GET Requests
 * Covers: BDD style, path params, query params, response extraction
 * ──────────────────────────────────────────────────────────────────────────────
 */
public class GetRequestTests extends BaseTest {

    /**
     * CONCEPT: Simple GET — BDD style (given / when / then)
     * The three blocks map to: arrange → act → assert
     */
    @Test
    public void testGetAllPosts() {
        given()
            .spec(requestSpec)
        .when()
            .get("/posts")
        .then()
            .statusCode(200)
            .contentType("application/json")
            .body("size()", equalTo(100));   // JSONPlaceholder returns 100 posts
    }

    /**
     * CONCEPT: Path parameter
     * pathParam("id", 1)  →  resolves {id} in the URL template
     */
    @Test
    public void testGetPostByPathParam() {
        given()
            .spec(requestSpec)
            .pathParam("id", 1)
        .when()
            .get("/posts/{id}")
        .then()
            .statusCode(200)
            .body("id",    equalTo(1))
            .body("title", not(emptyOrNullString()));
    }

    /**
     * CONCEPT: Query parameter
     * queryParam("postId", 1)  →  appends ?postId=1 to the URL
     */
    @Test
    public void testGetCommentsByQueryParam() {
        given()
            .spec(requestSpec)
            .queryParam("postId", 1)
        .when()
            .get("/comments")
        .then()
            .statusCode(200)
            .body("size()",  greaterThan(0))
            .body("postId",  everyItem(equalTo(1)));   // all comments belong to postId=1
    }

    /**
     * CONCEPT: Extracting a Response object for TestNG assertions
     * Use .extract() inside then() or capture the whole Response before then()
     */
    @Test
    public void testExtractResponseAndAssert() {
        Response response = given()
            .spec(requestSpec)
        .when()
            .get("/users/1")
        .then()
            .statusCode(200)
            .extract().response();

        assertEquals(response.jsonPath().getString("username"), "Bret");
        assertNotNull(response.jsonPath().getString("email"));
        assertTrue(response.time() < 5000, "Response took too long");
    }

    /**
     * CONCEPT: Extracting a single field directly from the chain
     * .extract().path("field") returns the typed value without needing Response
     */
    @Test
    public void testExtractSingleFieldFromChain() {
        String email = given()
            .spec(requestSpec)
        .when()
            .get("/users/1")
        .then()
            .statusCode(200)
            .extract().path("email");

        assertTrue(email.contains("@"), "Email should contain @");
    }
}
