# Web Framework Development for REST Services

**Package:** `eci.arem`  
**Version:** 1.0  
**Author:** Camilo Castano

---

## Table of Contents

- [Prerequisites](#prerequisites)
- [Architecture](#architecture)
- [Running the Tests](#running-the-tests)
- [How to Run](#how-to-run)

---

## Prerequisites

To build and run this Web Framework, ensure you have the following tools installed on your system:

| Tool | Version | Purpose |
|------|---------|---------|
| **Java Development Kit (JDK)** | 17 or higher | Compiling and running Java code |
| **Apache Maven** | 3.8.0 or higher | Building the project and managing dependencies |
| **Git** (optional) | Latest | Version control and cloning the repository |

### Installation Instructions

**For Linux (Ubuntu/Debian):**
```bash
sudo apt-get update
sudo apt-get install -y openjdk-17-jdk maven
```

**For macOS (using Homebrew):**
```bash
brew install openjdk@17 maven
```

**For Windows:**
Download and install from:
- [OpenJDK 17](https://adoptium.net/)
- [Apache Maven](https://maven.apache.org/download.cgi)

Verify the installation:
```bash
java -version
mvn -version
```

---

## Architecture

The **eci.arem Web Framework** is built on a three-layer architecture following the **Model → Service → Controller** pattern. This separation of concerns ensures maintainability, testability, and extensibility.

### Architecture Diagram

The following diagram illustrates how all components interact within the framework:

![Web Framework Architecture](https://private-us-east-1.manuscdn.com/sessionFile/Ayqm5lv1L4fa1BDtOKSgOQ/sandbox/b3D2ltxfHeEDRzFP0GoyqW-images_1772503906580_na1fn_L2hvbWUvdWJ1bnR1L2FyY2hpdGVjdHVyZV9kaWFncmFt.png?Policy=eyJTdGF0ZW1lbnQiOlt7IlJlc291cmNlIjoiaHR0cHM6Ly9wcml2YXRlLXVzLWVhc3QtMS5tYW51c2Nkbi5jb20vc2Vzc2lvbkZpbGUvQXlxbTVsdjFMNGZhMUJEdE9LU2dPUS9zYW5kYm94L2IzRDJsdHhmSGVFRFJ6RlAwR295cVctaW1hZ2VzXzE3NzI1MDM5MDY1ODBfbmExZm5fTDJodmJXVXZkV0oxYm5SMUwyRnlZMmhwZEdWamRIVnlaVjlrYVdGbmNtRnQucG5nIiwiQ29uZGl0aW9uIjp7IkRhdGVMZXNzVGhhbiI6eyJBV1M6RXBvY2hUaW1lIjoxNzk4NzYxNjAwfX19XX0_&Key-Pair-Id=K2HSFNDJXOU9YS&Signature=W4ZuGWGFVuVqoZsuNYVOzMtaLbw0Ka2qUCb2JFEdj9AFTpJUhA1TYB~wdcdT1dbdAaCHTO3OV73ghhTQ-wIX1NQNFE03XBW9NnX~lfeMP2h5bnEYAtRpC08QQ-hHN4f0ziaCbX5~ph4Js543jRbtaSN0bOm~h~qRKXLGzPFuhpGf5tkmymeSeKvzGf4u-NfDbHmbUE2PtWb0N0LZsruawSS48Wz3u76A9xlfYdsIv3rwWRfIaR8vUGZuqm3ZGpe8eD3I3YHkSsI89Nm7mnGjEC1hLgsFMWzFOuZ7w7JVaFOMPF78leIwAb252PVGi4goNHQzmLfDKFuxmqR4jCbNnA__)

### Component Overview

The framework consists of four primary layers:

#### **1. Facade Layer**

The `WebFramework` class acts as a facade, providing a simple static API that hides the complexity of the internal implementation. Developers interact exclusively with this class to configure and run their applications.

**Key Methods:**
- `get(String path, RequestHandler handler)` — Register a GET REST service with a lambda function
- `staticfiles(String directory)` — Configure the directory for serving static files
- `start()` — Start the HTTP server

#### **2. Controller Layer**

The Controller layer manages HTTP communication and request routing:

| Component | Responsibility |
|-----------|-----------------|
| **HttpServer** | Listens for incoming TCP connections on port 8080 and accepts client requests |
| **RequestDispatcher** | Routes incoming HTTP requests to appropriate handlers or static file services |

#### **3. Service Layer**

The Service layer implements the core business logic:

| Service | Responsibility |
|---------|-----------------|
| **RoutingService** | Maintains a registry of REST routes and matches incoming requests to registered handlers |
| **QueryParserService** | Parses URI paths and extracts query parameters from request URLs |
| **StaticFileService** | Locates and serves static resources (HTML, CSS, JavaScript, images) from the classpath |

#### **4. Model Layer**

The Model layer defines data structures representing HTTP concepts:

| Model | Purpose |
|-------|---------|
| **Request** | Encapsulates HTTP request data including path, method, and query parameters |
| **Response** | Encapsulates HTTP response data including status code, content type, and headers |
| **RequestHandler** | Functional interface enabling lambda-based REST service definitions |
| **RouteEntry** | Maps an HTTP method and path pattern to a specific handler |

### Request Flow

When a client sends an HTTP request to the server, the following sequence occurs:

1. **HttpServer** accepts the TCP connection and passes it to **RequestDispatcher**
2. **RequestDispatcher** reads and parses the HTTP request line
3. **QueryParserService** extracts the path and query parameters from the URI
4. **RoutingService** searches for a matching REST route based on HTTP method and path
5. If a match is found, the corresponding **RequestHandler** (lambda function) is invoked
6. If no route matches, **StaticFileService** attempts to serve the requested file
7. The response is formatted and sent back to the client

---

## Running the Tests

The Web Framework includes **20 comprehensive unit tests** that validate all core functionality. These tests ensure that routing, query parameter extraction, static file serving, and lambda handler execution work correctly.

### Test Results

All tests pass successfully:

![Unit Tests Passed](https://private-us-east-1.manuscdn.com/sessionFile/Ayqm5lv1L4fa1BDtOKSgOQ/sandbox/b3D2ltxfHeEDRzFP0GoyqW-images_1772503906580_na1fn_L2hvbWUvdWJ1bnR1L3Rlc3RzX3Bhc3NlZA.png?Policy=eyJTdGF0ZW1lbnQiOlt7IlJlc291cmNlIjoiaHR0cHM6Ly9wcml2YXRlLXVzLWVhc3QtMS5tYW51c2Nkbi5jb20vc2Vzc2lvbkZpbGUvQXlxbTVsdjFMNGZhMUJEdE9LU2dPUS9zYW5kYm94L2IzRDJsdHhmSGVFRFJ6RlAwR295cVctaW1hZ2VzXzE3NzI1MDM5MDY1ODBfbmExZm5fTDJodmJXVXZkV0oxYm5SMUwzUmxjM1J6WDNCaGMzTmxaQS5wbmciLCJDb25kaXRpb24iOnsiRGF0ZUxlc3NUaGFuIjp7IkFXUzpFcG9jaFRpbWUiOjE3OTg3NjE2MDB9fX1dfQ__&Key-Pair-Id=K2HSFNDJXOU9YS&Signature=p~PAwc7gjSbMsmdFgsm0Pgr1eGvxjdmQ7Ynxqoid1-hSrtr-uoXt1fh1nVxSs80dQmU8sE8aDRpVa7rPryUG1QUd5ctKkyHPIQNlAlxG8uJDOanY8wFNTLZY9K5qZTunjRibq7pmRY4fPELmSfVKkka1aOpdZ95IwFwCS7iIy3ZNzDc8fgcCMZj1QTLnRdc~LYpBqyQ8ieQbjFZhLGSr0-moO6gi~t34T5vE5TWSoxZZmDmobotv5T2xx9iVOIWF2Np7NKjj2dFtfVw0cUJFfyY6zwqgYfFdbANXYdtNYZUXh5s3lSIo~C5TPV0Cvp7OvlMUxKxI7ytTAeuhuxoSBA__)

### Unit Tests Description

#### **Request Model Tests**

**Test: testRequestGetValues** — Validates that query parameters are correctly extracted and retrieved from the Request object.

```java
@Test
void testRequestGetValues() {
    Map<String, String> params = new HashMap<>();
    params.put("name", "Pedro");
    params.put("age", "25");
    Request request = new Request("/App/hello", "GET", params);

    assertEquals("Pedro", request.getValues("name"));     // ✓ PASSED
    assertEquals("25", request.getValues("age"));         // ✓ PASSED
    assertNull(request.getValues("nonexistent"));         // ✓ PASSED
}
```

This test confirms that the `Request` object correctly stores and retrieves individual query parameters. It also verifies that requesting a non-existent parameter returns `null`.

---

**Test: testRequestPath** — Ensures that the Request object correctly stores and retrieves the request path and HTTP method.

```java
@Test
void testRequestPath() {
    Request request = new Request("/App/hello", "GET", new HashMap<>());
    assertEquals("/App/hello", request.getPath());        // ✓ PASSED
    assertEquals("GET", request.getMethod());             // ✓ PASSED
}
```

This test verifies that the Request model accurately captures the HTTP method and request path for later routing and processing.

---

#### **Response Model Tests**

**Test: testResponseDefaults** — Validates that the Response object initializes with appropriate default values.

```java
@Test
void testResponseDefaults() {
    Response response = new Response();
    assertEquals(200, response.getStatusCode());          // ✓ PASSED
    assertEquals("text/html", response.getContentType()); // ✓ PASSED
    assertEquals("", response.getBody());                 // ✓ PASSED
}
```

This test ensures that newly created Response objects have sensible defaults: HTTP 200 OK status, HTML content type, and an empty body.

---

**Test: testResponseFluentApi** — Confirms that the Response class supports method chaining for building responses fluently.

```java
@Test
void testResponseFluentApi() {
    Response response = new Response()
            .setStatusCode(201)
            .setContentType("application/json")
            .setBody("{\"status\":\"created\"}");

    assertEquals(201, response.getStatusCode());                    // ✓ PASSED
    assertEquals("application/json", response.getContentType());   // ✓ PASSED
    assertEquals("{\"status\":\"created\"}", response.getBody());  // ✓ PASSED
}
```

This test validates that all Response setter methods return `this`, enabling fluent API usage for convenient response construction.

---

#### **RequestHandler Lambda Tests**

**Test: testLambdaHandler** — Validates that lambda functions can be used as request handlers and execute correctly.

```java
@Test
void testLambdaHandler() {
    RequestHandler handler = (req, res) -> "Hello World!";
    Request request = new Request("/test", "GET", new HashMap<>());
    Response response = new Response();

    String result = handler.handle(request, response);
    assertEquals("Hello World!", result);                  // ✓ PASSED
}
```

This test confirms that the `RequestHandler` functional interface correctly accepts lambda expressions and executes them with Request and Response parameters.

---

**Test: testLambdaHandlerWithQueryParams** — Tests lambda handlers that access query parameters from the request.

```java
@Test
void testLambdaHandlerWithQueryParams() {
    RequestHandler handler = (req, res) -> "Hello " + req.getValues("name");
    Map<String, String> params = new HashMap<>();
    params.put("name", "Pedro");
    Request request = new Request("/App/hello", "GET", params);
    Response response = new Response();

    String result = handler.handle(request, response);
    assertEquals("Hello Pedro", result);                   // ✓ PASSED
}
```

This test demonstrates that lambda handlers can extract and use query parameters to generate dynamic responses.

---

**Test: testLambdaHandlerPi** — Validates that lambda handlers can perform computations and return results.

```java
@Test
void testLambdaHandlerPi() {
    RequestHandler handler = (req, res) -> String.valueOf(Math.PI);
    Request request = new Request("/App/pi", "GET", new HashMap<>());
    Response response = new Response();

    String result = handler.handle(request, response);
    assertEquals("3.141592653589793", result);             // ✓ PASSED
}
```

This test verifies that lambda handlers can execute arbitrary Java code and return computed values as response bodies.

---

#### **RouteEntry Tests**

**Test: testRouteEntryMatches** — Ensures that RouteEntry correctly matches requests by HTTP method and path.

```java
@Test
void testRouteEntryMatches() {
    RequestHandler handler = (req, res) -> "test";
    RouteEntry route = new RouteEntry("GET", "/App/hello", handler);

    assertTrue(route.matches("GET", "/App/hello"));        // ✓ PASSED
    assertFalse(route.matches("POST", "/App/hello"));      // ✓ PASSED
    assertFalse(route.matches("GET", "/App/other"));       // ✓ PASSED
}
```

This test confirms that routes only match when both the HTTP method and path exactly correspond to the registered route.

---

#### **QueryParserService Tests**

**Test: testExtractPath** — Validates that the QueryParserService correctly extracts the path from URIs containing query strings.

```java
@Test
void testExtractPath() {
    assertEquals("/App/hello", queryParserService.extractPath("/App/hello?name=Pedro"));
    assertEquals("/App/pi", queryParserService.extractPath("/App/pi"));
    assertEquals("/index.html", queryParserService.extractPath("/index.html"));
    // ✓ All paths correctly extracted
}
```

This test ensures that the service properly separates the path component from query parameters.

---

**Test: testParseQueryParameters** — Confirms that single query parameters are correctly parsed into key-value pairs.

```java
@Test
void testParseQueryParameters() {
    Map<String, String> params = queryParserService.parseQueryParameters("/App/hello?name=Pedro");
    assertEquals("Pedro", params.get("name"));             // ✓ PASSED
}
```

This test verifies that the service correctly tokenizes and decodes query strings into a map of parameters.

---

**Test: testParseMultipleQueryParameters** — Tests parsing of URIs with multiple query parameters.

```java
@Test
void testParseMultipleQueryParameters() {
    Map<String, String> params = queryParserService.parseQueryParameters(
            "/App/greet?name=Pedro&city=Quito&age=25");
    assertEquals("Pedro", params.get("name"));             // ✓ PASSED
    assertEquals("Quito", params.get("city"));             // ✓ PASSED
    assertEquals("25", params.get("age"));                 // ✓ PASSED
}
```

This test confirms that the service can handle multiple parameters separated by ampersands.

---

**Test: testParseEmptyQueryString** — Validates that URIs without query strings are handled gracefully.

```java
@Test
void testParseEmptyQueryString() {
    Map<String, String> params = queryParserService.parseQueryParameters("/App/pi");
    assertTrue(params.isEmpty());                          // ✓ PASSED
}
```

This test ensures that the service returns an empty map when no query parameters are present.

---

**Test: testParseNullUri** — Tests error handling when a null URI is provided.

```java
@Test
void testParseNullUri() {
    Map<String, String> params = queryParserService.parseQueryParameters(null);
    assertTrue(params.isEmpty());                          // ✓ PASSED
    assertEquals("/", queryParserService.extractPath(null));
    // ✓ PASSED - Defaults to root path
}
```

This test confirms that the service handles null inputs gracefully by returning empty maps and default paths.

---

#### **RoutingService Tests**

**Test: testRegisterAndFindRoute** — Validates that routes can be registered and subsequently found by the routing service.

```java
@Test
void testRegisterAndFindRoute() {
    RequestHandler handler = (req, res) -> "Hello!";
    routingService.registerGetRoute("/hello", handler);

    RouteEntry found = routingService.findMatchingRoute("GET", "/App/hello");
    assertNotNull(found);                                  // ✓ PASSED
    assertEquals("/App/hello", found.getPathPattern());   // ✓ PASSED
}
```

This test confirms that the RoutingService correctly stores registered routes and retrieves them when matching requests.

---

**Test: testRouteNotFound** — Ensures that the routing service returns null when no matching route exists.

```java
@Test
void testRouteNotFound() {
    RouteEntry found = routingService.findMatchingRoute("GET", "/App/nonexistent");
    assertNull(found);                                     // ✓ PASSED
}
```

This test verifies that the service correctly handles requests for unregistered routes.

---

**Test: testMultipleRoutes** — Tests that the routing service can manage multiple registered routes simultaneously.

```java
@Test
void testMultipleRoutes() {
    routingService.registerGetRoute("/hello", (req, res) -> "Hello!");
    routingService.registerGetRoute("/pi", (req, res) -> String.valueOf(Math.PI));

    assertNotNull(routingService.findMatchingRoute("GET", "/App/hello"));
    assertNotNull(routingService.findMatchingRoute("GET", "/App/pi"));
    assertNull(routingService.findMatchingRoute("GET", "/App/other"));
    // ✓ All assertions PASSED
}
```

This test confirms that the service can handle multiple routes without conflicts and correctly route requests to the appropriate handlers.

---

#### **StaticFileService Tests**

**Test: testGetContentType** — Validates that the StaticFileService correctly determines MIME types based on file extensions.

```java
@Test
void testGetContentType() {
    assertEquals("text/html", staticFileService.getContentType("/index.html"));
    assertEquals("text/css", staticFileService.getContentType("/styles.css"));
    assertEquals("application/javascript", staticFileService.getContentType("/app.js"));
    assertEquals("image/png", staticFileService.getContentType("/logo.png"));
    assertEquals("image/jpeg", staticFileService.getContentType("/photo.jpg"));
    assertEquals("application/octet-stream", staticFileService.getContentType("/unknown"));
    // ✓ All content types correctly identified
}
```

This test ensures that the service maintains an accurate mapping of file extensions to MIME types, with a sensible default for unknown types.

---

**Test: testSetStaticFilesDirectory** — Confirms that the static files directory can be configured.

```java
@Test
void testSetStaticFilesDirectory() {
    staticFileService.setStaticFilesDirectory("/custom/path");
    assertEquals("/custom/path", staticFileService.getStaticFilesDirectory());
    // ✓ PASSED
}
```

This test validates that the service allows developers to specify where static files are located.

---

**Test: testReadStaticFile** — Tests that the StaticFileService can successfully read static files from the configured directory.

```java
@Test
void testReadStaticFile() {
    staticFileService.setStaticFilesDirectory("/webroot");
    byte[] content = staticFileService.readStaticFile("/index.html");
    assertNotNull(content);                                // ✓ PASSED
    assertTrue(content.length > 0);                        // ✓ PASSED
    String htmlContent = new String(content);
    assertTrue(htmlContent.contains("Web Framework"));     // ✓ PASSED
}
```

This test confirms that the service can locate, read, and return the content of static files from the classpath.

---

**Test: testReadNonExistentFile** — Validates that the StaticFileService returns null when attempting to read a file that does not exist.

```java
@Test
void testReadNonExistentFile() {
    staticFileService.setStaticFilesDirectory("/webroot");
    byte[] content = staticFileService.readStaticFile("/nonexistent.html");
    assertNull(content);                                   // ✓ PASSED
}
```

This test confirms that the service handles missing files gracefully by returning `null`, allowing the framework to respond with appropriate 404 errors.

---

## How to Run

This section provides step-by-step instructions for compiling the project and running the server.

### Step 1: Clone or Extract the Project

```bash
cd web_framework
```

### Step 2: Compile the Project

Compile the Java source code and package the project:

```bash
mvn clean compile
```

This command will:
- Clean any previous build artifacts
- Compile all Java source files
- Resolve and download dependencies

**Expected Output:**
```
[INFO] BUILD SUCCESS
```

### Step 3: Run the Server

Start the HTTP server using Maven's exec plugin:

```bash
mvn exec:java -Dexec.mainClass="eci.arem.WebFrameworkApp"
```

**Expected Output:**
```
[StaticFileService] Static files directory set to: /webroot
[RoutingService] Registered GET route: /App/hello
[RoutingService] Registered GET route: /App/pi
========================================
  Web Framework Server Started
  Listening on port: 8080
  URL: http://localhost:8080
========================================
```

The server is now running and listening on `http://localhost:8080`.

### Step 4: Access the Web Interface

Open your web browser and navigate to:

```
http://localhost:8080
```

You should see the Web Framework welcome page:

![Web Framework Home Interface](https://private-us-east-1.manuscdn.com/sessionFile/Ayqm5lv1L4fa1BDtOKSgOQ/sandbox/b3D2ltxfHeEDRzFP0GoyqW-images_1772503906580_na1fn_L2hvbWUvdWJ1bnR1L2ludGVyZmFjZV9ob21l.png?Policy=eyJTdGF0ZW1lbnQiOlt7IlJlc291cmNlIjoiaHR0cHM6Ly9wcml2YXRlLXVzLWVhc3QtMS5tYW51c2Nkbi5jb20vc2Vzc2lvbkZpbGUvQXlxbTVsdjFMNGZhMUJEdE9LU2dPUS9zYW5kYm94L2IzRDJsdHhmSGVFRFJ6RlAwR295cVctaW1hZ2VzXzE3NzI1MDM5MDY1ODBfbmExZm5fTDJodmJXVXZkV0oxYm5SMUwybHVkR1Z5Wm1GalpWOW9iMjFsLnBuZyIsIkNvbmRpdGlvbiI6eyJEYXRlTGVzc1RoYW4iOnsiQVdTOkVwb2NoVGltZSI6MTc5ODc2MTYwMH19fV19&Key-Pair-Id=K2HSFNDJXOU9YS&Signature=qZ-doDOkFLybSFwV39YCxDksQrMTxPBx6-dN7P9up5ez6azKwABAlSUdjjVFZhiu4V31SE4A0dDCREUe4Pl0~YWuXiPtcPbfzV7Xehqa81gOa0L0lPAAsUOefsjMVz1pVe68tDcYH6Y9NhG6JxHA8o0IINP8fglAqHBDK8vL3brjgPtfW4dpOSiCrb98YZQMPMA~O7ox7Y3Kj42eu5JMLKk4u7OatwxoKQZ-Cgxr4sYATREIGwkuE6krS588wrYHtq-aCk472uOdvMbUJ9vGySbQHD5kfQi6h-da1D0tTk~mgOIZB~EFEV9YgdU8Mw8KOYIcRcCJvTPgLqBpSmUTYw__)

The interface displays:
- **Welcome Banner:** Introduction to the Web Framework
- **About Section:** Description of framework capabilities
- **Available REST Endpoints:** Documentation of the two registered endpoints
- **Test Console:** Interactive interface to test the API

### Step 5: Test the REST Endpoints

#### **Endpoint 1: GET /App/hello**

This endpoint accepts a `name` query parameter and returns a personalized greeting.

**URL:** `http://localhost:8080/App/hello?name=Pedro`

**Response:**
```
Hello Pedro
```

**Browser Result:**

![Hello Endpoint Response](https://private-us-east-1.manuscdn.com/sessionFile/Ayqm5lv1L4fa1BDtOKSgOQ/sandbox/b3D2ltxfHeEDRzFP0GoyqW-images_1772503906580_na1fn_L2hvbWUvdWJ1bnR1L2ludGVyZmFjZV9oZWxsbw.png?Policy=eyJTdGF0ZW1lbnQiOlt7IlJlc291cmNlIjoiaHR0cHM6Ly9wcml2YXRlLXVzLWVhc3QtMS5tYW51c2Nkbi5jb20vc2Vzc2lvbkZpbGUvQXlxbTVsdjFMNGZhMUJEdE9LU2dPUS9zYW5kYm94L2IzRDJsdHhmSGVFRFJ6RlAwR295cVctaW1hZ2VzXzE3NzI1MDM5MDY1ODBfbmExZm5fTDJodmJXVXZkV0oxYm5SMUwybHVkR1Z5Wm1GalpWOW9aV3hzYncucG5nIiwiQ29uZGl0aW9uIjp7IkRhdGVMZXNzVGhhbiI6eyJBV1M6RXBvY2hUaW1lIjoxNzk4NzYxNjAwfX19XX0_&Key-Pair-Id=K2HSFNDJXOU9YS&Signature=jq0SngDmWcsWu4wDtvBJB~-wogzFvOzPbDwvcd-06KZ-gUnIDAPsazDRDQW6dq1fCbNWWdzHfHUhh~V-LIYs19l6sXFty-NhCP1E02Su1vNBURypBgYd32u8Wuwa8ur5fw2SgCXDmHiNJgq09W8o8Zwx1XdqxRTUWRMGC4emzDxc0W8rg5avBy52gpKdO-~tc9yDGBpkMoSrpYMQS15N3yVvJ~4MZ7Hly8AIzlF1P3Qu-7jhnlaYo1c72e8d8BQ8xSbp7k44fUgFDSEs6BXwhQlHxIztgX9J7fvw2bMGiVAD5oXURaUzvqlEtd1xmm-9N~uTl2hLDFzWceSgeX183g__)


