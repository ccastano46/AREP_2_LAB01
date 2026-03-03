package ec.arem.controller;

import ec.arem.model.Request;
import ec.arem.model.Response;
import ec.arem.model.RouteEntry;
import ec.arem.service.QueryParserService;
import ec.arem.service.RoutingService;
import ec.arem.service.StaticFileService;

import java.io.*;
import java.net.Socket;
import java.util.Map;


public class RequestDispatcher {


    private final RoutingService routingService;
    private final QueryParserService queryParserService;
    private final StaticFileService staticFileService;

    /**
     * Constructs a new RequestDispatcher with the specified services.
     *
     * @param routingService    the service for managing and finding REST routes
     * @param queryParserService the service for parsing query parameters
     * @param staticFileService  the service for serving static files
     */
    public RequestDispatcher(RoutingService routingService,
                             QueryParserService queryParserService,
                             StaticFileService staticFileService) {
        this.routingService = routingService;
        this.queryParserService = queryParserService;
        this.staticFileService = staticFileService;
    }

    /**
     * Dispatches an incoming client connection by reading the HTTP request,
     * routing it to the appropriate handler, and sending back the response.
     *
     * @param clientSocket the client socket representing the incoming connection
     */
    public void dispatch(Socket clientSocket) {
        try (
            BufferedReader inputReader = new BufferedReader(
                new InputStreamReader(clientSocket.getInputStream()));
            OutputStream outputStream = clientSocket.getOutputStream()
        ) {
            // Read the HTTP request line (e.g., "GET /App/hello?name=Pedro HTTP/1.1")
            String requestLine = inputReader.readLine();

            if (requestLine == null || requestLine.isEmpty()) {
                sendErrorResponse(outputStream, 400, "Bad Request");
                return;
            }

            System.out.println("[RequestDispatcher] Received: " + requestLine);

            // Parse the request line into its components
            String[] requestParts = requestLine.split(" ");
            if (requestParts.length < 3) {
                sendErrorResponse(outputStream, 400, "Bad Request");
                return;
            }

            String httpMethod = requestParts[0];
            String rawUri = requestParts[1];

            // Consume remaining headers (we don't need them for basic functionality)
            String headerLine;
            while ((headerLine = inputReader.readLine()) != null && !headerLine.isEmpty()) {
                // Read and discard headers
            }

            // Extract the path and query parameters from the URI
            String requestPath = queryParserService.extractPath(rawUri);
            Map<String, String> queryParameters = queryParserService.parseQueryParameters(rawUri);

            // Redirect root path "/" to "/index.html" for default document serving
            if (requestPath.equals("/")) {
                requestPath = "/index.html";
                System.out.println("[RequestDispatcher] Redirecting / to /index.html");
            }

            // Build the Request and Response model objects
            Request request = new Request(requestPath, httpMethod, queryParameters);
            Response response = new Response();

            // Try to find a matching REST route
            RouteEntry matchingRoute = routingService.findMatchingRoute(httpMethod, requestPath);

            if (matchingRoute != null) {
                handleRestRequest(matchingRoute, request, response, outputStream);
            } else {
                handleStaticFileRequest(requestPath, outputStream);
            }

        } catch (IOException e) {
            System.err.println("[RequestDispatcher] Error processing request: " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                System.err.println("[RequestDispatcher] Error closing client socket: " + e.getMessage());
            }
        }
    }

    /**
     * Handles a request that matches a registered REST route by invoking the
     * route's lambda handler and sending the result as an HTTP response.
     *
     * @param routeEntry   the matching route entry
     * @param request      the parsed HTTP request
     * @param response     the HTTP response object
     * @param outputStream the output stream to write the response to
     * @throws IOException if an I/O error occurs while writing the response
     */
    private void handleRestRequest(RouteEntry routeEntry, Request request,
                                    Response response, OutputStream outputStream) throws IOException {
        try {
            String responseBody = routeEntry.getHandler().handle(request, response);

            if (responseBody == null) {
                responseBody = "";
            }

            String contentType = response.getContentType();
            int statusCode = response.getStatusCode();

            sendTextResponse(outputStream, statusCode, contentType, responseBody);

        } catch (Exception e) {
            System.err.println("[RequestDispatcher] Error in route handler: " + e.getMessage());
            sendErrorResponse(outputStream, 500, "Internal Server Error: " + e.getMessage());
        }
    }

