
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Load test client (TP 5, Step 15).
 * <p>
 * Starts multiple concurrent clients to evaluate and compare
 * the performance of different TCP server architectures.
 */
public class LoadTestClient implements Runnable {

    /** Server hostname. */
    private final String host;

    /** Server port. */
    private final int port;

    /** Number of messages sent by each client. */
    private final int messageCount;

    /**
     * Creates a load test client.
     *
     * @param host server hostname
     * @param port server port
     * @param messageCount number of messages to send
     */
    public LoadTestClient(String host, int port, int messageCount) {
        this.host = host;
        this.port = port;
        this.messageCount = messageCount;
    }

    /**
     * Connects to the server, sends messages, reads their
     * echoes and closes the connection.
     */
    @Override
    public void run() {

        try (Socket socket = new Socket(host, port);

             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(
                             socket.getInputStream(),
                             StandardCharsets.UTF_8));

             PrintWriter writer = new PrintWriter(
                     socket.getOutputStream(),
                     true,
                     StandardCharsets.UTF_8)) {

            // Read the welcome message.
            if (reader.readLine() == null) {
                throw new IOException("Missing welcome message");
            }

            // Send messages and read their echoes.
            for (int i = 0; i < messageCount; i++) {

                writer.println("Message " + i);

                if (reader.readLine() == null) {
                    throw new IOException("Connection closed unexpectedly");
                }
            }

        } catch (IOException e) {
            System.err.println(Thread.currentThread().getName()
                    + " error: " + e.getMessage());
        }
    }

    /**
     * Starts the load test and waits for all clients to finish.
     *
     * @param args command-line arguments: host, port,
     *             number of clients and messages per client
     * @throws InterruptedException if the main thread is interrupted
     */
    public static void main(String[] args)
            throws InterruptedException {

        String host = args.length >= 1 ? args[0] : "localhost";
        int port = args.length >= 2 ? Integer.parseInt(args[1]) : 8080;

        int N = args.length >= 3 ? Integer.parseInt(args[2]) : 200;
        int M = args.length >= 4 ? Integer.parseInt(args[3]) : 1000;

        Thread[] threads = new Thread[N];

        System.out.println("Starting load test...");
        System.out.println("Number of clients: " + N);
        System.out.println("Messages per client: " + M);

        long startTime = System.currentTimeMillis();

        // Create and start all client threads.
        for (int i = 0; i < N; i++) {

            threads[i] = new Thread(
                    new LoadTestClient(host, port, M));

            threads[i].start();
        }

        // Wait for all client threads to finish.
        for (int i = 0; i < N; i++) {
            threads[i].join();
        }

        long endTime = System.currentTimeMillis();

        System.out.println("Load test finished.");
        System.out.println("Expected total messages: " + (N * M));
        System.out.println("Duration: "
                + (endTime - startTime) + " ms");
    }
}
