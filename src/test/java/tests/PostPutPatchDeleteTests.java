package tests;

import base.BaseTest;
import models.Post;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * ──────────────────────────────────────────────────────────────────────────────
 * TOPIC: Write Operations — POST, PUT, PATCH, DELETE
 * Covers: Map body, POJO body, full update, partial update, delete
 * ──────────────────────────────────────────────────────────────────────────────
 */
public class PostPutPatchDeleteTests extends BaseTest {

    /**
     * CONCEPT: POST with a Map body
     * Rest Assured serializes the Map to JSON automatically when ContentType is JSON.
     * JSONPlaceholder echoes back the body and assigns a fake id — returns 201.
     */
    @Test
    public void testCreatePostWithMap() {
        Map<String, Object> body = new HashMap<>();
        body.put("title",  "Practice Post");
        body.put("body",   "This is a test body");
        body.put("userId", 1);

        given()
            .spec(requestSpec)
            .body(body)
        .when()
            .post("/posts")
        .then()
            .statusCode(201)
            .body("title", equalTo("Practice Post"))
            .body("id",    notNullValue());
    }

    /**
     * CONCEPT: POST with a POJO body
     * Jackson converts the Post object → JSON.
     * This is the preferred approach: type-safe, no typo-prone string keys.
     */
    @Test
    public void testCreatePostWithPojo() {
        Post newPost = Post.builder()
                .userId(1)
                .title("POJO Post Title")
                .body("Content created via POJO serialization")
                .build();

        given()
            .spec(requestSpec)
            .body(newPost)
        .when()
            .post("/posts")
        .then()
            .statusCode(201)
            .body("title",  equalTo("POJO Post Title"))
            .body("userId", equalTo(1));
    }

    /**
     * CONCEPT: PUT — full resource update
     * PUT replaces the entire resource. All fields must be supplied.
     * Returns the updated representation with status 200.
     */
    @Test
    public void testUpdatePostWithPut() {
        Post updated = Post.builder()
                .id(1)
                .userId(1)
                .title("Fully Updated Title")
                .body("Fully updated body content")
                .build();

        given()
            .spec(requestSpec)
            .pathParam("id", 1)
            .body(updated)
        .when()
            .put("/posts/{id}")
        .then()
            .statusCode(200)
            .body("title", equalTo("Fully Updated Title"))
            .body("id",    equalTo(1));
    }

    /**
     * CONCEPT: PATCH — partial resource update
     * PATCH sends only the fields that changed; other fields are untouched.
     * Compare with PUT which requires the full payload.
     */
    @Test
    public void testPartialUpdateWithPatch() {
        Map<String, String> patch = new HashMap<>();
        patch.put("title", "Patched Title Only");   // only changing the title

        given()
            .spec(requestSpec)
            .pathParam("id", 1)
            .body(patch)
        .when()
            .patch("/posts/{id}")
        .then()
            .statusCode(200)
            .body("title", equalTo("Patched Title Only"));
    }

    /**
     * CONCEPT: DELETE request
     * DELETE removes the resource. JSONPlaceholder returns 200 with an empty body
     * (production APIs typically return 204 No Content).
     */
    @Test
    public void testDeletePost() {
        given()
            .spec(requestSpec)
            .pathParam("id", 1)
        .when()
            .delete("/posts/{id}")
        .then()
            .statusCode(200);
    }
}
