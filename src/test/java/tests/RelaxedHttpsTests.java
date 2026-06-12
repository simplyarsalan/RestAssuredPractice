package tests;

import base.BaseTest;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * ──────────────────────────────────────────────────────────────────────────────
 * TOPIC: Relaxed HTTPS / SSL Validation
 * Covers: bypassing certificate verification, pinning a TLS protocol version
 *
 * WHEN to use:
 *   • Self-signed certs in dev / staging environments
 *   • Internal test servers where cert management isn't set up
 *
 * WHEN NOT to use:
 *   • Against production systems — disabling cert checks opens MITM attacks
 * ──────────────────────────────────────────────────────────────────────────────
 */
public class RelaxedHttpsTests extends BaseTest {

    /**
     * CONCEPT: relaxedHTTPSValidation() — ignore all SSL certificate errors
     * Internally it trusts all certificates and host names.
     * Equivalent to curl's -k / --insecure flag.
     */
    @Test
    public void testRelaxedHttpsValidation() {
        given()
            .spec(requestSpec)
            .relaxedHTTPSValidation()          // trust all certs
        .when()
            .get("/posts/1")
        .then()
            .statusCode(200)
            .body("id", equalTo(1));
    }

    /**
     * CONCEPT: relaxedHTTPSValidation(protocol) — pin the TLS version
     * Trusts all certs AND forces a specific TLS version.
     * Useful when a server only supports a particular TLS version.
     */
    @Test
    public void testRelaxedHttpsWithTlsProtocol() {
        given()
            .spec(requestSpec)
            .relaxedHTTPSValidation("TLSv1.2") // trust all certs, force TLSv1.2
        .when()
            .get("/users/1")
        .then()
            .statusCode(200)
            .body("email", containsString("@"));
    }

    /**
     * CONCEPT: Configuring SSL globally via RestAssured.config
     * SSLConfig can be set once in BaseTest (not done here to keep BaseTest clean)
     * and then every request inherits relaxed SSL without repeating it.
     *
     * Example (put in BaseTest.setUp to apply globally):
     *   RestAssured.config = RestAssuredConfig.config()
     *       .sslConfig(SSLConfig.sslConfig().relaxedHTTPSValidation());
     *
     * Here we show the per-request approach for clarity.
     */
    @Test
    public void testRelaxedHttpsWithUserAgent() {
        given()
            .spec(requestSpec)
            .relaxedHTTPSValidation()
            .header("User-Agent", "RestAssured-Practice/1.0")
        .when()
            .get("/posts/2")
        .then()
            .statusCode(200)
            .body("id", equalTo(2));
    }
}
