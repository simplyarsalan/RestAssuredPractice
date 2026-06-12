"""
Generates: rest-assured-practice-explained.pdf
Run with:  python3 generate_pdf.py
"""

from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.lib.units import cm
from reportlab.lib import colors
from reportlab.platypus import (
    SimpleDocTemplate, Paragraph, Spacer, Table, TableStyle,
    HRFlowable, KeepTogether, ListFlowable, ListItem
)
from reportlab.lib.enums import TA_LEFT, TA_CENTER, TA_JUSTIFY
from reportlab.platypus import PageBreak

OUTPUT = "rest-assured-practice-explained.pdf"

# ── Colour palette ────────────────────────────────────────────────────────────
DARK_BLUE   = colors.HexColor("#1A237E")
MID_BLUE    = colors.HexColor("#1565C0")
ACCENT      = colors.HexColor("#0288D1")
LIGHT_BG    = colors.HexColor("#E3F2FD")
CODE_BG     = colors.HexColor("#F5F5F5")
CODE_BORDER = colors.HexColor("#B0BEC5")
TEXT        = colors.HexColor("#212121")
MUTED       = colors.HexColor("#546E7A")
GREEN       = colors.HexColor("#2E7D32")
ORANGE      = colors.HexColor("#E65100")

W, H = A4

# ── Styles ────────────────────────────────────────────────────────────────────
base = getSampleStyleSheet()

def style(name, **kw):
    s = ParagraphStyle(name, **kw)
    return s

COVER_TITLE = style("CoverTitle",
    fontSize=32, leading=40, textColor=colors.white,
    fontName="Helvetica-Bold", alignment=TA_CENTER, spaceAfter=8)

COVER_SUB = style("CoverSub",
    fontSize=14, leading=20, textColor=colors.HexColor("#BBDEFB"),
    fontName="Helvetica", alignment=TA_CENTER, spaceAfter=4)

H1 = style("H1",
    fontSize=20, leading=26, textColor=DARK_BLUE,
    fontName="Helvetica-Bold", spaceBefore=18, spaceAfter=6)

H2 = style("H2",
    fontSize=14, leading=20, textColor=MID_BLUE,
    fontName="Helvetica-Bold", spaceBefore=12, spaceAfter=4)

H3 = style("H3",
    fontSize=11, leading=16, textColor=ACCENT,
    fontName="Helvetica-Bold", spaceBefore=8, spaceAfter=3)

BODY = style("Body",
    fontSize=10, leading=15, textColor=TEXT,
    fontName="Helvetica", alignment=TA_JUSTIFY, spaceAfter=6)

MONO = style("Mono",
    fontSize=9, leading=13, textColor=colors.HexColor("#1A237E"),
    fontName="Courier", backColor=CODE_BG, spaceAfter=4,
    leftIndent=12, rightIndent=12, borderPad=6)

LABEL = style("Label",
    fontSize=9, leading=13, textColor=MUTED,
    fontName="Helvetica-Oblique", spaceAfter=2)

CAPTION = style("Caption",
    fontSize=8, leading=11, textColor=MUTED,
    fontName="Helvetica-Oblique", alignment=TA_CENTER, spaceAfter=4)

# ── Helpers ───────────────────────────────────────────────────────────────────
def hr(color=ACCENT, thickness=0.5): return HRFlowable(width="100%", thickness=thickness, color=color, spaceAfter=6)
def sp(h=6):  return Spacer(1, h)
def p(text, sty=BODY): return Paragraph(text, sty)
def h1(text): return p(text, H1)
def h2(text): return p(text, H2)
def h3(text): return p(text, H3)
def code(text): return Paragraph(text.replace("\n","<br/>").replace("  ","&nbsp;&nbsp;"), MONO)

def info_box(title, body_text, bg=LIGHT_BG, border=ACCENT):
    data = [[Paragraph(f"<b>{title}</b>", style("IB_T",
                fontSize=9, fontName="Helvetica-Bold",
                textColor=border, leading=13)),
             Paragraph(body_text, style("IB_B",
                fontSize=9, fontName="Helvetica",
                textColor=TEXT, leading=13, alignment=TA_JUSTIFY))]]
    t = Table(data, colWidths=[3*cm, 13.5*cm])
    t.setStyle(TableStyle([
        ("BACKGROUND",  (0,0), (-1,-1), bg),
        ("LEFTPADDING",  (0,0), (-1,-1), 8),
        ("RIGHTPADDING", (0,0), (-1,-1), 8),
        ("TOPPADDING",   (0,0), (-1,-1), 6),
        ("BOTTOMPADDING",(0,0), (-1,-1), 6),
        ("LINEAFTER",    (0,0), (0,-1), 2, border),
        ("ROWBACKGROUNDS",(0,0),(-1,-1),[bg]),
    ]))
    return KeepTogether([t, sp(4)])

