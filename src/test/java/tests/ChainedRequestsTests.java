package tests;

import base.BaseTest;
import models.Post;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.testng.Assert.*;

/**
 * ──────────────────────────────────────────────────────────────────────────────
 * TOPIC: Chained / Dependent Requests
 * Covers: extract-and-reuse pattern, E2E flow simulation, token extraction
 *
 * Real-world use: login → extract token → call authenticated endpoint
 *                 create resource → extract id → verify or delete it
 * ──────────────────────────────────────────────────────────────────────────────
 */
public class ChainedRequestsTests extends BaseTest {

    /**
     * CONCEPT: Extract a field from response 1 and use it in request 2
     * Step 1: GET post #1, extract its userId
     * Step 2: Use that userId to GET the author and validate
     */
    @Test
    public void testFetchPostThenFetchItsAuthor() {
        // ── Step 1: get post, extract userId ──────────────────────────────────
        int userId = given()
            .spec(requestSpec)
        .when()
            .get("/posts/1")
        .then()
            .statusCode(200)
            .extract().path("userId");

        System.out.println("Extracted userId from post: " + userId);
        assertTrue(userId > 0, "userId must be positive");

        // ── Step 2: use extracted userId to fetch the author ──────────────────
        given()
            .spec(requestSpec)
            .pathParam("id", userId)
        .when()
            .get("/users/{id}")
        .then()
            .statusCode(200)
            .body("id",    equalTo(userId))
            .body("email", containsString("@"));
    }

    /**
     * CONCEPT: Create a resource, verify the returned id, then use it
     * Step 1: POST → receive id
     * Step 2: GET with that id (JSONPlaceholder fakes persistence, shows the pattern)
     */
    @Test
    public void testCreateThenVerifyPost() {
        Post newPost = Post.builder()
                .userId(1)
                .title("Chained Test Post")
                .body("Created in step 1; id reused in step 2")
                .build();

        // ── Step 1: create ────────────────────────────────────────────────────
        int createdId = given()
            .spec(requestSpec)
            .body(newPost)
        .when()
            .post("/posts")
        .then()
            .statusCode(201)
            .extract().path("id");

        assertTrue(createdId > 0, "Returned id should be positive");
        System.out.println("Resource created with id: " + createdId);

        // ── Step 2: verify (real API would return the persisted record) ────────
        // JSONPlaceholder doesn't persist, so we GET an existing post to show the pattern
        given()
            .spec(requestSpec)
            .pathParam("id", 1)          // in a real system use createdId here
        .when()
            .get("/posts/{id}")
        .then()
            .statusCode(200)
            .body("id", equalTo(1));
    }

    /**
     * CONCEPT: Extract a "token" from one call and pass it as a header to the next
     * Mirrors the real pattern:
     *   POST /auth/login  → { "token": "eyJ..." }
     *   GET  /me          → Authorization: Bearer eyJ...
     */
    @Test
    public void testExtractAndReuseTokenPattern() {
        // ── Step 1: "login" — using POST /posts as a stand-in for /auth/login ─
        String fakeToken = given()
            .spec(requestSpec)
            .body("{\"username\":\"admin\",\"password\":\"secret\"}")
        .when()
            .post("/posts")
        .then()
            .statusCode(201)
            .extract().path("id").toString();   // pretend id is our "token"

        assertNotNull(fakeToken, "Token must not be null");
        System.out.println("Extracted token: " + fakeToken);

        // ── Step 2: use "token" in the next request ───────────────────────────
        given()
            .spec(requestSpec)
            .header("Authorization", "Bearer " + fakeToken)
        .when()
            .get("/posts/1")
        .then()
            .statusCode(200)
            .body("id", equalTo(1));
    }

    /**
     * CONCEPT: Multi-step data flow — user → their posts → first comment
     * Demonstrates a 3-hop chain that mirrors real E2E scenarios.
     */
    @Test
    public void testThreeHopChain() {
        // ── Hop 1: pick a user ────────────────────────────────────────────────
        int userId = given()
            .spec(requestSpec)
        .when()
            .get("/users/3")
        .then()
            .statusCode(200)
            .extract().path("id");

        // ── Hop 2: get first post by that user ────────────────────────────────
        int postId = given()
            .spec(requestSpec)
            .queryParam("userId", userId)
        .when()
            .get("/posts")
        .then()
            .statusCode(200)
            .body("size()", greaterThan(0))
            .extract().<Integer>path("[0].id");

        System.out.println("First post id for user " + userId + ": " + postId);

        // ── Hop 3: get comments on that post ──────────────────────────────────
        given()
            .spec(requestSpec)
            .queryParam("postId", postId)
        .when()
            .get("/comments")
        .then()
            .statusCode(200)
            .body("size()",  greaterThan(0))
            .body("postId",  everyItem(equalTo(postId)));
    }
}
