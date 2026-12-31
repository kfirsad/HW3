package exe3KnockKnock;

import java.io.IOException;
import java.net.ServerSocket;

public class KnockKnockServer {
    public static final int JOKES_PORT = 4444;
    public static final int REGISTRATION_PORT = 4445;

    public static void main(String[] args) {
        ClientRegistry registry = new ClientRegistry();

        try (ServerSocket jokes = new ServerSocket(JOKES_PORT);
             ServerSocket registration = new ServerSocket(REGISTRATION_PORT)) {

            Thread jokesListener = new Thread(
                    new PortListener(jokes, JOKES_PORT, registry));
            Thread registrationListener = new Thread(
                    new PortListener(registration, REGISTRATION_PORT, registry));
            jokesListener.start();
            registrationListener.start();

            jokesListener.join();
            registrationListener.join();
        } catch (IOException e) {
            System.err.println("Could not listen on ports " + JOKES_PORT
                    + ", " + REGISTRATION_PORT + ": " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
