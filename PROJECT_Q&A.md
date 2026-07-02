# Rest Assured Practice Framework — Complete Q&A Guide

---

## TEST COVERAGE & RESULTS

### How many tests exist in total?
**59 tests** across 13 test classes, all passing with 0 failures and 0 errors.

### Which test classes cover which concepts?
| # | Test Class | # Tests | Key Concepts |
|---|---|---|---|
| 01 | `GetRequestTests` | 5 | BDD style, path params, query params, response extraction |
| 02 | `PostPutPatchDeleteTests` | 6 | POST (Map + POJO), PUT, PATCH, DELETE operations |
| 03 | `RequestSpecificationTests` | 4 | Reusable RequestSpec/ResponseSpec, spec merging |
| 04 | `HeadersAndCookiesTests` | 5 | Request/response headers, cookie API, header validation |
| 05 | `AuthenticationTests` | 5 | Basic, Preemptive Basic, Bearer/OAuth2, API Key auth |
| 06 | `ResponseValidationTests` | 5 | Status codes, response time, Hamcrest matchers, arrays |
| 07 | `JsonPathTests` | 6 | Dot notation, list extraction, Groovy `findAll`, standalone JsonPath |
| 08 | `PojoSerializationTests` | 5 | POJO → JSON, JSON → POJO via `as()`, manual ObjectMapper |
| 09 | `JsonSchemaValidationTests` | 3 | Contract validation from classpath JSON schema files |
| 10 | `LoggingAndFilterTests` | 5 | `log().all()`, `ifValidationFails()`, captured filter output |
| 11 | `QueryAndFormParamTests` | 4 | Single/multiple params, form data, multi-value params |
| 12 | `ChainedRequestsTests` | 4 | 2-hop & 3-hop chains, token extraction-and-reuse pattern |
| 13 | `RelaxedHttpsTests` | 2 | `relaxedHTTPSValidation()`, SSL certificate trust |

### What's the current test pass/fail rate?
**100% pass rate** — all 59 tests pass with zero failures or errors.

### Test Results
```
Tests run: 59
Failures: 0
Errors: 0
Skipped: 0
BUILD SUCCESS
```

### Which tests are skipped?
**None** — all tests execute in sequence.

### How long do the tests take to run?
Typically **5-15 seconds** total. Individual tests run in milliseconds; the framework enforces a **5-second response time limit** per request via `ResponseSpec`.

---

## CODE STRUCTURE & ORGANIZATION

### What are the POJOs and their fields?

**Post.java**
```java
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class Post {
    int id;          // Post ID
    int userId;      // Author ID
    String title;    // Post title
    String body;     // Post content
}
```

**User.java**
```java
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class User {
    int id;                    // User ID
    String name;              // Full name
    String username;          // Username
    String email;             // Email address
    String phone;             // Phone number
    String website;           // Website URL
    Address address;          // Nested Address object
    Company company;          // Nested Company object
}
```

**Address.java** (nested in User)
```java
int id, streetAddress, suite, city, zipcode;
Geo geo;  // nested latitude/longitude
```

**Company.java** (nested in User)
```java
String name, catchPhrase, bs;
```

**Geo.java** (nested in Address)
```java
String lat, lng;
```

### How is base configuration shared?

Via **BaseTest.java**, which all test classes extend:
- Initializes `requestSpec` (base URI, Content-Type, logging) in `@BeforeClass` annotated `setUp()`
- Initializes `responseSpec` (expects 200 status, ≤5s response time) in the same method
- Both are protected static fields, available to all subclasses
- Enables global logging fallback: `RestAssured.enableLoggingOfRequestAndResponseIfValidationFails()`

### What's in RequestSpec and ResponseSpec?

**RequestSpec** (reusable config for all requests):
- **Base URI**: Read from `config.properties` via `ConfigManager.getBaseUri()`
- **Content-Type**: JSON
- **Logging**: All request details logged by default

**ResponseSpec** (reusable assertions for all responses):
- **Status Code**: Expects 200 OK
- **Response Time**: Must complete in < 5000 milliseconds
- **Logging**: All response details logged by default

Both defined in `BaseTest.setUp()` using `RequestSpecBuilder` and `ResponseSpecBuilder`.

### How are test classes organized?

