package exe3KnockKnock;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class PortListener implements Runnable {
    private final ServerSocket server;
    private final int port;
    private final ClientRegistry registry;

    public PortListener(ServerSocket server, int port, ClientRegistry registry) {
        this.server = server;
        this.port = port;
        this.registry = registry;
    }

    @Override
    public void run() {
        System.out.println("Listening on port " + port);
        while (true) {
            try {
                Socket socket = server.accept();
                Protocol protocol;
                if (port == KnockKnockServer.JOKES_PORT) {
                    protocol = new KnockKnockProtocol();
                } else {
                    protocol = new RuppinRegistrationProtocol(registry);
                }
                new Thread(new ClientHandler(socket, port, protocol)).start();
            } catch (IOException e) {
                System.err.println("Accept failed on port " + port + ": "
                        + e.getMessage());
                if (server.isClosed()) break;
            }
        }
    }
}
