# Rest Assured Practice Framework

A lightweight, self-contained API test automation framework built in Java for hands-on practice of every major **Rest Assured** concept. All 59 tests run against the free public [JSONPlaceholder](https://jsonplaceholder.typicode.com) API — no setup, no auth, no mocking required.

---

## Tech Stack

| Tool | Version | Purpose |
|---|---|---|
| Java (OpenJDK) | 11.0.27 | Language |
| Maven | 3.9.x | Build & dependency management |
| Rest Assured | 5.3.2 | HTTP API testing DSL |
| TestNG | 7.8.0 | Test runner & suite management |
| Jackson | 2.15.3 | JSON serialization / deserialization |
| Lombok | 1.18.30 | POJO boilerplate generation |
| JSON Schema Validator | 5.3.2 | Contract / schema validation |
| SLF4J Simple | 1.7.36 | Logging backend |

---

## Project Structure

```
rest-assured-practice/
├── pom.xml                              # Maven build + all dependencies
├── testng.xml                           # Suite: 13 ordered test groups
└── src/test/
    ├── java/
    │   ├── base/
    │   │   └── BaseTest.java            # Shared RequestSpec + ResponseSpec (@BeforeClass)
    │   ├── config/
    │   │   └── ConfigManager.java       # Reads config.properties from classpath
    │   ├── models/
    │   │   ├── Post.java
    │   │   ├── User.java
    │   │   ├── Address.java
    │   │   ├── Company.java
    │   │   └── Geo.java
    │   └── tests/
    │       ├── GetRequestTests.java
    │       ├── PostPutPatchDeleteTests.java
    │       ├── RequestSpecificationTests.java
    │       ├── HeadersAndCookiesTests.java
    │       ├── AuthenticationTests.java
    │       ├── ResponseValidationTests.java
    │       ├── JsonPathTests.java
    │       ├── PojoSerializationTests.java
    │       ├── JsonSchemaValidationTests.java
    │       ├── LoggingAndFilterTests.java
    │       ├── QueryAndFormParamTests.java
    │       ├── ChainedRequestsTests.java
    │       └── RelaxedHttpsTests.java
    └── resources/
        ├── config.properties            # base.uri=https://jsonplaceholder.typicode.com
        └── schemas/
            ├── post-schema.json         # JSON Schema for /posts response
            └── user-schema.json         # JSON Schema for /users response
```

---

## Prerequisites

- **Java 11** — OpenJDK 11 via Homebrew (`/opt/homebrew/opt/openjdk@11`)
- **Maven 3.9+** — installed via Homebrew
- `JAVA_HOME` set in `~/.zshrc`:
  ```bash
  export JAVA_HOME=/opt/homebrew/opt/openjdk@11
  ```

---

## How to Run

```bash
# Run the full suite (all 59 tests)
mvn test

# Run a single test class
mvn test -Dtest=GetRequestTests

# Force recompile then run
mvn clean test
```

### IntelliJ IDEA

1. `File > Open` → select the `rest-assured-practice/` folder
2. Click **Load Maven Project** when prompted
3. Install the **Lombok plugin**: `Settings > Plugins > Marketplace > Lombok`
4. Enable annotation processing: `Settings > Build > Compiler > Annotation Processors > ✓ Enable`
5. Set JDK: `File > Project Structure > SDK` → `/opt/homebrew/opt/openjdk@11`
6. Right-click `testng.xml` → **Run**, or click the ▶ icon next to any `@Test` method

---

## Test Results

```
Tests run: 59   Failures: 0   Errors: 0   Skipped: 0
BUILD SUCCESS
```

---

## The 13 Concept Areas

| # | Test Class | Concepts Covered |
|---|---|---|
| 01 | `GetRequestTests` | BDD style, path params, query params, response extraction |
| 02 | `PostPutPatchDeleteTests` | POST (Map + POJO), PUT, PATCH, DELETE |
| 03 | `RequestSpecificationTests` | Reusable `RequestSpec` / `ResponseSpec`, spec merging |
| 04 | `HeadersAndCookiesTests` | Request/response headers, cookie API |
| 05 | `AuthenticationTests` | Basic, Preemptive Basic, Bearer/OAuth2, API Key |
| 06 | `ResponseValidationTests` | Status codes, response time, Hamcrest matchers, arrays |
| 07 | `JsonPathTests` | Dot notation, list extraction, Groovy `findAll`, standalone `JsonPath` |
| 08 | `PojoSerializationTests` | POJO → JSON, JSON → POJO via `as()`, manual `ObjectMapper` |
| 09 | `JsonSchemaValidationTests` | Schema validation from classpath files |
| 10 | `LoggingAndFilterTests` | `log().all()`, `ifValidationFails()`, captured filter output |
| 11 | `QueryAndFormParamTests` | Single / multiple / map / multi-value params, form params |
| 12 | `ChainedRequestsTests` | 2-hop & 3-hop chains, token extraction-and-reuse pattern |
| 13 | `RelaxedHttpsTests` | `relaxedHTTPSValidation()`, TLS version pinning |

---

## Architecture

```
testng.xml
    └── 13 <test> groups (one per concept)
            └── Each test class extends BaseTest
                    ├── ConfigManager  →  reads config.properties (base URI)
                    ├── RequestSpec    →  base URI + Content-Type + logging
                    └── ResponseSpec   →  status 200 + ≤5 s response time
```

**Models** use Lombok (`@Data @Builder @NoArgsConstructor @AllArgsConstructor`) and `@JsonIgnoreProperties(ignoreUnknown = true)` so new API fields never break deserialization.

---

## Key Rest Assured API — Quick Reference

```java
given()
    .spec(requestSpec)            // inherit base config
    .pathParam("id", 1)           // resolves {id} in URL
    .queryParam("limit", 5)       // appends ?limit=5
    .header("X-Key", "value")     // custom request header
    .cookie("session", "abc")     // request cookie
    .auth().oauth2(token)         // Bearer token
    .auth().basic(user, pass)     // Basic auth
    .body(pojoOrMap)              // Jackson serializes to JSON
    .log().all()                  // log full request
    .relaxedHTTPSValidation()     // trust all SSL certs
.when()
    .get("/posts/{id}")           // execute HTTP GET
    .post("/posts")               // execute HTTP POST
.then()
    .statusCode(200)
    .contentType("application/json")
    .body("field", equalTo(1))
    .body("list", hasSize(10))
    .body("list", everyItem(notNullValue()))
    .time(lessThan(5000L))
    .log().ifValidationFails()
    .body(matchesJsonSchemaInClasspath("schemas/post-schema.json"))
    .extract().as(Post.class)     // deserialize to POJO
    .extract().path("userId")     // extract single field
    .extract().response();        // get full Response object
```

---

## Configuration

Edit `src/test/resources/config.properties` to point at a different API:

```properties
base.uri=https://jsonplaceholder.typicode.com
```

---

## API Under Test

All tests run against **[JSONPlaceholder](https://jsonplaceholder.typicode.com)** — a free, public fake REST API. No account or API key needed.

| Endpoint | Description |
|---|---|
| `GET /posts` | List of 100 posts |
| `GET /posts/{id}` | Single post |
| `POST /posts` | Create (echoes back, returns 201) |
| `PUT /posts/{id}` | Full update |
| `PATCH /posts/{id}` | Partial update |
| `DELETE /posts/{id}` | Delete |
| `GET /users/{id}` | User with nested address + company |
| `GET /comments?postId=1` | Comments filtered by post |
