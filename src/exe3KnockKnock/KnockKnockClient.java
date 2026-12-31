package exe3KnockKnock;

import java.io.*;
import java.net.Socket;

public class KnockKnockClient {
    public static void main(String[] args) throws IOException {
        BufferedReader keyboard = new BufferedReader(
                new InputStreamReader(System.in));
        int port;
        if (args.length > 0) {
            port = Integer.parseInt(args[0]);
        } else {
            System.out.println("Choose port: 4444 (jokes), 4445 (registration)");
            port = Integer.parseInt(keyboard.readLine());
        }
        if (port != 4444 && port != 4445) {
            System.out.println("Invalid port.");
            return;
        }

        Socket socket;
        try {
            socket = new Socket("127.0.0.1", port);
        } catch (IOException e) {
            System.err.println("Couldn't connect to the server on port " + port
                    + ". Run KnockKnockServer first.");
            return;
        }

        try (PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream()))) {

            String fromServer;
            while ((fromServer = in.readLine()) != null) {
                System.out.println("Server: " + fromServer);
                if (isFinalMessage(fromServer)) break;

                String fromUser = keyboard.readLine();
                if (fromUser == null) break;
                System.out.println("Client: " + fromUser);
                out.println(fromUser);
            }
        } finally {
            socket.close();
        }
    }

    private static boolean isFinalMessage(String message) {
        return message.equals("Bye.")
                || message.equals("Registration complete.")
                || message.equals("Thanks. Your information has been updated.")
                || message.equals("Years of study updated successfully. "
                        + "Thanks. Your information has been updated.");
    }
}
