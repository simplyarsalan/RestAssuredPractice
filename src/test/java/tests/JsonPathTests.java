package tests;

import base.BaseTest;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.testng.Assert.*;

/**
 * ──────────────────────────────────────────────────────────────────────────────
 * TOPIC: JsonPath
 * Covers: single value extraction, dot-notation nesting, list extraction,
 *         Groovy-style filtering, in-chain assertions, standalone JsonPath
 * ──────────────────────────────────────────────────────────────────────────────
 */
public class JsonPathTests extends BaseTest {

    /**
     * CONCEPT: Extract single values using jsonPath()
     * getString / getInt / getBoolean / getFloat — typed getters prevent cast errors.
     */
    @Test
    public void testExtractSingleValues() {
        Response response = given()
            .spec(requestSpec)
        .when()
            .get("/users/1")
        .then()
            .statusCode(200)
            .extract().response();

        int    id       = response.jsonPath().getInt("id");
        String username = response.jsonPath().getString("username");
        String email    = response.jsonPath().getString("email");

        assertEquals(id, 1);
        assertEquals(username, "Bret");
        assertTrue(email.contains("@"));
    }

    /**
     * CONCEPT: Dot notation for nested JSON fields
     * "address.city"    → { "address": { "city": "..." } }
     * "address.geo.lat" → two levels deep
     */
    @Test
    public void testNestedFieldExtraction() {
        Response response = given()
            .spec(requestSpec)
        .when()
            .get("/users/1")
        .then()
            .statusCode(200)
            .extract().response();

        String city    = response.jsonPath().getString("address.city");
        String lat     = response.jsonPath().getString("address.geo.lat");
        String company = response.jsonPath().getString("company.name");

        assertNotNull(city,    "city should not be null");
        assertNotNull(lat,     "lat should not be null");
        assertNotNull(company, "company name should not be null");

        System.out.println("city=" + city + "  lat=" + lat + "  company=" + company);
    }

    /**
     * CONCEPT: Extract a list of values from an array response
     * getList("field") collects every occurrence of "field" across all array elements.
     */
    @Test
    public void testExtractListOfValues() {
        Response response = given()
            .spec(requestSpec)
        .when()
            .get("/posts")
        .then()
            .statusCode(200)
            .extract().response();

        List<Integer> userIds = response.jsonPath().getList("userId");
        List<String>  titles  = response.jsonPath().getList("title");

        assertEquals(titles.size(), 100);
        assertTrue(userIds.stream().allMatch(id -> id >= 1 && id <= 10));
    }

    /**
     * CONCEPT: Groovy-style filtering with findAll { condition }
     * Lets you filter array elements server-side without Java stream boilerplate.
     */
    @Test
    public void testFilterWithGroovyExpression() {
        Response response = given()
            .spec(requestSpec)
        .when()
            .get("/posts")
        .then()
            .statusCode(200)
            .extract().response();

        // Find all posts whose userId == 1
        List<Integer> user1PostIds = response.jsonPath()
                .getList("findAll { it.userId == 1 }.id");

        assertFalse(user1PostIds.isEmpty(), "User 1 should have posts");
        System.out.println("Post IDs by user 1: " + user1PostIds);

        // Find the first post with a title containing "qui"
        String matchedTitle = response.jsonPath()
                .getString("find { it.title.contains('qui') }.title");
        System.out.println("First title containing 'qui': " + matchedTitle);
    }

    /**
     * CONCEPT: JsonPath assertions directly inside the then() block
     * body("path", matcher) — no need to extract a Response object.
     */
    @Test
    public void testJsonPathInThenBlock() {
        given()
            .spec(requestSpec)
        .when()
            .get("/users")
        .then()
            .statusCode(200)
            .body("email",         everyItem(containsString("@")))
            .body("address.city",  hasSize(10))            // 10 users → 10 cities
            .body("company.name",  everyItem(not(emptyOrNullString())));
    }

    /**
     * CONCEPT: Standalone JsonPath on a raw JSON string
     * Useful for validating response bodies stored as strings, or from files.
     */
    @Test
    public void testStandaloneJsonPath() {
        String rawJson = "{\"user\":{\"id\":42,\"name\":\"Alice\",\"scores\":[10,20,30]}}";
        JsonPath jp = new JsonPath(rawJson);

        assertEquals((int) jp.getInt("user.id"), 42);
        assertEquals(jp.getString("user.name"), "Alice");
        assertEquals(jp.getList("user.scores").size(), 3);
        assertEquals((int) jp.getInt("user.scores[2]"), 30);  // array index access
    }
}
