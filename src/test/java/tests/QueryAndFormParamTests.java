package tests;

import base.BaseTest;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * ──────────────────────────────────────────────────────────────────────────────
 * TOPIC: Query Parameters & Form Parameters
 * Covers: single param, multiple params, Map params, multi-value params,
 *         form params (application/x-www-form-urlencoded)
 * ──────────────────────────────────────────────────────────────────────────────
 */
public class QueryAndFormParamTests extends BaseTest {

    /**
     * CONCEPT: Single query parameter
     * queryParam("key", value) appends ?key=value to the URL.
     */
    @Test
    public void testSingleQueryParam() {
        given()
            .spec(requestSpec)
            .queryParam("userId", 1)          // → GET /posts?userId=1
        .when()
            .get("/posts")
        .then()
            .statusCode(200)
            .body("userId", everyItem(equalTo(1)));   // all posts belong to userId=1
    }

    /**
     * CONCEPT: Multiple query parameters chained
     * JSONPlaceholder supports _page and _limit for pagination.
     */
    @Test
    public void testMultipleQueryParamsChained() {
        given()
            .spec(requestSpec)
            .queryParam("_page",  1)
            .queryParam("_limit", 5)           // → GET /posts?_page=1&_limit=5
        .when()
            .get("/posts")
        .then()
            .statusCode(200)
            .body("size()", equalTo(5));
    }

    /**
     * CONCEPT: Query params supplied as a Map
     * Cleaner when you have many params built programmatically.
     */
    @Test
    public void testQueryParamsFromMap() {
        Map<String, Object> params = new HashMap<>();
        params.put("_page",  2);
        params.put("_limit", 3);

        given()
            .spec(requestSpec)
            .queryParams(params)               // → GET /posts?_page=2&_limit=3
        .when()
            .get("/posts")
        .then()
            .statusCode(200)
            .body("size()", equalTo(3));
    }

    /**
     * CONCEPT: Multi-value query parameter (same key, multiple values)
     * Produces: ?id=1&id=2&id=3
     * JSONPlaceholder doesn't filter by this, but the syntax is demonstrated
     * for real APIs that support it (e.g. Spring's @RequestParam List<Integer> id).
     */
    @Test
    public void testMultiValueQueryParam() {
        given()
            .spec(requestSpec)
            .queryParam("id", 1)
            .queryParam("id", 2)               // → GET /posts?id=1&id=2&id=3
            .queryParam("id", 3)
        .when()
            .get("/posts")
        .then()
            .statusCode(200);
            // Real API example: .body("size()", equalTo(3))
    }

    /**
     * CONCEPT: Form parameters (application/x-www-form-urlencoded)
     * formParam() sends data as URL-encoded key=value pairs in the request body.
     * Common in: HTML form submissions, OAuth2 token requests.
     *
     * Note: contentType is overridden to URLENC for this test only.
     */
    @Test
    public void testFormParams() {
        given()
            .baseUri("https://jsonplaceholder.typicode.com")
            .contentType("application/x-www-form-urlencoded; charset=utf-8")
            .formParam("title",  "form-title")
            .formParam("body",   "form-body")
            .formParam("userId", 1)
        .when()
            .post("/posts")
        .then()
            .statusCode(201);
    }
}