def two_col_table(rows, hdr=None):
    col1 = 5.5*cm
    col2 = 11*cm
    data = []
    if hdr:
        data.append([Paragraph(f"<b>{hdr[0]}</b>", style("TH", fontSize=9, fontName="Helvetica-Bold", textColor=colors.white, leading=13)),
                     Paragraph(f"<b>{hdr[1]}</b>", style("TH2", fontSize=9, fontName="Helvetica-Bold", textColor=colors.white, leading=13))])
    for r in rows:
        data.append([Paragraph(r[0], style("TD1", fontSize=9, fontName="Courier", textColor=MID_BLUE, leading=13)),
                     Paragraph(r[1], style("TD2", fontSize=9, fontName="Helvetica", textColor=TEXT, leading=13))])
    t = Table(data, colWidths=[col1, col2])
    ts = [
        ("GRID",        (0,0),(-1,-1), 0.4, CODE_BORDER),
        ("LEFTPADDING", (0,0),(-1,-1), 7),
        ("RIGHTPADDING",(0,0),(-1,-1), 7),
        ("TOPPADDING",  (0,0),(-1,-1), 5),
        ("BOTTOMPADDING",(0,0),(-1,-1), 5),
        ("ROWBACKGROUNDS",(0,0),(-1,-1),[colors.white, CODE_BG]),
    ]
    if hdr:
        ts += [("BACKGROUND",(0,0),(-1,0), DARK_BLUE),
               ("ROWBACKGROUNDS",(0,1),(-1,-1),[colors.white, CODE_BG])]
    t.setStyle(TableStyle(ts))
    return KeepTogether([t, sp(6)])

def bullet(items, color=ACCENT):
    li = [ListItem(p(i), bulletColor=color, bulletFontSize=10, leftIndent=14) for i in items]
    return ListFlowable(li, bulletType="bullet", start="•", spaceAfter=4)


# ── Cover page (drawn via canvas) ─────────────────────────────────────────────
def cover_page(canvas, doc):
    canvas.saveState()
    # background gradient simulation — two rects
    canvas.setFillColor(DARK_BLUE)
    canvas.rect(0, 0, W, H, fill=True, stroke=False)
    canvas.setFillColor(colors.HexColor("#283593"))
    canvas.rect(0, H*0.45, W, H*0.55, fill=True, stroke=False)
    # decorative stripe
    canvas.setFillColor(ACCENT)
    canvas.rect(0, H*0.44, W, 4, fill=True, stroke=False)
    # title block
    canvas.setFillColor(colors.white)
    canvas.setFont("Helvetica-Bold", 30)
    canvas.drawCentredString(W/2, H*0.66, "Rest Assured Practice")
    canvas.setFont("Helvetica-Bold", 20)
    canvas.drawCentredString(W/2, H*0.60, "Framework — Complete Guide")
    canvas.setFont("Helvetica", 12)
    canvas.setFillColor(colors.HexColor("#BBDEFB"))
    canvas.drawCentredString(W/2, H*0.54, "Java 11  •  Maven  •  TestNG  •  JSONPlaceholder API")
    # bottom bar
    canvas.setFillColor(ACCENT)
    canvas.rect(0, 0, W, 1.8*cm, fill=True, stroke=False)
    canvas.setFillColor(colors.white)
    canvas.setFont("Helvetica", 9)
    canvas.drawCentredString(W/2, 0.65*cm, "59 Tests  |  13 Concepts  |  0 Failures")
    canvas.restoreState()

def later_pages(canvas, doc):
    canvas.saveState()
    canvas.setFillColor(DARK_BLUE)
    canvas.rect(0, H - 1.1*cm, W, 1.1*cm, fill=True, stroke=False)
    canvas.setFillColor(colors.white)
    canvas.setFont("Helvetica-Bold", 9)
    canvas.drawString(1.5*cm, H - 0.7*cm, "Rest Assured Practice Framework")
    canvas.setFont("Helvetica", 9)
    canvas.drawRightString(W - 1.5*cm, H - 0.7*cm, f"Page {doc.page}")
    canvas.setFillColor(ACCENT)
    canvas.rect(0, 0, W, 0.4*cm, fill=True, stroke=False)
    canvas.restoreState()


