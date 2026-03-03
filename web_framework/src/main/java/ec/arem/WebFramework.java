package ec.arem;

import ec.arem.controller.HttpServer;
import ec.arem.controller.RequestDispatcher;
import ec.arem.model.RequestHandler;
import ec.arem.service.QueryParserService;
import ec.arem.service.RoutingService;
import ec.arem.service.StaticFileService;

import java.io.IOException;


public class WebFramework {


    private static final int DEFAULT_PORT = 8080;
    private static final String DEFAULT_ROUTE_PREFIX = "/App";
    private static RoutingService routingService = new RoutingService(DEFAULT_ROUTE_PREFIX);
    private static QueryParserService queryParserService = new QueryParserService();
    private static StaticFileService staticFileService = new StaticFileService();
    private static HttpServer httpServer;
    private static boolean serverStarted = false;
    private WebFramework() {
    }

    /**
     * Registers a GET REST service route with the specified path and lambda handler.
     * <p>
     * This method allows developers to define REST endpoints using concise lambda
     * expressions. The path is automatically prefixed with the configured route
     * prefix (default: "/App"). The handler receives a {@link ec.arem.model.Request}
     * and a {@link ec.arem.model.Response} and returns a string that becomes the
     * response body.
     * </p>
     *
     * <p><b>Examples:</b></p>
     * <pre>{@code
     * get("/hello", (req, res) -> "Hello World!");
     * get("/greet", (req, res) -> "Hello " + req.getValues("name"));
     * get("/pi", (req, res) -> String.valueOf(Math.PI));
     * }</pre>
     *
     * @param path    the URL path pattern for the route (e.g., "/hello")
     * @param handler the lambda handler that processes the request and returns a response body
     */
    public static void get(String path, RequestHandler handler) {
        routingService.registerGetRoute(path, handler);
    }

    /**
     * Sets the directory where static files are located.
     * <p>
     * The specified directory is relative to the classpath. When a request does
     * not match any registered REST route, the framework will attempt to serve
     * a static file from this directory. For example, setting the directory to
     * "/webroot" will cause the framework to look for files under
     * {@code target/classes/webroot/} when running from Maven.
     * </p>
     *
     * <p><b>Example:</b></p>
     * <pre>{@code
     * staticfiles("/webroot");
     * }</pre>
     *
     * @param directory the classpath-relative directory for static files (e.g., "/webroot")
     */
    public static void staticfiles(String directory) {
        staticFileService.setStaticFilesDirectory(directory);
    }

    /**
     * Starts the embedded HTTP server on the default port (8080).
     * <p>
     * This method initializes the request dispatcher with the configured services,
     * creates the HTTP server, and starts listening for incoming connections. This
     * method blocks the calling thread.
     * </p>
     */
    public static void start() {
        start(DEFAULT_PORT);
    }

    /**
     * Starts the embedded HTTP server on the specified port.
     * <p>
     * This method initializes the request dispatcher with the configured services,
     * creates the HTTP server, and starts listening for incoming connections on the
     * given port. This method blocks the calling thread.
     * </p>
     *
     * @param port the port number to listen on
     */
    public static void start(int port) {
        if (serverStarted) {
            System.err.println("[WebFramework] Server is already running.");
            return;
        }

        RequestDispatcher requestDispatcher = new RequestDispatcher(
                routingService, queryParserService, staticFileService);

        httpServer = new HttpServer(port, requestDispatcher);
        serverStarted = true;

        try {
            httpServer.start();
        } catch (IOException e) {
            System.err.println("[WebFramework] Failed to start server: " + e.getMessage());
            serverStarted = false;
        }
    }

    /**
     * Stops the embedded HTTP server if it is running.
     */
    public static void stop() {
        if (httpServer != null) {
            httpServer.stop();
            serverStarted = false;
        }
    }

    /**
     * Resets the framework to its initial state.
     * Useful for testing purposes.
     */
    public static void reset() {
        stop();
        routingService = new RoutingService(DEFAULT_ROUTE_PREFIX);
        queryParserService = new QueryParserService();
        staticFileService = new StaticFileService();
        serverStarted = false;
    }

    /**
     * Returns the routing service instance (for testing and inspection).
     *
     * @return the {@link RoutingService} instance
     */
    public static RoutingService getRoutingService() {
        return routingService;
    }

    /**
     * Returns the static file service instance (for testing and inspection).
     *
     * @return the {@link StaticFileService} instance
     */
    public static StaticFileService getStaticFileService() {
        return staticFileService;
    }
}
