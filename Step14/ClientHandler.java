
import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

/**
 * Handles a client connection using a worker thread
 * from a thread pool.
 *
 * TP 5 - Step 12.
 */
public class ClientHandler implements Runnable {

    private final Socket clientSocket;
    private final int clientId;

    /**
     * Creates a handler for a client connection.
     *
     * @param clientSocket the client socket
     * @param clientId the unique client identifier
     */
    public ClientHandler(Socket clientSocket, int clientId) {
        this.clientSocket = clientSocket;
        this.clientId = clientId;
    }

    /**
     * Handles the client connection and echoes received messages.
     */
    @Override
    public void run() {

        ThreadPoolTCPServer.activeClients.incrementAndGet();

        String clientAddress =
                clientSocket.getInetAddress().getHostAddress();

        System.out.println(LocalDateTime.now()
                + " - Client " + clientId
                + " connected: " + clientAddress);

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        clientSocket.getInputStream(),
                        StandardCharsets.UTF_8));
             PrintWriter writer = new PrintWriter(
                     clientSocket.getOutputStream(),
                     true,
                     StandardCharsets.UTF_8)) {

            writer.println("Welcome! Your client ID is " + clientId);

            String message;

            while ((message = reader.readLine()) != null) {

                if (message.equalsIgnoreCase("quit")) {
                    break;
                }

                ThreadPoolTCPServer.totalMessages.incrementAndGet();

                String response = clientAddress + " > " + message;

                System.out.println("Client " + clientId
                        + ": " + response);

                writer.println(response);
            }

        } catch (IOException e) {
            System.err.println("Client " + clientId
                    + " error: " + e.getMessage());
        } finally {
            cleanup();
        }
    }

    /**
     * Closes the client socket and updates the shared counters.
     */
    private void cleanup() {

        try {
            clientSocket.close();
        } catch (IOException e) {
            System.err.println("Socket closing error: "
                    + e.getMessage());
        }

        ThreadPoolTCPServer.activeClients.decrementAndGet();

        System.out.println(LocalDateTime.now()
                + " - Client " + clientId + " disconnected.");

        System.out.println("activeClients = "
                + ThreadPoolTCPServer.activeClients.get());

        System.out.println("totalMessages = "
                + ThreadPoolTCPServer.totalMessages.get());
    }
}
