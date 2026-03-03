package ec.arem;

import static ec.arem.WebFramework.*;


public class WebFrameworkApp {

    /**
     * Main entry point for the example web application.
     * <p>
     * This method configures the static files directory, registers two GET
     * REST services using lambda expressions, and starts the web server on
     * port 8080. The REST services are published with the "/App" prefix.
     * </p>
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        // Configure the directory for static files (HTML, CSS, JS, images)
        staticfiles("/webroot");

        // Register a GET endpoint that greets the user by name
        // Example: http://localhost:8080/App/hello?name=Pedro -> "Hello Pedro"
        get("/hello", (req, resp) -> "Hello " + req.getValues("name"));

        // Register a GET endpoint that returns the value of Pi
        // Example: http://localhost:8080/App/pi -> "3.141592653589793"
        get("/pi", (req, resp) -> {
            return String.valueOf(Math.PI);
        });

        // Start the web server on port 8080
        start();
    }
}
