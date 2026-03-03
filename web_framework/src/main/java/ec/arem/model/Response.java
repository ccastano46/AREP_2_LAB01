package ec.arem.model;

import java.util.HashMap;
import java.util.Map;

public class Response {

    private int statusCode;
    private String contentType;
    private String body;
    private final Map<String, String> headers;

    /**
     * Constructs a new Response with default values.
     * Default status code is 200 and default content type is "text/html".
     */
    public Response() {
        this.statusCode = 200;
        this.contentType = "text/html";
        this.body = "";
        this.headers = new HashMap<>();
    }

    /**
     * Returns the HTTP status code of this response.
     *
     * @return the status code
     */
    public int getStatusCode() {
        return statusCode;
    }

    /**
     * Sets the HTTP status code for this response.
     *
     * @param statusCode the HTTP status code to set
     * @return this Response instance for method chaining
     */
    public Response setStatusCode(int statusCode) {
        this.statusCode = statusCode;
        return this;
    }

    /**
     * Returns the content type of this response.
     *
     * @return the content type string
     */
    public String getContentType() {
        return contentType;
    }

    /**
     * Sets the content type for this response.
     *
     * @param contentType the MIME content type (e.g., "text/html", "application/json")
     * @return this Response instance for method chaining
     */
    public Response setContentType(String contentType) {
        this.contentType = contentType;
        return this;
    }

    /**
     * Returns the body content of this response.
     *
     * @return the response body as a string
     */
    public String getBody() {
        return body;
    }

    /**
     * Sets the body content for this response.
     *
     * @param body the response body string
     * @return this Response instance for method chaining
     */
    public Response setBody(String body) {
        this.body = body;
        return this;
    }

    /**
     * Adds a custom header to this response.
     *
     * @param headerName  the name of the header
     * @param headerValue the value of the header
     * @return this Response instance for method chaining
     */
    public Response addHeader(String headerName, String headerValue) {
        this.headers.put(headerName, headerValue);
        return this;
    }

    /**
     * Returns all custom headers set on this response.
     *
     * @return a map of header names to their values
     */
    public Map<String, String> getHeaders() {
        return new HashMap<>(headers);
    }

    /**
     * Returns a string representation of this response.
     *
     * @return a string describing the response status, content type, and body
     */
    @Override
    public String toString() {
        return "Response{" +
                "statusCode=" + statusCode +
                ", contentType='" + contentType + '\'' +
                ", body='" + body + '\'' +
                '}';
    }
}