```
src/test/java/
├── base/
│   └── BaseTest.java             # Shared RequestSpec + ResponseSpec
├── config/
│   └── ConfigManager.java        # Reads config.properties
├── models/
│   ├── Post.java
│   ├── User.java
│   ├── Address.java
│   ├── Company.java
│   └── Geo.java
└── tests/
    ├── GetRequestTests.java
    ├── PostPutPatchDeleteTests.java
    ├── RequestSpecificationTests.java
    ├── HeadersAndCookiesTests.java
    ├── AuthenticationTests.java
    ├── ResponseValidationTests.java
    ├── JsonPathTests.java
    ├── PojoSerializationTests.java
    ├── JsonSchemaValidationTests.java
    ├── LoggingAndFilterTests.java
    ├── QueryAndFormParamTests.java
    ├── ChainedRequestsTests.java
    └── RelaxedHttpsTests.java
```

### What design patterns are used?

1. **Builder Pattern** — All POJOs use `@Builder` for fluent object construction
2. **Spec Pattern** — RequestSpec/ResponseSpec for reusable configurations
3. **BDD Pattern** — `given() / when() / then()` structure mirrors Gherkin syntax
4. **Base Class Pattern** — `BaseTest` centralizes shared setup
5. **Extraction Pattern** — Extract values from one response, reuse in next request (for chained tests)
6. **Configuration Management** — `ConfigManager` externalizes runtime config
7. **POJO Serialization** — Jackson handles JSON ↔ Java object conversion

---

## SPECIFIC TEST DETAILS

### GetRequestTests (5 tests) — What do they cover?

1. **testGetAllPosts()** — Simple GET with BDD style; verifies 100 posts returned
2. **testGetPostByPathParam()** — Uses `pathParam("id", 1)` to fetch `/posts/{id}`
3. **testGetCommentsByQueryParam()** — Uses `queryParam("postId", 1)` to append `?postId=1`
4. **testExtractResponseAndAssert()** — Captures full Response, uses TestNG assertions
5. **testExtractSingleFieldFromChain()** — Extracts single field (email) directly from chain

### PostPutPatchDeleteTests (6 tests) — What HTTP methods are tested?

1. **POST with Map** — Creates payload as `HashMap<String, Object>`, sends as JSON body
2. **POST with POJO** — Serializes `Post` object to JSON via Jackson
3. **PUT** — Full resource update (replaces entire object)
4. **PATCH** — Partial update (only specified fields)
5. **DELETE** — Removes a resource (JSONPlaceholder returns 200)
6. **Response codes** — Validates 201 (Created), 200 (OK), 204 (No Content)

### AuthenticationTests (5 tests) — How are auth methods tested?

1. **testBasicAuth()** — Uses `auth().basic("user", "pass")` → `Authorization: Basic <base64>` header
   - RFC-compliant: waits for 401 challenge before sending credentials
2. **testPreemptiveBasicAuth()** — Uses `auth().preemptive().basic()` → sends creds immediately
3. **testBearerTokenAuth()** — Uses `auth().oauth2(token)` → `Authorization: Bearer <token>` header
4. **testApiKeyAsHeader()** — Uses `.header("X-API-Key", "key-value")` for static API keys
5. **testApiKeyAsQueryParam()** — Uses `.queryParam("api_key", "key-value")` to pass key in URL

**Note**: JSONPlaceholder ignores authentication; tests verify request formation only.

### ResponseValidationTests (5 tests) — How is validation done?

- **Status codes** — `statusCode(200)`, `statusCode(201)`
- **Response time** — `time(lessThan(5000L))` — expects milliseconds
- **Content type** — `contentType("application/json")`
- **Hamcrest matchers** — `equalTo()`, `containsString()`, `greaterThan()`, `hasSize()`, `everyItem()`
- **Array assertions** — `body("array", hasSize(n))` — verify list length
- **Field matching** — `body("field", equalTo(expectedValue))` — single field validation

### JsonPathTests (6 tests) — How is JSON extraction done?

1. **Dot notation** — `body("user.address.city", equalTo("Dublin"))`
2. **Array indexing** — `body("posts[0].id", equalTo(1))`
3. **List extraction** — `.extract().path("posts")` returns List of objects
4. **Groovy findAll** — `body("posts.findAll{it.userId==1}.size()", greaterThan(0))`
5. **Standalone JsonPath** — `new JsonPath(responseString).getString("field")`
6. **Type casting** — `.extract().<Integer>path("id")`

