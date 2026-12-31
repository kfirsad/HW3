package exe3KnockKnock;

import java.io.*;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final Protocol protocol;
    private final String label;

    public ClientHandler(Socket socket, int port, Protocol protocol) {
        this.socket = socket;
        this.protocol = protocol;
        label = "[" + port + " / " + socket.getPort() + "] ";
    }

    private void send(PrintWriter out, String message) {
        out.println(message);
        System.out.println(label + "Server: " + message);
    }

    @Override
    public void run() {
        System.out.println(label + "Connected");
        try (Socket connection = socket;
             PrintWriter out = new PrintWriter(
                     connection.getOutputStream(), true);
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(connection.getInputStream()))) {

            send(out, protocol.processInput(null));
            while (!protocol.isFinished()) {
                String input = in.readLine();
                if (input == null) break;
                System.out.println(label + "Client: " + input);
                if (protocol instanceof KnockKnockProtocol
                        && input.equals("q")) {
                    send(out, "Bye.");
                    break;
                }
                send(out, protocol.processInput(input));
            }
        } catch (IOException e) {
            System.err.println(label + e.getMessage());
        } finally {
            protocol.close();
            System.out.println(label + "Disconnected");
        }
    }
}
