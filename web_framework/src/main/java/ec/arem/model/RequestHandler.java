package ec.arem.model;

@FunctionalInterface
public interface RequestHandler {

    /**
     * Handles an HTTP request and produces a response body string.
     *
     * @param request  the incoming HTTP request containing path, method, and query parameters
     * @param response the outgoing HTTP response that can be configured by the handler
     * @return a string representing the response body to be sent to the client
     */
    String handle(Request request, Response response);
}