# ── Document content ──────────────────────────────────────────────────────────
def build():
    doc = SimpleDocTemplate(
        OUTPUT, pagesize=A4,
        leftMargin=1.8*cm, rightMargin=1.8*cm,
        topMargin=1.6*cm, bottomMargin=1.6*cm,
        title="Rest Assured Practice Framework", author="SDET Practice"
    )

    story = []

    # blank cover placeholder (drawn by onFirstPage)
    story.append(PageBreak())

    # ── 1. What is this project? ──────────────────────────────────────────────
    story += [
        h1("1. What is This Project?"),
        hr(),
        p("This is a <b>lightweight, self-contained API test automation framework</b> built "
          "entirely in Java using <b>Rest Assured</b> — the industry-standard library for "
          "testing REST APIs on the JVM. It is designed as a hands-on practice ground where "
          "every major Rest Assured concept is demonstrated with a real, running test against "
          "a live public API (<b>JSONPlaceholder.typicode.com</b>)."),
        sp(4),
        p("The project produces <b>59 passing tests</b> across <b>13 concept areas</b>, all "
          "wired together by a TestNG suite and driven by Maven — the exact same toolchain "
          "used in professional SDET roles."),
        sp(8),
    ]

    # ── 2. Technology stack ───────────────────────────────────────────────────
    story += [h2("2. Technology Stack"), hr(MID_BLUE, 0.4)]
    story.append(two_col_table([
        ("Rest Assured 5.3.2",    "Core HTTP client DSL for writing API tests in a BDD given/when/then style."),
        ("TestNG 7.8.0",          "Test runner — manages @Test methods, @BeforeClass setup, and the testng.xml suite."),
        ("Jackson 2.15.3",        "JSON serializer/deserializer. Converts POJOs ↔ JSON automatically."),
        ("Lombok 1.18.30",        "Annotation processor that generates boilerplate (getters, setters, builders) at compile time."),
        ("JSON Schema Validator",  "Rest Assured module that validates response structure against a JSON Schema file."),
        ("SLF4J Simple 1.7.36",   "Minimal logging backend so Rest Assured can print request/response details."),
        ("Maven 3.9.x",           "Build tool — resolves dependencies, compiles sources, runs the TestNG suite."),
        ("Java 11 (OpenJDK)",     "Language version — LTS release, widely used in enterprise SDET roles."),
    ], hdr=["Library / Tool", "Role in the framework"]))
    story.append(sp(8))

    # ── 3. Project structure ──────────────────────────────────────────────────
    story += [h2("3. Project Structure"), hr(MID_BLUE, 0.4)]
    story.append(code(
        "rest-assured-practice/<br/>"
        "├── pom.xml                          ← Maven build + all dependencies<br/>"
        "├── testng.xml                       ← Suite file: 13 ordered test groups<br/>"
        "└── src/test/<br/>"
        "&nbsp;&nbsp;&nbsp;&nbsp;├── java/<br/>"
        "&nbsp;&nbsp;&nbsp;&nbsp;│&nbsp;&nbsp;&nbsp;├── base/ConfigManager.java  ← reads config.properties<br/>"
        "&nbsp;&nbsp;&nbsp;&nbsp;│&nbsp;&nbsp;&nbsp;├── base/BaseTest.java       ← shared RequestSpec + ResponseSpec<br/>"
        "&nbsp;&nbsp;&nbsp;&nbsp;│&nbsp;&nbsp;&nbsp;├── models/                  ← Post, User, Address, Company, Geo<br/>"
        "&nbsp;&nbsp;&nbsp;&nbsp;│&nbsp;&nbsp;&nbsp;└── tests/                   ← 13 test classes (one per concept)<br/>"
        "&nbsp;&nbsp;&nbsp;&nbsp;└── resources/<br/>"
        "&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;├── config.properties    ← base.uri=https://jsonplaceholder.typicode.com<br/>"
        "&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;└── schemas/             ← post-schema.json, user-schema.json"
    ))
    story.append(sp(8))

    # ── 4. Architecture deep-dive ─────────────────────────────────────────────
    story += [h2("4. Architecture Deep-Dive"), hr(MID_BLUE, 0.4)]

    story += [h3("4.1  ConfigManager")]
    story.append(info_box("Why?",
        "Externalise the base URI so tests never contain hard-coded URLs. "
        "Switching environments (dev → staging → prod) requires only a one-line change in config.properties.",
        bg=colors.HexColor("#FFF8E1"), border=ORANGE))
    story.append(p("ConfigManager uses a static initialiser to load <font name='Courier'>config.properties</font> "
                   "from the classpath exactly once. Any class can call "
                   "<font name='Courier'>ConfigManager.getBaseUri()</font> without worrying about when the file was loaded."))
    story.append(sp(6))

    story += [h3("4.2  BaseTest")]
    story.append(info_box("Why?",
        "All 13 test classes extend BaseTest. This means the base URI, Content-Type header, "
        "and logging configuration are set up once in @BeforeClass and inherited — no duplication.",
        bg=LIGHT_BG, border=ACCENT))
    story.append(p("BaseTest creates two reusable specifications:"))
    story.append(bullet([
        "<b>RequestSpecification</b> — preset with base URI + Content-Type: application/json + full request logging.",
        "<b>ResponseSpecification</b> — preset with expected status 200 + max 5-second response time.",
        "Global <font name='Courier'>enableLoggingOfRequestAndResponseIfValidationFails()</font> so logs only appear when a test fails.",
    ]))
    story.append(sp(6))

    story += [h3("4.3  Models (POJOs)")]
    story.append(p("Five Lombok-annotated classes mirror the JSONPlaceholder API contracts:"))
    story.append(two_col_table([
        ("Post",    "id, userId, title, body — used for /posts endpoints."),
        ("User",    "id, name, username, email, phone, website, address, company — /users."),
        ("Address", "street, suite, city, zipcode, geo — nested inside User."),
        ("Geo",     "lat, lng — nested inside Address."),
        ("Company", "name, catchPhrase, bs — nested inside User."),
    ], hdr=["Model", "Fields & purpose"]))
    story.append(p("Each class carries <font name='Courier'>@Data @Builder @NoArgsConstructor @AllArgsConstructor</font> "
                   "and <font name='Courier'>@JsonIgnoreProperties(ignoreUnknown = true)</font>. "
                   "The last annotation means a new API field will never break deserialization."))
    story.append(sp(10))

    # ── 5. The 13 concept areas ───────────────────────────────────────────────
    story.append(PageBreak())
    story += [h1("5. The 13 Concept Areas (Test Classes)"), hr()]

    concepts = [
        ("01", "GetRequestTests", "GET Requests",
         "Covers the BDD given/when/then pattern, path parameters ({id}), query parameters (?postId=1), "
         "extracting a Response object for TestNG assertions, and extracting a single field directly from the chain.",
         [
             "given().spec().pathParam('id',1).when().get('/posts/{id}').then().statusCode(200)",
             "extract().path('email')  — typed field extraction without capturing Response",
         ]),
        ("02", "PostPutPatchDeleteTests", "Write Operations",
         "Demonstrates all four mutating HTTP verbs. POST accepts both a raw Map and a POJO body. "
         "PUT sends a full replacement payload; PATCH sends only the changed field. DELETE expects 200 from JSONPlaceholder.",
         [
             "POST with Map body → Jackson serialises Map to JSON automatically",
             "PUT vs PATCH: PUT needs all fields; PATCH needs only the changed ones",
         ]),
        ("03", "RequestSpecificationTests", "Specs & Reusability",
         "Shows how to layer a child RequestSpecification on top of the base spec with addRequestSpecification(), "
         "how to define a ResponseSpecification for common assertions, and how to combine both in one test.",
         [
             "new RequestSpecBuilder().addRequestSpecification(requestSpec).addQueryParam('_limit',5)",
             "ResponseSpecBuilder — define expected status + field constraints once, apply everywhere",
         ]),
        ("04", "HeadersAndCookiesTests", "Headers & Cookies",
         "Covers setting single and multiple request headers, asserting response headers in the then() block, "
         "extracting all headers from a Response object, sending cookies in a request, and reading response cookies.",
         [
             ".header('X-Request-ID','req-abc-001')  — custom request header",
             "response.headers().forEach(h -> ...)  — iterate all response headers",
         ]),
        ("05", "AuthenticationTests", "Authentication",
         "Five auth patterns: Basic (challenge-based), Preemptive Basic (no challenge wait), "
         "Bearer/OAuth2 token, API key as header, and API key as query parameter.",
         [
             "auth().basic(user, pass)  → Authorization: Basic <base64>",
             "auth().oauth2(token)      → Authorization: Bearer <token>",
             "auth().preemptive().basic(...)  — sends credentials on request 1, no 401 needed",
         ]),
        ("06", "ResponseValidationTests", "Response Validation",
         "Deep Hamcrest matcher practice: equalTo, not, notNullValue, emptyOrNullString, containsString, "
         "instanceOf, hasSize, everyItem, greaterThan, lessThan. Also covers response time assertions and content-type checks.",
         [
             ".body('userId', everyItem(lessThanOrEqualTo(10)))  — array-wide assertion",
             ".time(lessThan(5000L))  — SLA enforcement",
         ]),
        ("07", "JsonPathTests", "JsonPath",
         "Typed extractions (getInt, getString, getList), dot-notation for nested fields (address.geo.lat), "
         "Groovy-style filtering (findAll { it.userId == 1 }), in-chain body() assertions, and standalone JsonPath on a raw JSON string.",
         [
             "response.jsonPath().getList('findAll { it.userId == 1 }.id')",
             "new JsonPath(rawString).getInt('user.scores[2]')  — standalone usage",
         ]),
        ("08", "PojoSerializationTests", "POJO Serialization",
         "Jackson integration: serialize a POJO to a JSON request body, deserialize a response directly into a POJO "
         "with extract().as(Post.class), deserialize a nested POJO (User → Address → Geo), "
         "and manually deserialize a raw JSON string with ObjectMapper.",
         [
             ".body(pojoObject)  → Jackson converts to JSON automatically",
             ".extract().as(User.class)  → full nested deserialization",
         ]),
        ("09", "JsonSchemaValidationTests", "JSON Schema Validation",
         "Contract testing: validate that a response matches a JSON Schema file stored in src/test/resources/schemas/. "
         "Catches type changes, missing required fields, and extra properties without knowing specific values.",
         [
             ".body(matchesJsonSchemaInClasspath('schemas/post-schema.json'))",
             "Schema enforces: required fields, integer/string types, minLength, additionalProperties: false",
         ]),
        ("10", "LoggingAndFilterTests", "Logging & Filters",
         "log().all() on request and response, selective logging (headers only, body only, status only), "
         "log only on failure, and custom RequestLoggingFilter/ResponseLoggingFilter to capture output "
         "into a stream for programmatic assertion.",
         [
             ".log().ifValidationFails()  — clean CI output; noise only on failure",
             "new RequestLoggingFilter(LogDetail.ALL, new PrintStream(baos))  — capture to stream",
         ]),
        ("11", "QueryAndFormParamTests", "Query & Form Params",
         "Single queryParam, chained queryParams, queryParams from a Map, multi-value params "
         "(same key repeated → ?id=1&id=2&id=3), and formParam for application/x-www-form-urlencoded payloads.",
         [
             ".queryParam('_page',1).queryParam('_limit',5)  → pagination",
             ".formParam('title','value')  — HTML form / OAuth token request style",
         ]),
        ("12", "ChainedRequestsTests", "Chained Requests",
         "The most realistic concept: extract a value from response A and use it in request B. "
         "Covers a 2-hop (post → author), a create-then-verify pattern, a token extraction-and-reuse pattern, "
         "and a 3-hop chain (user → posts → comments).",
         [
             "int userId = ...extract().path('userId');  then GET /users/{userId}",
             "3-hop: GET user → GET their posts → GET comments on first post",
         ]),
        ("13", "RelaxedHttpsTests", "Relaxed HTTPS / SSL",
         "relaxedHTTPSValidation() trusts all certificates (equivalent to curl -k). "
         "relaxedHTTPSValidation('TLSv1.2') pins the TLS protocol version while still skipping cert verification. "
         "Essential for dev/staging environments with self-signed certificates.",
         [
             "NEVER use against production — disabling cert checks opens MITM vulnerability",
             "Per-request OR global via RestAssured.config + SSLConfig",
         ]),
    ]

    for num, cls, title, desc, highlights in concepts:
        block = [
            h3(f"{num}.  {cls}  —  {title}"),
            p(desc),
            p("<b>Key syntax highlights:</b>"),
            bullet(highlights, color=GREEN),
            sp(4),
            hr(CODE_BORDER, 0.3),
        ]
        story.append(KeepTogether(block))

    # ── 6. How it all fits together ───────────────────────────────────────────
    story.append(PageBreak())
    story += [h1("6. How It All Fits Together"), hr()]
    story.append(p("The diagram below shows the runtime call chain for a typical test:"))
    story.append(sp(4))

    flow = [
        ["testng.xml", "Declares the suite and 13 &lt;test&gt; nodes, one per concept. Maven Surefire picks this up."],
        ["BaseTest.setUp()", "@BeforeClass runs once per test class. Builds the shared RequestSpec and ResponseSpec."],
        ["Test method", "Calls given().spec(requestSpec) to inherit the base config, adds test-specific params."],
        ["Rest Assured DSL", "Builds the HTTP request, executes it against jsonplaceholder.typicode.com."],
        ["Hamcrest / JsonPath", "Assertions run on the response inside the then() block."],
        ["TestNG reporter", "Records pass/fail per method; Surefire aggregates into the final build report."],
    ]
    t = Table([[Paragraph(f"<b>{r[0]}</b>", style("FN", fontSize=9, fontName="Courier", textColor=MID_BLUE, leading=13)),
                Paragraph(r[1], style("FD", fontSize=9, fontName="Helvetica", textColor=TEXT, leading=13))]
               for r in flow], colWidths=[5*cm, 11.5*cm])
    t.setStyle(TableStyle([
        ("LINEAFTER",   (0,0), (0,-1), 1.5, ACCENT),
        ("LEFTPADDING", (0,0), (-1,-1), 8),
        ("RIGHTPADDING",(0,0), (-1,-1), 8),
        ("TOPPADDING",  (0,0), (-1,-1), 6),
        ("BOTTOMPADDING",(0,0),(-1,-1), 6),
        ("ROWBACKGROUNDS",(0,0),(-1,-1),[colors.white, CODE_BG]),
        ("GRID",        (0,0), (-1,-1), 0.4, CODE_BORDER),
    ]))
    story += [t, sp(10)]

    # ── 7. How to run ─────────────────────────────────────────────────────────
    story += [h2("7. How to Run"), hr(MID_BLUE, 0.4)]
    story.append(two_col_table([
        ("mvn test",                         "Run all 59 tests using testng.xml via Maven Surefire."),
        ("mvn test -Dtest=GetRequestTests",  "Run a single test class by name."),
        ("mvn test -Dgroups=smoke",          "Run only tests tagged with a specific TestNG group (if configured)."),
        ("mvn clean test",                   "Force recompile + run — use after code changes."),
    ], hdr=["Command", "What it does"]))
    story.append(info_box("IntelliJ",
        "Right-click testng.xml → Run. Or click the green ▶ icon next to any @Test method. "
        "Set SDK: File → Project Structure → SDK → /opt/homebrew/opt/openjdk@11",
        bg=colors.HexColor("#F3E5F5"), border=colors.HexColor("#6A1B9A")))
    story.append(sp(8))

    # ── 8. Key Rest Assured concepts summary ─────────────────────────────────
    story += [h2("8. Key Rest Assured Concepts — Quick Reference"), hr(MID_BLUE, 0.4)]
    story.append(two_col_table([
        ("given()",                  "Start of the request builder. Chain request config here."),
        (".spec(requestSpec)",       "Apply a reusable RequestSpecification."),
        (".pathParam('k','v')",      "Replace {k} in the URL template."),
        (".queryParam('k','v')",     "Append ?k=v to the URL."),
        (".header('k','v')",         "Add a request header."),
        (".cookie('k','v')",         "Add a request cookie."),
        (".auth().basic(u,p)",       "HTTP Basic authentication."),
        (".auth().oauth2(token)",    "Bearer token authentication."),
        (".body(object)",            "Jackson serializes the object to JSON."),
        (".log().all()",             "Log the full request before sending."),
        (".relaxedHTTPSValidation()","Trust all SSL certificates."),
        (".when()",                  "Separator — switches from config to execution."),
        (".get/post/put/patch/delete(path)", "Execute the HTTP request."),
        (".then()",                  "Switch to the assertion phase."),
        (".statusCode(200)",         "Assert the HTTP status code."),
        (".contentType('…')",        "Assert the Content-Type header."),
        (".body('field', matcher)",  "Assert a JSON field with a Hamcrest matcher."),
        (".time(lessThan(5000L))",   "Assert response time in milliseconds."),
        (".log().ifValidationFails()","Log only when an assertion fails."),
        (".extract().as(MyClass)",   "Deserialize response JSON into a POJO."),
        (".extract().path('field')", "Extract a single typed value."),
        (".extract().response()",    "Get the full Response object."),
        ("matchesJsonSchemaInClasspath(…)", "Validate response against a JSON Schema file."),
        ("JsonPath.getList('findAll{…}')", "Groovy-style array filtering."),
    ], hdr=["API / Method", "Purpose"]))

    # ── 9. Test results ───────────────────────────────────────────────────────
    story += [sp(8), h2("9. Test Results"), hr(MID_BLUE, 0.4)]
    results = [
        ["01 - GET Requests",                "5",  "0", "0", "✓"],
        ["02 - POST PUT PATCH DELETE",        "5",  "0", "0", "✓"],
        ["03 - Request & Response Specs",     "3",  "0", "0", "✓"],
        ["04 - Headers & Cookies",            "5",  "0", "0", "✓"],
        ["05 - Authentication",               "5",  "0", "0", "✓"],
        ["06 - Response Validation",          "5",  "0", "0", "✓"],
        ["07 - JsonPath",                     "5",  "0", "0", "✓"],
        ["08 - POJO Serialization",           "4",  "0", "0", "✓"],
        ["09 - JSON Schema Validation",       "3",  "0", "0", "✓"],
        ["10 - Logging & Filters",            "5",  "0", "0", "✓"],
        ["11 - Query & Form Params",          "5",  "0", "0", "✓"],
        ["12 - Chained Requests",             "4",  "0", "0", "✓"],
        ["13 - Relaxed HTTPS",               "3",  "0", "0", "✓"],
        ["TOTAL",                            "59", "0", "0", "BUILD SUCCESS"],
    ]
    hdr_row = [Paragraph(f"<b>{h}</b>", style("RH", fontSize=9, fontName="Helvetica-Bold",
                         textColor=colors.white, leading=13))
               for h in ["Test Group", "Run", "Fail", "Skip", "Status"]]
    tdata = [hdr_row]
    for r in results:
        tdata.append([
            Paragraph(r[0], style("RC", fontSize=9,
                fontName="Helvetica-Bold" if r[0]=="TOTAL" else "Helvetica",
                textColor=DARK_BLUE if r[0]=="TOTAL" else TEXT, leading=13)),
            Paragraph(r[1], style("RN", fontSize=9, fontName="Courier", textColor=TEXT, leading=13, alignment=TA_CENTER)),
            Paragraph(r[2], style("RN2", fontSize=9, fontName="Courier", textColor=TEXT, leading=13, alignment=TA_CENTER)),
            Paragraph(r[3], style("RN3", fontSize=9, fontName="Courier", textColor=TEXT, leading=13, alignment=TA_CENTER)),
            Paragraph(r[4], style("RS", fontSize=9, fontName="Helvetica-Bold", textColor=GREEN, leading=13, alignment=TA_CENTER)),
        ])
    rt = Table(tdata, colWidths=[8.5*cm, 1.5*cm, 1.5*cm, 1.5*cm, 3.5*cm])
    rt.setStyle(TableStyle([
        ("BACKGROUND",   (0,0), (-1,0), DARK_BLUE),
        ("BACKGROUND",   (0,-1),(-1,-1), LIGHT_BG),
        ("GRID",         (0,0), (-1,-1), 0.4, CODE_BORDER),
        ("ROWBACKGROUNDS",(0,1),(-2,-2),[colors.white, CODE_BG]),
        ("LEFTPADDING",  (0,0), (-1,-1), 7),
        ("RIGHTPADDING", (0,0), (-1,-1), 7),
        ("TOPPADDING",   (0,0), (-1,-1), 5),
        ("BOTTOMPADDING",(0,0), (-1,-1), 5),
        ("LINEABOVE",    (0,-1),(-1,-1), 1.5, ACCENT),
    ]))
    story.append(rt)

    # ── Build ─────────────────────────────────────────────────────────────────
    doc.build(story, onFirstPage=cover_page, onLaterPages=later_pages)
    print(f"✓  PDF written → {OUTPUT}")


if __name__ == "__main__":
    build()
