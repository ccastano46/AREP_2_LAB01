package ec.arem.model;

import java.util.HashMap;
import java.util.Map;

public class Request {

    private final String path;
    private final String method;
    private final Map<String, String> queryParameters;

    /**
     * Constructs a new Request with the specified path, method, and query parameters.
     *
     * @param path            the URI path of the request
     * @param method          the HTTP method (e.g., "GET")
     * @param queryParameters a map of query parameter names to their values
     */
    public Request(String path, String method, Map<String, String> queryParameters) {
        this.path = path;
        this.method = method;
        this.queryParameters = queryParameters != null ? queryParameters : new HashMap<>();
    }

    /**
     * Returns the URI path of this request.
     *
     * @return the request path
     */
    public String getPath() {
        return path;
    }

    /**
     * Returns the HTTP method of this request.
     *
     * @return the HTTP method (e.g., "GET")
     */
    public String getMethod() {
        return method;
    }

    /**
     * Retrieves the value of a specific query parameter by its name.
     * <p>
     * This method allows developers to extract individual query parameter values
     * from the request URL. For example, for the URL "/hello?name=Pedro",
     * calling {@code getValues("name")} would return "Pedro".
     * </p>
     *
     * @param parameterName the name of the query parameter to retrieve
     * @return the value of the specified query parameter, or {@code null} if not present
     */
    public String getValues(String parameterName) {
        return queryParameters.get(parameterName);
    }

    /**
     * Returns the complete map of query parameters.
     *
     * @return an unmodifiable view of the query parameters map
     */
    public Map<String, String> getAllQueryParameters() {
        return new HashMap<>(queryParameters);
    }

    /**
     * Returns a string representation of this request.
     *
     * @return a string describing the request method, path, and query parameters
     */
    @Override
    public String toString() {
        return "Request{" +
                "method='" + method + '\'' +
                ", path='" + path + '\'' +
                ", queryParameters=" + queryParameters +
                '}';
    }
}
