
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * TCP server using a fixed thread pool with graceful shutdown.
 * TP 5, Step 15.
 * <p>
 * Handles multiple clients concurrently using a fixed thread pool
 * of 10 worker threads.
 * Maintains thread-safe counters for active clients and processed
 * messages, and displays thread and memory statistics.
 * The server can be stopped gracefully by typing "stop" in the console.
 */
public class ThreadPoolTCPServer {

    /** Default TCP port. */
    public static final int DEFAULT_PORT = 8080;

    /** Number of worker threads in the pool. */
    private static final int POOL_SIZE = 10;

    /** Number of clients currently being handled. */
    public static final AtomicInteger activeClients =
            new AtomicInteger(0);

    /** Total number of messages processed by the server. */
    public static final AtomicInteger totalMessages =
            new AtomicInteger(0);

    /** TCP port of the server. */
    private final int port;

    /** Identifier assigned to the next client. */
    private int nextClientId = 0;

    /**
     * Creates a server listening on the given port.
     *
     * @param port the TCP port
     */
    public ThreadPoolTCPServer(int port) {
        this.port = port;
    }

    /**
     * Creates a server using the default port.
     */
    public ThreadPoolTCPServer() {
        this(DEFAULT_PORT);
    }

    /**
     * Starts the server and handles graceful shutdown.
     * <p>
     * Incoming client connections are submitted to a fixed thread pool.
     * Thread and memory statistics are displayed after each connection.
     * A separate console thread listens for the stop command.
     * When shutdown is requested, the server stops accepting new
     * connections and waits for submitted client tasks to finish.
     */
    public void launch() {

        ExecutorService threadPool =
                Executors.newFixedThreadPool(POOL_SIZE);

        try (ServerSocket serverSocket = new ServerSocket(port, 500)) {

            System.out.println("Thread pool server started on port " + port);
            System.out.println("Thread pool size: " + POOL_SIZE);
            System.out.println("Type stop to shut down the server.");

            // Separate thread listening for the stop command.
            Thread consoleThread = new Thread(() -> {

                BufferedReader console = new BufferedReader(
                        new InputStreamReader(System.in));

                try {
                    String command;

                    while ((command = console.readLine()) != null) {

                        if ("stop".equalsIgnoreCase(command.trim())) {

                            System.out.println("Shutdown requested.");

                            // Stop accepting new connections.
                            serverSocket.close();
                            break;
                        }
                    }

                } catch (IOException e) {
                    System.err.println("Console error: "
                            + e.getMessage());
                }

            }, "ConsoleThread");

            consoleThread.setDaemon(true);
            consoleThread.start();

            // Accept and submit client connections.
            while (!serverSocket.isClosed()) {

                try {
                    Socket clientSocket = serverSocket.accept();

                    int clientId = ++nextClientId;

                    System.out.println("Client " + clientId
                            + " accepted.");

                    threadPool.execute(
                            new ClientHandler(clientSocket, clientId));

                    // Display thread and memory statistics.
                    printThreadStats();

                } catch (IOException e) {

                    // Closing the server socket interrupts accept().
                    if (!serverSocket.isClosed()) {
                        throw e;
                    }
                }
            }

        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());

        } finally {

            System.out.println("Server no longer accepts connections.");

            // Stop accepting new tasks.
            threadPool.shutdown();

            System.out.println("Waiting for clients to finish...");

            try {

                // Wait for all submitted client tasks to finish.
                while (!threadPool.awaitTermination(
                        1, TimeUnit.SECONDS)) {
                    // Continue waiting.
                }

                System.out.println("Server stopped gracefully.");

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();

                System.err.println("Shutdown wait interrupted.");
            }
        }
    }

    /**
     * Displays the estimated number of active threads
     * and the amount of Java heap memory used.
     */
    public static void printThreadStats() {

        Runtime runtime = Runtime.getRuntime();

        System.out.println("=== Thread statistics ===");

        System.out.println("Active threads: "
                + Thread.activeCount());

        System.out.println("Memory used: "
                + (runtime.totalMemory() - runtime.freeMemory()) / 1024
                + " KB");
    }

    /**
     * Returns a description of the server.
     *
     * @return the server port and thread pool size
     */
    @Override
    public String toString() {
        return "ThreadPoolTCPServer[port=" + port
                + ", poolSize=" + POOL_SIZE + "]";
    }

    /**
     * Starts the thread pool server.
     *
     * @param args optional TCP port
     */
    public static void main(String[] args) {

        ThreadPoolTCPServer server = (args.length >= 1)
                ? new ThreadPoolTCPServer(Integer.parseInt(args[0]))
                : new ThreadPoolTCPServer();

        server.launch();
    }
}