    /**
     * Handles a request for a static file by reading the file from the static
     * files directory and sending it as an HTTP response.
     *
     * @param requestPath  the path of the requested static file
     * @param outputStream the output stream to write the response to
     * @throws IOException if an I/O error occurs while writing the response
     */
    private void handleStaticFileRequest(String requestPath, OutputStream outputStream) throws IOException {
        byte[] fileContent = staticFileService.readStaticFile(requestPath);

        if (fileContent != null) {
            String contentType = staticFileService.getContentType(requestPath);
            sendBinaryResponse(outputStream, 200, contentType, fileContent);
        } else {
            sendErrorResponse(outputStream, 404,
                "404 Not Found: The requested resource '" + requestPath + "' was not found.");
        }
    }

    /**
     * Sends a text-based HTTP response to the client.
     *
     * @param outputStream the output stream to write to
     * @param statusCode   the HTTP status code
     * @param contentType  the MIME content type
     * @param body         the response body text
     * @throws IOException if an I/O error occurs
     */
    private void sendTextResponse(OutputStream outputStream, int statusCode,
                                   String contentType, String body) throws IOException {
        byte[] bodyBytes = body.getBytes("UTF-8");
        String statusText = getStatusText(statusCode);

        String responseHeader = "HTTP/1.1 " + statusCode + " " + statusText + "\r\n" +
                "Content-Type: " + contentType + "; charset=UTF-8\r\n" +
                "Content-Length: " + bodyBytes.length + "\r\n" +
                "Connection: close\r\n" +
                "\r\n";

        outputStream.write(responseHeader.getBytes("UTF-8"));
        outputStream.write(bodyBytes);
        outputStream.flush();
    }

    /**
     * Sends a binary HTTP response to the client (used for static files like images).
     *
     * @param outputStream the output stream to write to
     * @param statusCode   the HTTP status code
     * @param contentType  the MIME content type
     * @param body         the response body as a byte array
     * @throws IOException if an I/O error occurs
     */
    private void sendBinaryResponse(OutputStream outputStream, int statusCode,
                                     String contentType, byte[] body) throws IOException {
        String statusText = getStatusText(statusCode);

        String responseHeader = "HTTP/1.1 " + statusCode + " " + statusText + "\r\n" +
                "Content-Type: " + contentType + "\r\n" +
                "Content-Length: " + body.length + "\r\n" +
                "Connection: close\r\n" +
                "\r\n";

        outputStream.write(responseHeader.getBytes("UTF-8"));
        outputStream.write(body);
        outputStream.flush();
    }

    /**
     * Sends an error HTTP response to the client.
     *
     * @param outputStream the output stream to write to
     * @param statusCode   the HTTP error status code
     * @param errorMessage the error message to include in the response body
     * @throws IOException if an I/O error occurs
     */
    private void sendErrorResponse(OutputStream outputStream, int statusCode,
                                    String errorMessage) throws IOException {
        String htmlBody = "<!DOCTYPE html><html><head><title>Error " + statusCode + "</title>"
                + "<style>body{font-family:Arial,sans-serif;text-align:center;padding:50px;}"
                + "h1{color:#e74c3c;}p{color:#555;}</style></head>"
                + "<body><h1>Error " + statusCode + "</h1>"
                + "<p>" + errorMessage + "</p></body></html>";

        sendTextResponse(outputStream, statusCode, "text/html", htmlBody);
    }

    /**
     * Returns the standard HTTP status text for a given status code.
     *
     * @param statusCode the HTTP status code
     * @return the corresponding status text
     */
    private String getStatusText(int statusCode) {
        switch (statusCode) {
            case 200: return "OK";
            case 201: return "Created";
            case 204: return "No Content";
            case 301: return "Moved Permanently";
            case 302: return "Found";
            case 400: return "Bad Request";
            case 403: return "Forbidden";
            case 404: return "Not Found";
            case 405: return "Method Not Allowed";
            case 500: return "Internal Server Error";
            default: return "Unknown";
        }
    }
}