### PojoSerializationTests (5 tests) — How are POJOs handled?

1. **Request serialization** — Pass POJO as body: `.body(postObject)` → Jackson serializes to JSON
2. **Response deserialization** — `.extract().as(Post.class)` → Jackson deserializes JSON to POJO
3. **Nested POJO validation** — `user.address.city` automatically deserialized via nested objects
4. **Manual ObjectMapper** — Create `new ObjectMapper().readValue(json, Post.class)` if needed
5. **@JsonIgnoreProperties** — All POJOs use this to ignore unknown API fields (future-proof)

### JsonSchemaValidationTests (3 tests) — How is schema validation done?

Tests validate responses against JSON Schema files stored in `src/test/resources/schemas/`:

1. **post-schema.json** — Validates POST response structure:
   ```json
   {
     "type": "object",
     "properties": {
       "id": {"type": "integer"},
       "userId": {"type": "integer"},
       "title": {"type": "string"},
       "body": {"type": "string"}
     }
   }
   ```

2. **user-schema.json** — Validates USER response with nested address/company

3. **Validation syntax**: `.body(matchesJsonSchemaInClasspath("schemas/post-schema.json"))`

### ChainedRequestsTests (4 tests) — How are dependent requests handled?

1. **testFetchPostThenFetchItsAuthor()** — 2-hop chain:
   - Step 1: GET `/posts/1` → extract `userId`
   - Step 2: GET `/users/{userId}` → validate author details

2. **testCreateThenVerifyPost()** — Create-then-read pattern:
   - Step 1: POST `/posts` with POJO → extract returned `id`
   - Step 2: GET `/posts/{id}` → verify creation

3. **testExtractAndReuseTokenPattern()** — Token extraction-and-reuse (mimics real auth flow):
   - Step 1: POST (simulates login) → extract token
   - Step 2: GET with `.header("Authorization", "Bearer " + token)`

4. **testThreeHopChain()** — Multi-step data flow (user → posts → comments):
   - Hop 1: GET `/users/3` → extract userId
   - Hop 2: GET `/posts?userId=X` → extract first postId
   - Hop 3: GET `/comments?postId=X` → validate comments

---

## DEPENDENCIES & CONFIGURATION

### Dependency Versions

| Dependency | Version | Purpose |
|---|---|---|
| **Java (OpenJDK)** | 11.0.27 | Language runtime |
| **Maven** | 3.9.x | Build & dependency management |
| **Rest Assured** | 5.3.2 | HTTP API testing DSL core |
| **Rest Assured JSON Schema Validator** | 5.3.2 | Contract validation support |
| **TestNG** | 7.8.0 | Test runner & suite management |
| **Jackson** | 2.15.3 | JSON serialization/deserialization |
| **Lombok** | 1.18.30 | POJO boilerplate reduction |
| **SLF4J Simple** | 1.7.36 | Logging backend (Simple logger) |

### Why each dependency?

- **Rest Assured** — DSL for HTTP testing; fluent API for `given().when().then()`
- **JSON Schema Validator** — Validates JSON responses against schema contracts
- **TestNG** — Test framework; supports `@BeforeClass`, `@Test`, `@DataProvider`
- **Jackson** — Converts POJO ↔ JSON automatically
- **Lombok** — Eliminates boilerplate getters, setters, constructors via annotations
- **SLF4J Simple** — Lightweight logging (no external dependencies like Logback)

### How is the API base URL configured?

Via **config.properties** (classpath):
```properties
base.uri=https://jsonplaceholder.typicode.com
```

Read by **ConfigManager.java**:
```java
public static String getBaseUri() {
    return get("base.uri");
}
```

Used in **BaseTest**:
```java
.setBaseUri(ConfigManager.getBaseUri())
```

To change API:
1. Edit `src/test/resources/config.properties`
2. Update `base.uri=<new-url>`
3. Re-run tests

### Where are JSON schemas stored?

`src/test/resources/schemas/`
- **post-schema.json** — Validates `/posts` response structure
- **user-schema.json** — Validates `/users` response structure

Both are loaded from classpath in tests using:
```java
.body(matchesJsonSchemaInClasspath("schemas/post-schema.json"))
```

---

## API UNDER TEST — JSONPLACEHOLDER

