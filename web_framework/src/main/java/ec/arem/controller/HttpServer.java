package ec.arem.controller;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;


public class HttpServer {

    private static final int DEFAULT_PORT = 8080;
    private final int port;
    private final RequestDispatcher requestDispatcher;
    private volatile boolean running;
    private ServerSocket serverSocket;

    /**
     * Constructs a new HttpServer with the specified port and request dispatcher.
     *
     * @param port              the port number to listen on
     * @param requestDispatcher the dispatcher that handles incoming requests
     */
    public HttpServer(int port, RequestDispatcher requestDispatcher) {
        this.port = port;
        this.requestDispatcher = requestDispatcher;
        this.running = false;
    }

    /**
     * Constructs a new HttpServer on the default port (8080) with the specified dispatcher.
     *
     * @param requestDispatcher the dispatcher that handles incoming requests
     */
    public HttpServer(RequestDispatcher requestDispatcher) {
        this(DEFAULT_PORT, requestDispatcher);
    }

    /**
     * Starts the HTTP server and begins accepting client connections.
     * <p>
     * The server enters a blocking loop, accepting new TCP connections and
     * delegating each one to the request dispatcher. This method blocks the
     * calling thread until the server is stopped via {@link #stop()}.
     * </p>
     *
     * @throws IOException if an I/O error occurs when opening the server socket
     */
    public void start() throws IOException {
        serverSocket = new ServerSocket(port);
        running = true;

        System.out.println("========================================");
        System.out.println("  Web Framework Server Started");
        System.out.println("  Listening on port: " + port);
        System.out.println("  URL: http://localhost:" + port);
        System.out.println("========================================");

        while (running) {
            try {
                Socket clientSocket = serverSocket.accept();
                // Handle each request in a new thread for concurrent processing
                Thread requestThread = new Thread(() -> {
                    try {
                        requestDispatcher.dispatch(clientSocket);
                    } catch (Exception e) {
                        System.err.println("[HttpServer] Error dispatching request: " + e.getMessage());
                    }
                });
                requestThread.setDaemon(true);
                requestThread.start();
            } catch (IOException e) {
                if (running) {
                    System.err.println("[HttpServer] Error accepting connection: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Stops the HTTP server and closes the server socket.
     */
    public void stop() {
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            System.err.println("[HttpServer] Error closing server socket: " + e.getMessage());
        }
        System.out.println("[HttpServer] Server stopped.");
    }

    /**
     * Returns the port on which this server is listening.
     *
     * @return the server port number
     */
    public int getPort() {
        return port;
    }

    /**
     * Returns whether the server is currently running.
     *
     * @return {@code true} if the server is running, {@code false} otherwise
     */
    public boolean isRunning() {
        return running;
    }
}
