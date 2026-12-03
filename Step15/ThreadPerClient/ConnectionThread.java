
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

/**
 * Connection handler (TP 5, Step 15).
 * <p>
 * Handles communication with a single TCP client
 * in a dedicated thread and displays thread and memory
 * statistics after disconnection.
 */
public class ConnectionThread extends Thread {

    /** Socket associated with the client. */
    private Socket clientSocket;

    /** Unique identifier of the client. */
    private int clientId;

    /** Input stream used to receive client messages. */
    private BufferedReader reader;

    /** Output stream used to send responses. */
    private PrintWriter writer;

    /**
     * Creates a thread to handle a client connection.
     *
     * @param clientSocket the socket associated with the client
     * @param clientId the unique identifier of the client
     */
    public ConnectionThread(Socket clientSocket, int clientId) {
        this.clientSocket = clientSocket;
        this.clientId = clientId;

        setName("ClientHandler-" + clientId);
    }

    /**
     * Handles communication with the client.
     * <p>
     * Logs the connection, sends a welcome message and echoes
     * received messages until the client sends "quit"
     * or closes the connection.
     */
    @Override
    public void run() {

        MultithreadedTCPServer.activeClients.incrementAndGet();

        System.out.println(LocalDateTime.now()
                + " - Client " + clientId
                + " connected: "
                + clientSocket.getInetAddress().getHostAddress());

        try {
            reader = new BufferedReader(
                    new InputStreamReader(
                            clientSocket.getInputStream(),
                            StandardCharsets.UTF_8));

            writer = new PrintWriter(
                    clientSocket.getOutputStream(),
                    true,
                    StandardCharsets.UTF_8);

            writer.println("Welcome! Your client ID is " + clientId);

            String msg;

            while ((msg = reader.readLine()) != null) {

                MultithreadedTCPServer.totalMessages.incrementAndGet();

                if (msg.equals("quit")) {
                    break;
                }

                String response = clientSocket.getInetAddress()
                        .getHostAddress() + " > " + msg;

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
     * Releases the resources associated with the client,
     * updates the active client counter, logs the disconnection
     * and displays thread and memory statistics.
     */
    private void cleanup() {

        if (writer != null) {
            writer.close();
        }

        try {
            if (reader != null) {
                reader.close();
            }
        } catch (IOException e) {
            System.err.println("Input stream closing error: "
                    + e.getMessage());
        }

        try {
            clientSocket.close();
        } catch (IOException e) {
            System.err.println("Socket closing error: "
                    + e.getMessage());
        }

        System.out.println(LocalDateTime.now()
                + " - Client " + clientId + " disconnected.");

        MultithreadedTCPServer.activeClients.decrementAndGet();

        System.out.println("activeClients = "
                + MultithreadedTCPServer.activeClients.get());

        System.out.println("totalMessages = "
                + MultithreadedTCPServer.totalMessages.get());

        // Display thread and memory statistics after disconnection.
        MultithreadedTCPServer.printThreadStats();
    }
}
