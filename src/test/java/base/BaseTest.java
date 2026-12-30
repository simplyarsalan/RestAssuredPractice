package base;

import config.ConfigManager;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import org.testng.annotations.BeforeClass;

import static org.hamcrest.Matchers.lessThan;

/**
 * BaseTest — all test classes extend this.
 *
 * Responsibilities:
 *  - Build a reusable RequestSpecification (base URI, content type, logging)
 *  - Build a reusable ResponseSpecification (default 200, ≤5 s)
 *  - Enable global log-on-failure via RestAssured
 */
public class BaseTest {

    protected static RequestSpecification  requestSpec;
    protected static ResponseSpecification responseSpec;

    @BeforeClass
    public void setUp() {

        requestSpec = new RequestSpecBuilder()
                .setBaseUri(ConfigManager.getBaseUri())
                .setContentType(ContentType.JSON)
                .log(LogDetail.ALL)          // log every request by default
                .build();

        responseSpec = new ResponseSpecBuilder()
                .expectStatusCode(200 | 201 | 204) // accept 200, 201, or 204 as valid success codes
                .expectResponseTime(lessThan(5000L))
                .log(LogDetail.ALL)          // log every response by default
                .build();

        // Global safety net: log request + response only when a validation fails
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }
}
