package ec.arem.service;

import java.io.*;
import java.net.URL;
import java.nio.file.*;
import java.util.HashMap;
import java.util.Map;


public class StaticFileService {

    private String staticFilesDirectory;
    private static final Map<String, String> MIME_TYPES = new HashMap<>();

    static {
        MIME_TYPES.put("html", "text/html");
        MIME_TYPES.put("htm", "text/html");
        MIME_TYPES.put("css", "text/css");
        MIME_TYPES.put("js", "application/javascript");
        MIME_TYPES.put("json", "application/json");
        MIME_TYPES.put("png", "image/png");
        MIME_TYPES.put("jpg", "image/jpeg");
        MIME_TYPES.put("jpeg", "image/jpeg");
        MIME_TYPES.put("gif", "image/gif");
        MIME_TYPES.put("svg", "image/svg+xml");
        MIME_TYPES.put("ico", "image/x-icon");
        MIME_TYPES.put("txt", "text/plain");
        MIME_TYPES.put("xml", "application/xml");
    }

    /**
     * Constructs a new StaticFileService with a default static files directory.
     */
    public StaticFileService() {
        this.staticFilesDirectory = "/webroot";
    }

    /**
     * Sets the root directory for serving static files.
     * <p>
     * The directory path is relative to the classpath. For example, setting
     * the directory to "/webroot" will cause the service to look for files
     * under {@code target/classes/webroot/} when running from Maven.
     * </p>
     *
     * @param directory the classpath-relative directory path (e.g., "/webroot")
     */
    public void setStaticFilesDirectory(String directory) {
        this.staticFilesDirectory = directory;
        System.out.println("[StaticFileService] Static files directory set to: " + directory);
    }

    /**
     * Returns the currently configured static files directory.
     *
     * @return the static files directory path
     */
    public String getStaticFilesDirectory() {
        return staticFilesDirectory;
    }

    /**
     * Reads the content of a static file as a byte array.
     * <p>
     * The file is resolved relative to the configured static files directory
     * within the classpath. For example, if the directory is "/webroot" and
     * the requested path is "/index.html", the service will look for the
     * resource at "/webroot/index.html" on the classpath.
     * </p>
     *
     * @param requestPath the path of the requested file (e.g., "/index.html")
     * @return the file content as a byte array, or {@code null} if the file is not found
     */
    public byte[] readStaticFile(String requestPath) {
        String resourcePath = staticFilesDirectory + requestPath;

        // First, try to find the file on the classpath
        InputStream inputStream = getClass().getResourceAsStream(resourcePath);

        if (inputStream == null) {
            // Try looking in the public subdirectory
            resourcePath = staticFilesDirectory + "/public" + requestPath;
            inputStream = getClass().getResourceAsStream(resourcePath);
        }

        if (inputStream == null) {
            // Try looking in the file system under target/classes
            try {
                Path filePath = Paths.get("target/classes" + staticFilesDirectory + requestPath);
                if (Files.exists(filePath) && !Files.isDirectory(filePath)) {
                    return Files.readAllBytes(filePath);
                }
                // Also try the public subdirectory on the file system
                filePath = Paths.get("target/classes" + staticFilesDirectory + "/public" + requestPath);
                if (Files.exists(filePath) && !Files.isDirectory(filePath)) {
                    return Files.readAllBytes(filePath);
                }
            } catch (IOException e) {
                System.err.println("[StaticFileService] Error reading file from filesystem: " + e.getMessage());
            }
            return null;
        }

        try (InputStream is = inputStream) {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] chunk = new byte[4096];
            int bytesRead;
            while ((bytesRead = is.read(chunk)) != -1) {
                buffer.write(chunk, 0, bytesRead);
            }
            return buffer.toByteArray();
        } catch (IOException e) {
            System.err.println("[StaticFileService] Error reading static file: " + resourcePath);
            return null;
        }
    }

    /**
     * Determines the MIME content type for a given file path based on its extension.
     *
     * @param filePath the path of the file
     * @return the MIME content type string, or "application/octet-stream" if unknown
     */
    public String getContentType(String filePath) {
        int dotIndex = filePath.lastIndexOf('.');
        if (dotIndex >= 0 && dotIndex < filePath.length() - 1) {
            String extension = filePath.substring(dotIndex + 1).toLowerCase();
            return MIME_TYPES.getOrDefault(extension, "application/octet-stream");
        }
        return "application/octet-stream";
    }

    /**
     * Checks whether a static file exists at the given request path.
     *
     * @param requestPath the path of the requested file
     * @return {@code true} if the file exists, {@code false} otherwise
     */
    public boolean fileExists(String requestPath) {
        return readStaticFile(requestPath) != null;
    }
}
