package tests;

import base.BaseTest;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * ──────────────────────────────────────────────────────────────────────────────
 * TOPIC: Authentication
 * Covers: Basic, Preemptive Basic, Bearer/OAuth2, API Key (header + query param)
 *
 * Note: JSONPlaceholder ignores auth completely — status 200 confirms the
 * request was formed correctly. Credentials are intentionally fake.
 * ──────────────────────────────────────────────────────────────────────────────
 */
public class AuthenticationTests extends BaseTest {

    /**
     * CONCEPT: Basic Authentication
     * auth().basic(user, password) → adds "Authorization: Basic <base64>" header.
     * Rest Assured waits for a 401 challenge before sending credentials (RFC-compliant).
     */
    @Test
    public void testBasicAuth() {
        given()
            .spec(requestSpec)
            .auth().basic("testuser", "testpassword")
        .when()
            .get("/posts/1")
        .then()
            .statusCode(200)
            .body("id", equalTo(1));
    }

    /**
     * CONCEPT: Preemptive Basic Authentication
     * Sends credentials on the FIRST request without waiting for a 401 challenge.
     * More efficient when you know auth is always required.
     */
    @Test
    public void testPreemptiveBasicAuth() {
        given()
            .spec(requestSpec)
            .auth().preemptive().basic("admin", "admin123")
        .when()
            .get("/posts/1")
        .then()
            .statusCode(200);
    }

    /**
     * CONCEPT: Bearer Token / OAuth2
     * auth().oauth2(token) → adds "Authorization: Bearer <token>" header.
     * Used with JWT tokens returned by an identity provider (Auth0, Okta, Keycloak…).
     */
    @Test
    public void testBearerTokenAuth() {
        String fakeJwt = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.practice.signature";

        given()
            .spec(requestSpec)
            .auth().oauth2(fakeJwt)
        .when()
            .get("/posts/1")
        .then()
            .statusCode(200);
    }

    /**
     * CONCEPT: API Key passed as a custom request header
     * Many APIs use "X-API-Key" or "Authorization" with a static key.
     */
    @Test
    public void testApiKeyAsHeader() {
        given()
            .spec(requestSpec)
            .header("X-API-Key", "my-secret-api-key-123")
        .when()
            .get("/posts/1")
        .then()
            .statusCode(200);
    }

    /**
     * CONCEPT: API Key passed as a query parameter
     * Less secure than headers (keys appear in server logs) but still common.
     * e.g. GET /posts?api_key=xxx
     */
    @Test
    public void testApiKeyAsQueryParam() {
        given()
            .spec(requestSpec)
            .queryParam("api_key", "my-secret-api-key-123")
        .when()
            .get("/posts/1")
        .then()
            .statusCode(200);
    }
}