All 59 tests run against **[JSONPlaceholder](https://jsonplaceholder.typicode.com)** (free, public, no auth needed).

### Available Endpoints

| Endpoint | Method | Returns | Example |
|---|---|---|---|
| `/posts` | GET | 100 posts array | `[{id,userId,title,body}...]` |
| `/posts/{id}` | GET | Single post | `{id:1,userId:1,title:"...",body:"..."}` |
| `/posts` | POST | Echo + 201 | Echoes posted data, assigns id |
| `/posts/{id}` | PUT | Echo + 200 | Full replacement |
| `/posts/{id}` | PATCH | Echo + 200 | Partial update |
| `/posts/{id}` | DELETE | 200 | Soft delete (resource still exists) |
| `/users/{id}` | GET | User with nested objects | `{id,name,email,address:{...},company:{...}}` |
| `/comments?postId=X` | GET | Comments array | `[{id,postId,email,body}...]` |
| `/comments?id=X` | GET | Single comment | `{id,postId,name,email,body}` |

### Why JSONPlaceholder?

- **No setup** — No account, no API key, no server to run
- **Realistic** — Real endpoints, real JSON, real HTTP status codes
- **Persistent** — Data persists across requests (reads always work)
- **Non-persistent** — POSTs/PUTs/PATCHs don't actually persist (echoed back for demo)
- **Reliable** — Hosted on fast CDN, 99.9% uptime
- **Educational** — Perfect for learning REST API testing

---

## BUILD & EXECUTION

### How to run all tests?
```bash
mvn test
```
Runs all 59 tests across all 13 test classes in order (defined in `testng.xml`).

### How to run a single test class?
```bash
mvn test -Dtest=GetRequestTests
```
Runs only the 5 tests in `GetRequestTests.java`.

### How to run a single test method?
```bash
mvn test -Dtest=GetRequestTests#testGetAllPosts
```
Runs only `testGetAllPosts()` from `GetRequestTests`.

### How to force recompile?
```bash
mvn clean test
```
Deletes compiled classes, rebuilds, then runs tests.

### How is Maven configured?

**pom.xml** defines:
- **Java compiler** — Java 11 target with Lombok annotation processing
- **Surefire plugin** — Runs tests, reads from `testng.xml` (not JUnit)
- **Properties** — Versions centralized for easy updates

### How does TestNG organize tests?

**testng.xml** groups tests into 13 sequential `<test>` blocks:
```xml
<suite name="Rest Assured Practice Suite" verbose="1" parallel="none">
    <test name="01 - GET Requests">
        <classes><class name="tests.GetRequestTests"/></classes>
    </test>
    <test name="02 - POST PUT PATCH DELETE">
        <classes><class name="tests.PostPutPatchDeleteTests"/></classes>
    </test>
    ...
</suite>
```

- **verbose="1"** — Detailed test output
- **parallel="none"** — Tests run sequentially (not in parallel)
- Each `<test>` group runs in order

### What are the build commands?

| Command | Purpose |
|---|---|
| `mvn test` | Run full test suite |
| `mvn clean test` | Clean + rebuild + test |
| `mvn test -Dtest=ClassName` | Run single test class |
| `mvn test -Dtest=ClassName#methodName` | Run single test method |
| `mvn compile` | Compile only (no tests) |
| `mvn clean` | Delete `target/` directory |

---

## ARCHITECTURE & PATTERNS

### How does BaseTest reduce code duplication?

Every test extends `BaseTest`, which provides:
- **requestSpec** — Centralized RequestSpec with base URI, JSON content-type, logging
- **responseSpec** — Centralized ResponseSpec with 200 status, <5s timeout expectations
- **setUp()** — Initializes both specs once before each test class

Instead of repeating this in every test:
```java
// ❌ WITHOUT BaseTest (repetitive)
given()
    .baseUri("https://jsonplaceholder.typicode.com")
    .contentType("application/json")
    .log().all()
.when()
    .get("/posts")
.then()
    .statusCode(200)
    .time(lessThan(5000L))
    .log().all();

// ✅ WITH BaseTest (concise)
given()
    .spec(requestSpec)
.when()
    .get("/posts")
.then()
    .spec(responseSpec);
```

### How is ConfigManager used?

**ConfigManager** reads runtime configuration from classpath properties file:

```java
// Read base URI from config.properties
String baseUri = ConfigManager.getBaseUri();

// Used in BaseTest.setUp()
.setBaseUri(ConfigManager.getBaseUri())
```

Allows switching APIs without code changes:
1. Change `base.uri` in `config.properties`
2. Rebuild and re-run tests
3. All tests now point to the new API

### What Lombok annotations are applied and why?

All POJO models use:
```java
@Data                          // Generates getters, setters, toString, equals, hashCode
@Builder                       // Fluent builder pattern: Post.builder().id(1).title("...").build()
@NoArgsConstructor             // Default constructor Post() for deserialization
@AllArgsConstructor            // Constructor with all fields Post(id, userId, title, body)
@JsonIgnoreProperties(ignoreUnknown = true)  // Ignore unknown fields → future-proof
```

**Why each?**
- **@Data** — Eliminates 50+ lines of getter/setter boilerplate
- **@Builder** — Fluent syntax for test data creation
- **@NoArgsConstructor & @AllArgsConstructor** — Support both Jackson deserialization modes
- **@JsonIgnoreProperties** — Handles API schema changes gracefully

### How does spec merging work?

Specs can be combined:
```java
given()
    .spec(requestSpec)           // Inherits base URI, content-type, logging
    .spec(authSpec)              // Inherits auth header
    .pathParam("id", 1)
.when()
    .get("/posts/{id}")
.then()
    .spec(responseSpec);         // Expects 200, <5s
```

Multiple specs merge their configurations (no conflicts).

---

## LOGGING & DEBUGGING

### How is logging configured?

**By default**, all requests and responses are logged via:
```java
.log(LogDetail.ALL)  // in both RequestSpecBuilder and ResponseSpecBuilder
```

**Conditionally**, when validation fails:
```java
RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
```

Log detail levels:
- `LogDetail.ALL` — URL, headers, cookies, body
- `LogDetail.HEADERS` — Headers only
- `LogDetail.COOKIES` — Cookies only
- `LogDetail.BODY` — Body only
- `LogDetail.PATH` — URL path only

### How are logs captured?

Logs appear in console output during test runs:
```
Request method:	GET
Request URI:	https://jsonplaceholder.typicode.com/posts/1
Request params:	{}
Request headers:	Content-Type=application/json
...
Response status: 200
Response headers: Content-Type=application/json; charset=utf-8
Response body: {"userId":1,"id":1,"title":"...","body":"..."}
```

### How is the filter output captured?

Tests in `LoggingAndFilterTests.java` demonstrate:
```java
FilterableRequestSpecification req = (FilterableRequestSpecification) requestSpec;
List<String> logs = req.getDefinedFilters()
    .stream()
    .filter(f -> f instanceof RequestLoggingFilter)
    .collect(Collectors.toList());
```

---

## ADVANCED CONCEPTS

### How does response extraction work?

**Extract full Response:**
```java
Response response = given()
    .spec(requestSpec)
.when()
    .get("/users/1")
.then()
    .statusCode(200)
    .extract()
    .response();
```

**Extract single field:**
```java
String email = given()
    .spec(requestSpec)
.when()
    .get("/users/1")
.then()
    .statusCode(200)
    .extract()
    .path("email");  // Returns typed value directly
```

**Extract with type casting:**
```java
List<Integer> ids = given()
    .spec(requestSpec)
.when()
    .get("/posts")
.then()
    .extract()
    .<List<Integer>>path("id");  // Explicit type
```

### How are Hamcrest matchers used?

Matchers validate response fields inline:
```java
given().spec(requestSpec)
.when().get("/posts")
.then()
    .body("size()", equalTo(100))                    // Exact match
    .body("id", greaterThan(0))                      // Numeric comparison
    .body("title", containsString("hello"))          // Substring match
    .body("email", matchesPattern(".*@.*\\..*"))     // Regex match
    .body("list", hasSize(5))                        // Array length
    .body("array", everyItem(notNullValue()))        // All items match
    .body("status", anyOf(equalTo(200), equalTo(201)))  // Either/or
```

### How does form data vs. JSON body handling differ?

**JSON body:**
```java
.header("Content-Type", "application/json")
.body(pojo)  // Jackson serializes to JSON
```

**Form data:**
```java
.header("Content-Type", "application/x-www-form-urlencoded")
.formParam("key", "value")  // Appends key=value&...
```

**Multipart form:**
```java
.header("Content-Type", "multipart/form-data")
.multiPart("file", new File("path/to/file"))
.formParam("field", "value")
```

---

## RUNNING TESTS IN INTELLIJ IDEA

### Setup Steps

1. **Open Project**: `File > Open` → select `rest-assured-practice/` folder
2. **Load Maven**: Click **Load Maven Project** when prompted
3. **Install Lombok Plugin**: `Settings > Plugins > Marketplace > Lombok`
4. **Enable Annotation Processing**: `Settings > Build > Compiler > Annotation Processors > ✓ Enable annotation processing`
5. **Set JDK**: `File > Project Structure > SDK` → `/opt/homebrew/opt/openjdk@11`

### Run Tests in IntelliJ

- **Run suite** — Right-click `testng.xml` → **Run**
- **Run class** — Right-click test class → **Run**
- **Run method** — Click ▶ icon next to `@Test` method

---

## PERFORMANCE CHARACTERISTICS

### Response Time Expectations
- Individual requests: **10-500ms** (typically <100ms)
- Full suite (59 tests): **5-15 seconds**
- Framework enforces: **<5000ms per request** (via ResponseSpec)

### Why 5-second timeout?
Catches slow APIs early; JSONPlaceholder responds in <100ms, so margin is generous.

### Bottlenecks (if any)
- Network latency to JSONPlaceholder
- JVM startup time (larger for first-time runs)
- No persistent test data setup needed (JSONPlaceholder is always ready)

---

## EXTENSION & CUSTOMIZATION

### How to add a new test?

1. Create method in existing test class or new class:
```java
@Test
public void testNewFeature() {
    given()
        .spec(requestSpec)
        .pathParam("id", 1)
    .when()
        .get("/posts/{id}")
    .then()
        .spec(responseSpec)
        .body("title", containsString("required text"));
}
```

2. (If new class) Add to `testng.xml`:
```xml
<test name="14 - Your Feature">
    <classes><class name="tests.YourNewTests"/></classes>
</test>
```

3. Run: `mvn test`

### How to add a new POJO model?

1. Create new class in `src/test/java/models/`:
```java
@Data @Builder @NoArgsConstructor @AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Comment {
    private int id;
    private int postId;
    private String name;
    private String email;
    private String body;
}
```

2. Use in tests:
```java
Comment comment = given()
    .spec(requestSpec)
.when()
    .get("/comments/1")
.then()
    .extract()
    .as(Comment.class);
```

### How to add a new schema?

1. Create JSON Schema in `src/test/resources/schemas/new-schema.json`
2. Use in tests:
```java
.body(matchesJsonSchemaInClasspath("schemas/new-schema.json"))
```

### How to change the API endpoint?

Edit `src/test/resources/config.properties`:
```properties
base.uri=https://your-api.com
```

All tests automatically use the new endpoint (no code changes).

---

## TROUBLESHOOTING

### Tests fail with "Lombok annotations not recognized"
→ Enable annotation processing in IDE settings

### Tests fail with "config.properties not found"
→ Ensure `src/test/resources/config.properties` exists and is on classpath

### Response validation fails unexpectedly
→ Check logs via `.log().ifValidationFails()` to see actual response

### "Connection refused" error
→ Verify JSONPlaceholder is reachable: `curl https://jsonplaceholder.typicode.com/posts/1`

---

## SUMMARY TABLE

| Aspect | Details |
|---|---|
| **Total Tests** | 59 across 13 classes |
| **Test Framework** | TestNG 7.8.0 |
| **HTTP Client** | Rest Assured 5.3.2 |
| **Language** | Java 11 |
| **POJOs** | 5 (Post, User, Address, Company, Geo) |
| **API Under Test** | JSONPlaceholder (free, public) |
| **Pass Rate** | 100% (all 59 pass) |
| **Typical Runtime** | 5-15 seconds |
| **Response Time Limit** | 5 seconds per request |
| **Request/Response Logging** | Enabled by default |
| **Schema Validation** | 2 JSON schemas (Post, User) |
| **Auth Methods Tested** | 5 (Basic, Preemptive Basic, Bearer, API Key header, API Key query param) |
| **Chained Requests** | 4 (2-hop, create-verify, token reuse, 3-hop) |
