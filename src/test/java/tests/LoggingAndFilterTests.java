package tests;

import base.BaseTest;
import io.restassured.filter.log.LogDetail;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import org.testng.annotations.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static io.restassured.RestAssured.given;
import static org.testng.Assert.assertTrue;

/**
 * ──────────────────────────────────────────────────────────────────────────────
 * TOPIC: Logging & Filters
 * Covers: request/response logging, selective logging, log-on-failure,
 *         custom filters with captured output
 * ──────────────────────────────────────────────────────────────────────────────
 */
public class LoggingAndFilterTests extends BaseTest {

    /**
     * CONCEPT: Log full request details
     * log().all() prints: HTTP method, URI, headers, query params, body.
     * Invaluable for debugging what Rest Assured actually sends.
     */
    @Test
    public void testLogFullRequest() {
        given()
            .spec(requestSpec)
            .log().all()                   // log EVERYTHING in the request
        .when()
            .get("/posts/1")
        .then()
            .statusCode(200);
    }

    /**
     * CONCEPT: Log full response details
     * log().all() in the then() block prints: status line, headers, body.
     */
    @Test
    public void testLogFullResponse() {
        given()
            .spec(requestSpec)
        .when()
            .get("/posts/1")
        .then()
            .log().all()                   // log EVERYTHING in the response
            .statusCode(200);
    }

    /**
     * CONCEPT: Log only on validation failure
     * Keeps CI output clean; logs appear only when a test fails.
     * The global version (RestAssured.enableLoggingOfRequestAndResponseIfValidationFails())
     * is set in BaseTest — here we apply it at the test level too.
     */
    @Test
    public void testLogOnlyOnFailure() {
        given()
            .spec(requestSpec)
            .log().ifValidationFails()     // request logged only if then() assertion fails
        .when()
            .get("/posts/1")
        .then()
            .log().ifValidationFails()     // response logged only if assertion fails
            .statusCode(200);
    }

    /**
     * CONCEPT: Selective logging — log only specific parts
     * headers() / body() / params() / status() let you limit noise.
     */
    @Test
    public void testSelectiveLogging() {
        given()
            .spec(requestSpec)
            .log().headers()               // only request headers
            .log().body()                  // only request body
        .when()
            .get("/posts/1")
        .then()
            .log().status()               // only response status line
            .log().headers()              // only response headers
            .statusCode(200);
    }

    /**
     * CONCEPT: Custom filter — capture log output into a stream
     * RequestLoggingFilter / ResponseLoggingFilter accept a PrintStream,
     * allowing you to redirect logs to a file, a reporting tool, or an assertion.
     */
    @Test
    public void testCaptureLogWithCustomFilter() {
        ByteArrayOutputStream requestLog  = new ByteArrayOutputStream();
        ByteArrayOutputStream responseLog = new ByteArrayOutputStream();

        given()
            .spec(requestSpec)
            .filter(new RequestLoggingFilter(LogDetail.ALL,  new PrintStream(requestLog)))
            .filter(new ResponseLoggingFilter(LogDetail.ALL, new PrintStream(responseLog)))
        .when()
            .get("/posts/1")
        .then()
            .statusCode(200);

        // Assert the captured log content
        assertTrue(requestLog.toString().contains("GET"),
                "Request log must contain the HTTP method");
        assertTrue(responseLog.toString().contains("200"),
                "Response log must contain the status code");

        System.out.println("Captured request log length:  " + requestLog.size()  + " bytes");
        System.out.println("Captured response log length: " + responseLog.size() + " bytes");
    }
}
