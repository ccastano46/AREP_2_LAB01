package ec.arem;

import ec.arem.model.Request;
import ec.arem.model.Response;
import ec.arem.model.RequestHandler;
import ec.arem.model.RouteEntry;
import ec.arem.service.QueryParserService;
import ec.arem.service.RoutingService;
import ec.arem.service.StaticFileService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;


class WebFrameworkTest {

    private QueryParserService queryParserService;
    private RoutingService routingService;
    private StaticFileService staticFileService;

    @BeforeEach
    void setUp() {
        queryParserService = new QueryParserService();
        routingService = new RoutingService("/App");
        staticFileService = new StaticFileService();
    }

    // ==================== Request Model Tests ====================

    @Test
    void testRequestGetValues() {
        Map<String, String> params = new HashMap<>();
        params.put("name", "Pedro");
        params.put("age", "25");
        Request request = new Request("/App/hello", "GET", params);

        assertEquals("Pedro", request.getValues("name"));
        assertEquals("25", request.getValues("age"));
        assertNull(request.getValues("nonexistent"));
    }

    @Test
    void testRequestPath() {
        Request request = new Request("/App/hello", "GET", new HashMap<>());
        assertEquals("/App/hello", request.getPath());
        assertEquals("GET", request.getMethod());
    }

    // ==================== Response Model Tests ====================

    @Test
    void testResponseDefaults() {
        Response response = new Response();
        assertEquals(200, response.getStatusCode());
        assertEquals("text/html", response.getContentType());
        assertEquals("", response.getBody());
    }

    @Test
    void testResponseFluentApi() {
        Response response = new Response()
                .setStatusCode(201)
                .setContentType("application/json")
                .setBody("{\"status\":\"created\"}");

        assertEquals(201, response.getStatusCode());
        assertEquals("application/json", response.getContentType());
        assertEquals("{\"status\":\"created\"}", response.getBody());
    }

    // ==================== RequestHandler Lambda Tests ====================

    @Test
    void testLambdaHandler() {
        RequestHandler handler = (req, res) -> "Hello World!";
        Request request = new Request("/test", "GET", new HashMap<>());
        Response response = new Response();

        String result = handler.handle(request, response);
        assertEquals("Hello World!", result);
    }

    @Test
    void testLambdaHandlerWithQueryParams() {
        RequestHandler handler = (req, res) -> "Hello " + req.getValues("name");
        Map<String, String> params = new HashMap<>();
        params.put("name", "Pedro");
        Request request = new Request("/App/hello", "GET", params);
        Response response = new Response();

        String result = handler.handle(request, response);
        assertEquals("Hello Pedro", result);
    }

    @Test
    void testLambdaHandlerPi() {
        RequestHandler handler = (req, res) -> String.valueOf(Math.PI);
        Request request = new Request("/App/pi", "GET", new HashMap<>());
        Response response = new Response();

        String result = handler.handle(request, response);
        assertEquals("3.141592653589793", result);
    }

    // ==================== RouteEntry Tests ====================

    @Test
    void testRouteEntryMatches() {
        RequestHandler handler = (req, res) -> "test";
        RouteEntry route = new RouteEntry("GET", "/App/hello", handler);

        assertTrue(route.matches("GET", "/App/hello"));
        assertFalse(route.matches("POST", "/App/hello"));
        assertFalse(route.matches("GET", "/App/other"));
    }

    // ==================== QueryParserService Tests ====================

    @Test
    void testExtractPath() {
        assertEquals("/App/hello", queryParserService.extractPath("/App/hello?name=Pedro"));
        assertEquals("/App/pi", queryParserService.extractPath("/App/pi"));
        assertEquals("/index.html", queryParserService.extractPath("/index.html"));
    }

    @Test
    void testParseQueryParameters() {
        Map<String, String> params = queryParserService.parseQueryParameters("/App/hello?name=Pedro");
        assertEquals("Pedro", params.get("name"));
    }

    @Test
    void testParseMultipleQueryParameters() {
        Map<String, String> params = queryParserService.parseQueryParameters(
                "/App/greet?name=Pedro&city=Quito&age=25");
        assertEquals("Pedro", params.get("name"));
        assertEquals("Quito", params.get("city"));
        assertEquals("25", params.get("age"));
    }

    @Test
    void testParseEmptyQueryString() {
        Map<String, String> params = queryParserService.parseQueryParameters("/App/pi");
        assertTrue(params.isEmpty());
    }

    @Test
    void testParseNullUri() {
        Map<String, String> params = queryParserService.parseQueryParameters(null);
        assertTrue(params.isEmpty());
        assertEquals("/", queryParserService.extractPath(null));
    }

    // ==================== RoutingService Tests ====================

    @Test
    void testRegisterAndFindRoute() {
        RequestHandler handler = (req, res) -> "Hello!";
        routingService.registerGetRoute("/hello", handler);

        RouteEntry found = routingService.findMatchingRoute("GET", "/App/hello");
        assertNotNull(found);
        assertEquals("/App/hello", found.getPathPattern());
    }

    @Test
    void testRouteNotFound() {
        RouteEntry found = routingService.findMatchingRoute("GET", "/App/nonexistent");
        assertNull(found);
    }

    @Test
    void testMultipleRoutes() {
        routingService.registerGetRoute("/hello", (req, res) -> "Hello!");
        routingService.registerGetRoute("/pi", (req, res) -> String.valueOf(Math.PI));

        assertNotNull(routingService.findMatchingRoute("GET", "/App/hello"));
        assertNotNull(routingService.findMatchingRoute("GET", "/App/pi"));
        assertNull(routingService.findMatchingRoute("GET", "/App/other"));
    }

    // ==================== StaticFileService Tests ====================

    @Test
    void testGetContentType() {
        assertEquals("text/html", staticFileService.getContentType("/index.html"));
        assertEquals("text/css", staticFileService.getContentType("/styles.css"));
        assertEquals("application/javascript", staticFileService.getContentType("/app.js"));
        assertEquals("image/png", staticFileService.getContentType("/logo.png"));
        assertEquals("image/jpeg", staticFileService.getContentType("/photo.jpg"));
        assertEquals("application/octet-stream", staticFileService.getContentType("/unknown"));
    }

    @Test
    void testSetStaticFilesDirectory() {
        staticFileService.setStaticFilesDirectory("/custom/path");
        assertEquals("/custom/path", staticFileService.getStaticFilesDirectory());
    }

    @Test
    void testReadStaticFile() {
        staticFileService.setStaticFilesDirectory("/webroot");
        byte[] content = staticFileService.readStaticFile("/index.html");
        assertNotNull(content);
        assertTrue(content.length > 0);
        String htmlContent = new String(content);
        assertTrue(htmlContent.contains("Web Framework"));
    }

    @Test
    void testReadNonExistentFile() {
        staticFileService.setStaticFilesDirectory("/webroot");
        byte[] content = staticFileService.readStaticFile("/nonexistent.html");
        assertNull(content);
    }
}
