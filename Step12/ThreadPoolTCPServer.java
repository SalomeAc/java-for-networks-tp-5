
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * TCP server using a fixed thread pool to handle
 * multiple client connections.
 *
 * TP 5 - Step 12.
 */
public class ThreadPoolTCPServer {

    /** Default TCP port. */
    public static final int DEFAULT_PORT = 8080;

    /** Number of worker threads in the pool. */
    public static final int POOL_SIZE = 3;

    /** Number of clients currently being handled. */
    public static final AtomicInteger activeClients =
            new AtomicInteger(0);

    /** Total number of messages received. */
    public static final AtomicInteger totalMessages =
            new AtomicInteger(0);

    /** TCP port the server listens on. */
    private final int port;

    /**
     * Creates a TCP server on the specified port.
     *
     * @param port the TCP port to listen on
     */
    public ThreadPoolTCPServer(int port) {
        this.port = port;
    }

    /**
     * Creates a TCP server on the default port.
     */
    public ThreadPoolTCPServer() {
        this(DEFAULT_PORT);
    }

    /**
     * Starts the server and submits client handlers
     * to a fixed thread pool.
     *
     * @throws IOException if a server socket error occurs
     */
    public void launch() throws IOException {

        ExecutorService executor =
                Executors.newFixedThreadPool(POOL_SIZE);

        int clientId = 0;

        try (ServerSocket serverSocket = new ServerSocket(port)) {

            System.out.println("Thread pool server started on port "
                    + port);

            System.out.println("Thread pool size: " + POOL_SIZE);

            while (true) {

                Socket clientSocket = serverSocket.accept();

                clientId++;

                System.out.println("Client " + clientId
                        + " accepted.");

                executor.execute(
                        new ClientHandler(clientSocket, clientId));
            }

        } finally {
            executor.shutdown();
        }
    }

    /**
     * Starts the server from the command line.
     *
     * @param args optional TCP port number
     */
    public static void main(String[] args) {

        ThreadPoolTCPServer server = (args.length >= 1)
                ? new ThreadPoolTCPServer(Integer.parseInt(args[0]))
                : new ThreadPoolTCPServer();

        try {
            server.launch();
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }
}
