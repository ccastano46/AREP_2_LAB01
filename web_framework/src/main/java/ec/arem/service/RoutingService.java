package ec.arem.service;

import ec.arem.model.RequestHandler;
import ec.arem.model.RouteEntry;

import java.util.ArrayList;
import java.util.List;

public class RoutingService {


    private final List<RouteEntry> registeredRoutes;
    private final String routePrefix;

    /**
     * Constructs a new RoutingService with the specified route prefix.
     *
     * @param routePrefix the prefix to prepend to all registered route paths (e.g., "/App")
     */
    public RoutingService(String routePrefix) {
        this.registeredRoutes = new ArrayList<>();
        this.routePrefix = routePrefix != null ? routePrefix : "";
    }

    /**
     * Constructs a new RoutingService with no route prefix.
     */
    public RoutingService() {
        this("");
    }

    /**
     * Registers a new GET route with the specified path pattern and handler.
     * <p>
     * The path pattern is automatically prefixed with the configured route prefix.
     * For example, if the prefix is "/App" and the path is "/hello", the effective
     * route will match requests to "/App/hello".
     * </p>
     *
     * @param pathPattern the URL path pattern for the route (e.g., "/hello")
     * @param handler     the lambda handler that processes matching requests
     */
    public void registerGetRoute(String pathPattern, RequestHandler handler) {
        String fullPath = routePrefix + pathPattern;
        RouteEntry routeEntry = new RouteEntry("GET", fullPath, handler);
        registeredRoutes.add(routeEntry);
        System.out.println("[RoutingService] Registered GET route: " + fullPath);
    }

    /**
     * Finds a matching route entry for the given HTTP method and request path.
     *
     * @param httpMethod  the HTTP method of the incoming request (e.g., "GET")
     * @param requestPath the URI path of the incoming request
     * @return the matching {@link RouteEntry}, or {@code null} if no route matches
     */
    public RouteEntry findMatchingRoute(String httpMethod, String requestPath) {
        for (RouteEntry route : registeredRoutes) {
            if (route.matches(httpMethod, requestPath)) {
                return route;
            }
        }
        return null;
    }

    /**
     * Returns the list of all registered route entries.
     *
     * @return a list of {@link RouteEntry} objects
     */
    public List<RouteEntry> getAllRoutes() {
        return new ArrayList<>(registeredRoutes);
    }

    /**
     * Returns the configured route prefix.
     *
     * @return the route prefix string
     */
    public String getRoutePrefix() {
        return routePrefix;
    }
}
