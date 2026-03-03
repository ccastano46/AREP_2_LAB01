package ec.arem.service;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;


public class QueryParserService {

    /**
     * Extracts the path component from a full URI string (without query parameters).
     * <p>
     * For example, given the URI "/App/hello?name=Pedro", this method returns "/App/hello".
     * </p>
     *
     * @param uri the full URI string, potentially containing query parameters
     * @return the path component of the URI
     */
    public String extractPath(String uri) {
        if (uri == null) {
            return "/";
        }
        int queryIndex = uri.indexOf('?');
        if (queryIndex >= 0) {
            return uri.substring(0, queryIndex);
        }
        return uri;
    }

    /**
     * Parses the query string from a full URI and returns a map of parameter names to values.
     * <p>
     * For example, given the URI "/App/hello?name=Pedro&city=Quito", this method returns
     * a map containing {"name": "Pedro", "city": "Quito"}. Both parameter names and values
     * are URL-decoded using UTF-8 encoding.
     * </p>
     *
     * @param uri the full URI string containing query parameters
     * @return a map of query parameter names to their decoded values; empty map if no parameters
     */
    public Map<String, String> parseQueryParameters(String uri) {
        Map<String, String> queryParameters = new HashMap<>();

        if (uri == null) {
            return queryParameters;
        }

        int queryIndex = uri.indexOf('?');
        if (queryIndex < 0 || queryIndex >= uri.length() - 1) {
            return queryParameters;
        }

        String queryString = uri.substring(queryIndex + 1);
        String[] parameterPairs = queryString.split("&");

        for (String pair : parameterPairs) {
            String[] keyValue = pair.split("=", 2);
            if (keyValue.length == 2) {
                String decodedKey = decodeUrlComponent(keyValue[0]);
                String decodedValue = decodeUrlComponent(keyValue[1]);
                queryParameters.put(decodedKey, decodedValue);
            } else if (keyValue.length == 1 && !keyValue[0].isEmpty()) {
                String decodedKey = decodeUrlComponent(keyValue[0]);
                queryParameters.put(decodedKey, "");
            }
        }

        return queryParameters;
    }

    /**
     * Decodes a URL-encoded string using UTF-8 encoding.
     *
     * @param component the URL-encoded string to decode
     * @return the decoded string
     */
    private String decodeUrlComponent(String component) {
        try {
            return URLDecoder.decode(component, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException e) {
            return component;
        }
    }
}
