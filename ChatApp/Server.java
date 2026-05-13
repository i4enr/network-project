import java.io.*;
import java.net.*;
import java.util.*;

public class Server {

    private static final int PORT = 20400;
    private static final Vector<ClientHandler> clients = new Vector<>();

    public static void main(String[] args) {

        System.out.println("Server starting...");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            System.out.println("Server running on port " + PORT);

            while (true) {
                Socket socket = serverSocket.accept();
                ClientHandler client = new ClientHandler(socket);
                clients.add(client);
                client.start();
            }

        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }

    public static void broadcast(String message, ClientHandler sender) {
        synchronized (clients) {
            for (ClientHandler client : clients) {
                if (client != sender) {
                    client.sendMessage(message);
                }
            }
        }
    }

    public static String getOnlineUsers() {
        StringBuilder sb = new StringBuilder("Online Users: ");
        synchronized (clients) {
            for (ClientHandler c : clients) {
                sb.append(c.getClientName()).append(", ");
            }
        }
        return sb.toString();
    }

    public static ClientHandler findClientByName(String name) {
        synchronized (clients) {
            for (ClientHandler c : clients) {
                if (c.getClientName().equalsIgnoreCase(name)) {
                    return c;
                }
            }
        }
        return null;
    }

    public static void removeClient(ClientHandler c) {
        synchronized (clients) {
            clients.remove(c);
        }
    }
}