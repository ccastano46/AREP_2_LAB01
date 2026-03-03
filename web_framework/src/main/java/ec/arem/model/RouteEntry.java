package ec.arem.model;

public class RouteEntry {

    private final String httpMethod;
    private final String pathPattern;
    private final RequestHandler handler;

    /**
     * Constructs a new RouteEntry with the specified HTTP method, path pattern, and handler.
     *
     * @param httpMethod  the HTTP method (e.g., "GET")
     * @param pathPattern the URL path pattern to match
     * @param handler     the lambda handler that processes the request
     */
    public RouteEntry(String httpMethod, String pathPattern, RequestHandler handler) {
        this.httpMethod = httpMethod;
        this.pathPattern = pathPattern;
        this.handler = handler;
    }

    /**
     * Returns the HTTP method for this route.
     *
     * @return the HTTP method string
     */
    public String getHttpMethod() {
        return httpMethod;
    }

    /**
     * Returns the URL path pattern for this route.
     *
     * @return the path pattern string
     */
    public String getPathPattern() {
        return pathPattern;
    }

    /**
     * Returns the request handler associated with this route.
     *
     * @return the {@link RequestHandler} instance
     */
    public RequestHandler getHandler() {
        return handler;
    }

    /**
     * Checks whether this route matches the given HTTP method and request path.
     *
     * @param method the HTTP method of the incoming request
     * @param path   the URI path of the incoming request
     * @return {@code true} if this route matches the method and path, {@code false} otherwise
     */
    public boolean matches(String method, String path) {
        return this.httpMethod.equalsIgnoreCase(method) && this.pathPattern.equals(path);
    }

    /**
     * Returns a string representation of this route entry.
     *
     * @return a string describing the HTTP method and path pattern
     */
    @Override
    public String toString() {
        return "RouteEntry{" +
                "httpMethod='" + httpMethod + '\'' +
                ", pathPattern='" + pathPattern + '\'' +
                '}';
    }
}
