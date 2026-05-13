import java.io.*;
import java.net.*;

public class ClientHandler extends Thread {

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private String name;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    public String getClientName() {
        return name;
    }

    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            out.println("Enter your name:");
            name = in.readLine();

            Server.broadcast(name + " joined the chat", this);

            String msg;

            while ((msg = in.readLine()) != null) {


                if (msg.equalsIgnoreCase("/help")) {
                    sendMessage("Commands:");
                    sendMessage("/users");
                    sendMessage("/name newName");
                    sendMessage("@username message");
                    continue;
                }


                if (msg.equalsIgnoreCase("/users")) {
                    sendMessage(Server.getOnlineUsers());
                    continue;
                }


                if (msg.startsWith("/name ")) {
                    String newName = msg.substring(6).trim();
                    String old = name;
                    name = newName;
                    sendMessage("Name changed to " + name);
                    Server.broadcast(old + " is now " + name, this);
                    continue;
                }


                if (msg.startsWith("@")) {
                    int space = msg.indexOf(" ");
                    if (space != -1) {
                        String targetName = msg.substring(1, space);
                        String privateMsg = msg.substring(space + 1);

                        ClientHandler target = Server.findClientByName(targetName);

                        if (target != null) {
                            target.sendMessage("[PRIVATE] " + name + ": " + privateMsg);
                            sendMessage("[PRIVATE to " + targetName + "]: " + privateMsg);
                        } else {
                            sendMessage("User not found");
                        }
                    }
                    continue;
                }


                Server.broadcast("[" + name + "]: " + msg, this);
            }

        } catch (IOException e) {
            System.out.println(name + " disconnected");
        } finally {
            Server.removeClient(this);
            Server.broadcast(name + " left the chat", this);
            closeConnection();
        }
    }

    private void closeConnection() {
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
        } catch (IOException ignored) {}
    }

    public void sendMessage(String msg) {
        out.println(msg);
    }
}