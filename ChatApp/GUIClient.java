import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.*;
import java.net.*;

public class GUIClient {

    private JFrame frame;
    private JTextArea chatArea;
    private JTextField inputField;
    private JButton sendButton;

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    public GUIClient() {
        createGUI();
        connectToServer();
    }

    private void createGUI() {

        // 🖥️ Frame
        frame = new JFrame("Real-Time Chat 💬");
        frame.setSize(450, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        // 🌑 Background
        Color bgColor = new Color(30, 30, 30);
        Color panelColor = new Color(45, 45, 45);
        Color textColor = Color.WHITE;

        // 💬 Chat Area
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setBackground(bgColor);
        chatArea.setForeground(textColor);
        chatArea.setFont(new Font("Consolas", Font.PLAIN, 15));
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(chatArea);
        scrollPane.setBorder(null);

        // ✍️ Input
        inputField = new JTextField();
        inputField.setBackground(panelColor);
        inputField.setForeground(textColor);
        inputField.setCaretColor(Color.WHITE);
        inputField.setFont(new Font("Arial", Font.PLAIN, 15));
        inputField.setBorder(new EmptyBorder(10, 10, 10, 10));

        // 🚀 Send Button
        sendButton = new JButton("Send");
        sendButton.setFocusPainted(false);
        sendButton.setBackground(new Color(0, 120, 215));
        sendButton.setForeground(Color.WHITE);
        sendButton.setFont(new Font("Arial", Font.BOLD, 14));

        // 🔻 Bottom Panel
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setBackground(bgColor);
        bottomPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        bottomPanel.add(inputField, BorderLayout.CENTER);
        bottomPanel.add(sendButton, BorderLayout.EAST);

        // 🧱 Main Layout
        frame.setLayout(new BorderLayout());
        frame.add(scrollPane, BorderLayout.CENTER);
        frame.add(bottomPanel, BorderLayout.SOUTH);

        // 🎯 Actions
        sendButton.addActionListener(e -> sendMessage());
        inputField.addActionListener(e -> sendMessage());

        frame.setVisible(true);
    }

    private void connectToServer() {

        try {
            socket = new Socket("localhost", 20400);

            in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));

            out = new PrintWriter(socket.getOutputStream(), true);

            // 👤 Username
            String name = JOptionPane.showInputDialog(
                    frame,
                    "Enter your username:");

            out.println(name);

            // 📩 Receive Messages
            new Thread(() -> {
                try {
                    String msg;

                    while ((msg = in.readLine()) != null) {

                        chatArea.append(msg + "\n");

                        // 🔽 Auto Scroll
                        chatArea.setCaretPosition(
                                chatArea.getDocument().getLength());
                    }

                } catch (IOException e) {
                    chatArea.append("Disconnected from server\n");
                }
            }).start();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame,
                    "Connection Failed!");
        }
    }

    private void sendMessage() {

        String msg = inputField.getText().trim();

        if (!msg.isEmpty()) {
            out.println(msg);
            inputField.setText("");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(GUIClient::new);
    }
}