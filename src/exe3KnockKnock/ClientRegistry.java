package exe3KnockKnock;

import java.util.ArrayList;
import java.util.List;
import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ClientRegistry {
    private final List<Client> clientState = new ArrayList<>();
    private final List<String> reservedNames = new ArrayList<>();

    public synchronized boolean reserveName(String name) {
        if (clientState.contains(new Client(name))
                || reservedNames.contains(name)) {
            return false;
        }
        reservedNames.add(name);
        return true;
    }

    public synchronized void releaseName(String name) {
        reservedNames.remove(name);
    }

    public synchronized void register(Client client) {
        String name = client.getUsername();
        if (!reservedNames.contains(name)
                || clientState.contains(client)) {
            throw new IllegalStateException("Name is not reserved or exists.");
        }
        clientState.add(client);
        reservedNames.remove(name);
        if (clientState.size() % 3 == 0) {
            try {
                saveBackup();
            } catch (IOException e) {
                System.err.println("Backup failed: " + e.getMessage());
            }
        }
    }

    public synchronized Client authenticate(String name, String password) {
        int index = clientState.indexOf(new Client(name));
        if (index == -1) return null;
        Client client = clientState.get(index);
        if (!client.getPassword().equals(password)) return null;
        return client;
    }

    public synchronized String describe(Client client) {
        return "Welcome back, " + client.getUsername()
                + ". Last time you defined yourself as " + client.getStatus()
                + " for " + client.getYears() + " years.";
    }

    public synchronized boolean changeUsername(Client client, String name) {
        if (client.getUsername().equals(name)) return true;
        if (clientState.contains(new Client(name))
                || reservedNames.contains(name)) return false;
        client.setUsername(name);
        return true;
    }

    public synchronized void changePassword(Client client, String password) {
        client.setPassword(password);
    }

    public synchronized void changeYears(Client client, int years) {
        client.setYears(years);
    }

    private void saveBackup() throws IOException {
        Path folder = Paths.get("backups");
        Files.createDirectories(folder);
        String date = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS"));
        Path file = Files.createTempFile(folder, "backup_" + date + "_", ".csv");

        try (BufferedWriter writer = Files.newBufferedWriter(file)) {
            writer.write("username,password,status,years");
            writer.newLine();
            for (Client client : clientState) {
                writer.write(client.getUsername() + "," + client.getPassword()
                        + "," + client.getStatus() + "," + client.getYears());
                writer.newLine();
            }
        } catch (IOException e) {
            Files.deleteIfExists(file);
            throw e;
        }
        System.out.println("Backup created: " + file);
    }
}
