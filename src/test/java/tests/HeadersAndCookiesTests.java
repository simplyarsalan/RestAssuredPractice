package tests;

import base.BaseTest;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.testng.Assert.*;

/**
 * ──────────────────────────────────────────────────────────────────────────────
 * TOPIC: Headers & Cookies
 * Covers: setting request headers, asserting response headers, cookie API
 * ──────────────────────────────────────────────────────────────────────────────
 */
public class HeadersAndCookiesTests extends BaseTest {

    /**
     * CONCEPT: Setting request headers
     * header("key", "value")  — single header
     * headers(map)            — multiple headers at once
     */
    @Test
    public void testAddRequestHeaders() {
        given()
            .spec(requestSpec)
            .header("Accept",       "application/json")
            .header("X-Request-ID", "req-abc-001")
            .header("X-Client",     "rest-assured-practice")
        .when()
            .get("/posts/1")
        .then()
            .statusCode(200);
    }

    /**
     * CONCEPT: Asserting response headers in then() block
     * Use header("Header-Name", matcher) to validate response headers.
     */
    @Test
    public void testAssertResponseHeaders() {
        given()
            .spec(requestSpec)
        .when()
            .get("/posts/1")
        .then()
            .statusCode(200)
            .header("Content-Type", containsString("application/json"))
            .header("Content-Type", notNullValue());
    }

    /**
     * CONCEPT: Extracting response headers into a Response object
     * Useful when you need to inspect headers programmatically or log them.
     */
    @Test
    public void testExtractResponseHeaders() {
        Response response = given()
            .spec(requestSpec)
        .when()
            .get("/posts/1")
        .then()
            .statusCode(200)
            .extract().response();

        String contentType = response.header("Content-Type");
        assertTrue(contentType.contains("application/json"),
                "Expected JSON content type, got: " + contentType);

        // Print all headers — useful during exploratory testing
        System.out.println("=== Response Headers ===");
        response.headers().forEach(h -> System.out.println(h.getName() + ": " + h.getValue()));
    }

    /**
     * CONCEPT: Sending a cookie in a request
     * cookie("name", "value") adds a Cookie header to the request.
     * In real apps: session tokens, CSRF tokens, A/B testing flags, etc.
     */
    @Test
    public void testSendCookieInRequest() {
        given()
            .spec(requestSpec)
            .cookie("session-id",  "abc123xyz")
            .cookie("preferences", "dark-mode=true")
        .when()
            .get("/posts/1")
        .then()
            .statusCode(200);  // JSONPlaceholder ignores cookies but the request is formed correctly
    }

    /**
     * CONCEPT: Reading cookies from a response
     * response.getCookie("name")  — single cookie value
     * response.cookies()          — all cookies as a Map
     *
     * JSONPlaceholder doesn't set cookies, so we print what we get and
     * demonstrate the API surface for real-project reference.
     */
    @Test
    public void testReadResponseCookies() {
        Response response = given()
            .spec(requestSpec)
        .when()
            .get("/posts/1");

        System.out.println("=== Response Cookies ===");
        System.out.println(response.cookies());

        // In a real login flow you would do:
        // String sessionToken = response.getCookie("JSESSIONID");
        // assertNotNull(sessionToken);
    }
}
