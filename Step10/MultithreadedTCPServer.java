import java.util.concurrent.atomic.AtomicInteger;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Multithreaded TCP server (TP 5, Step 5).
 * <p>
 * Accepts incoming TCP connections and creates a dedicated
 * ConnectionThread for each client, allowing multiple clients
 * to communicate with the server concurrently.
 */
public class MultithreadedTCPServer {

    /** Port used when none is given. */
    public static final int DEFAULT_PORT = 8080;

    /** TCP port the server listens on. */
    private final int port;

    /** True while the server is running. */
    private boolean running = false;

    /** Counter used to assign unique client identifiers. */
    private int nextClientId = 0;
    /** Number of currently connected clients. */
    public static final AtomicInteger activeClients =
        new AtomicInteger(0);

    /** Total number of lines received from all clients. */
    public static final AtomicInteger totalMessages =
        new AtomicInteger(0);

    /**
     * Creates a multithreaded TCP server with the specified port.
     *
     * @param port the TCP port to listen on
     */
    public MultithreadedTCPServer(int port) {
        this.port = port;
    }

    /**
     * Creates a multithreaded TCP server using the default port.
     */
    public MultithreadedTCPServer() {
        this(DEFAULT_PORT);
    }

    /**
     * Launches the multithreaded TCP server.
     * <p>
     * Accepts incoming connections in an infinite loop,
     * assigns a unique identifier to each client and starts
     * a dedicated ConnectionThread to handle its communication.
     * Displays the estimated number of active threads
     * after each new connection.
     */
    public void launch() {

        try (ServerSocket serverSocket = new ServerSocket(port)) {

            running = true;

            System.out.println(
                    "Multithreaded server started on port " + port);

            while (true) {

                Socket clientSocket = serverSocket.accept();

                int clientId = ++nextClientId;

                new ConnectionThread(clientSocket, clientId).start();

                System.out.println("Active threads: "
                        + Thread.activeCount());
            }

        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());

        } finally {
            running = false;
        }
    }

    /**
     * Returns a string representation of the server state.
     *
     * @return a string containing the port and running state
     */
    @Override
    public String toString() {
        return "MultithreadedTCPServer[port=" + port
                + ", running=" + running + "]";
    }

    /**
     * Entry point of the multithreaded TCP server.
     * Creates and launches the server using the specified port
     * or the default port if no argument is provided.
     *
     * @param args command-line arguments, optionally containing
     *             the port number
     */
    public static void main(String[] args) {

        MultithreadedTCPServer server = (args.length >= 1)
                ? new MultithreadedTCPServer(Integer.parseInt(args[0]))
                : new MultithreadedTCPServer();

        server.launch();
    }
}
