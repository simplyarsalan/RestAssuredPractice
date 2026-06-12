package tests;

import base.BaseTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import models.Post;
import models.User;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.testng.Assert.*;

/**
 * ──────────────────────────────────────────────────────────────────────────────
 * TOPIC: POJO Serialization & Deserialization
 * Covers: POJO → JSON request body, JSON response → POJO via as(),
 *         nested POJO mapping, manual ObjectMapper deserialization
 * ──────────────────────────────────────────────────────────────────────────────
 */
public class PojoSerializationTests extends BaseTest {

    /**
     * CONCEPT: Serialize POJO → JSON request body
     * When ContentType is JSON (set in BaseTest), Jackson automatically converts
     * the POJO to a JSON string before sending the request.
     */
    @Test
    public void testSerializePojoToRequestBody() {
        Post post = Post.builder()
                .userId(1)
                .title("POJO Serialization Test")
                .body("Sent as a Java object, received as JSON")
                .build();

        given()
            .spec(requestSpec)
            .body(post)                         // Jackson: Post → { "userId":1, "title":"...", ... }
        .when()
            .post("/posts")
        .then()
            .statusCode(201)
            .body("userId", equalTo(1))
            .body("title",  equalTo("POJO Serialization Test"));
    }

    /**
     * CONCEPT: Deserialize JSON response → POJO using .as(Class)
     * extract().as(Post.class) feeds the response JSON through Jackson
     * and populates the POJO fields automatically.
     */
    @Test
    public void testDeserializeResponseIntoPojo() {
        Post post = given()
            .spec(requestSpec)
        .when()
            .get("/posts/1")
        .then()
            .statusCode(200)
            .extract().as(Post.class);          // Jackson: JSON → Post POJO

        assertNotNull(post,          "Deserialized post should not be null");
        assertEquals(post.getId(),   1);
        assertNotNull(post.getTitle());
        assertNotNull(post.getBody());
        System.out.println("Deserialized Post: " + post);
    }

    /**
     * CONCEPT: Deserialize a nested POJO
     * User contains Address (which contains Geo) and Company.
     * @JsonIgnoreProperties(ignoreUnknown = true) on the model prevents
     * failures if the API adds new fields.
     */
    @Test
    public void testDeserializeNestedPojo() {
        User user = given()
            .spec(requestSpec)
        .when()
            .get("/users/1")
        .then()
            .statusCode(200)
            .extract().as(User.class);

        assertNotNull(user,                      "User should not be null");
        assertEquals(user.getId(), 1);
        assertNotNull(user.getAddress(),          "Address should not be null");
        assertNotNull(user.getAddress().getCity());
        assertNotNull(user.getAddress().getGeo());
        assertNotNull(user.getCompany(),          "Company should not be null");

        System.out.println("User:    " + user.getName());
        System.out.println("City:    " + user.getAddress().getCity());
        System.out.println("Company: " + user.getCompany().getName());
    }

    /**
     * CONCEPT: Extract body as String, then deserialize manually with ObjectMapper
     * Useful when you need to inspect / transform the raw JSON before mapping,
     * or when you want to control ObjectMapper settings (e.g., date formats).
     */
    @Test
    public void testManualDeserializationWithObjectMapper() throws Exception {
        String rawJson = given()
            .spec(requestSpec)
        .when()
            .get("/posts/2")
        .then()
            .statusCode(200)
            .extract().body().asString();

        ObjectMapper mapper = new ObjectMapper();
        Post post = mapper.readValue(rawJson, Post.class);

        assertEquals(post.getId(), 2);
        assertNotNull(post.getTitle(), "Title should not be null");
        System.out.println("Manually deserialized post title: " + post.getTitle());
    }
}
