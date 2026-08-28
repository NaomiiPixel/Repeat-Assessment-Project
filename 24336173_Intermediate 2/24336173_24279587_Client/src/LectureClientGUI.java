import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;

public class LectureClientGUI extends JFrame {
    private JComboBox<String> actionBox;
    private JTextField dayField;
    private JTextField timeField;
    private JTextField roomField;
    private JTextField moduleField;
    private JTextArea responseArea;
    private JButton sendButton;
    private JButton stopButton;

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    public LectureClientGUI() {
        setTitle("Lecture Scheduler Client");
        setSize(600, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel inputPanel = new JPanel(new GridLayout(6, 2, 5, 5));

        actionBox = new JComboBox<>(new String[]{"ADD", "REMOVE", "DISPLAY", "OTHER"});
        dayField = new JTextField();
        timeField = new JTextField();
        roomField = new JTextField();
        moduleField = new JTextField();

        inputPanel.add(new JLabel("Action:"));
        inputPanel.add(actionBox);

        inputPanel.add(new JLabel("Day:"));
        inputPanel.add(dayField);

        inputPanel.add(new JLabel("Time:"));
        inputPanel.add(timeField);

        inputPanel.add(new JLabel("Room:"));
        inputPanel.add(roomField);

        inputPanel.add(new JLabel("Module:"));
        inputPanel.add(moduleField);

        sendButton = new JButton("Send");
        stopButton = new JButton("STOP");

        inputPanel.add(sendButton);
        inputPanel.add(stopButton);

        add(inputPanel, BorderLayout.NORTH);

        responseArea = new JTextArea();
        responseArea.setEditable(false);
        add(new JScrollPane(responseArea), BorderLayout.CENTER);

        connectToServer();

        sendButton.addActionListener(e -> sendRequest());
        stopButton.addActionListener(e -> stopConnection());

        setVisible(true);
    }

    private void connectToServer() {
        try {
            socket = new Socket("localhost", 5000);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
            responseArea.append("Connected to server.\n");
        } catch (IOException e) {
            responseArea.append("Could not connect to server: " + e.getMessage() + "\n");
        }
    }

    private void sendRequest() {
        try {
            String action = actionBox.getSelectedItem().toString();

            String message;
            if (action.equals("DISPLAY")) {
                message = "DISPLAY";
            } else if (action.equals("OTHER")) {
                message = "HELLO";
            } else {
                String day = dayField.getText().trim();
                String time = timeField.getText().trim();
                String room = roomField.getText().trim();
                String module = moduleField.getText().trim();

                if (day.isEmpty() || time.isEmpty() || room.isEmpty() || module.isEmpty()) {
                    responseArea.append("Please fill in all fields for ADD/REMOVE.\n");
                    return;
                }

                message = action + "|" + day + "|" + time + "|" + room + "|" + module;
            }

            responseArea.append("Sending: " + message + "\n");
            System.out.println("CLIENT SENT: " + message);

            out.println(message);
            out.flush();

            String response = in.readLine();
            System.out.println("CLIENT RECEIVED: " + response);
            responseArea.append("Server: " + response + "\n\n");

        } catch (IOException e) {
            e.printStackTrace();
            responseArea.append("Communication error: " + e.getMessage() + "\n");
        }
    }

    private void stopConnection() {
        try {
            out.println("STOP");
            String response = in.readLine();
            responseArea.append("Server: " + response + "\n");
            socket.close();
            responseArea.append("Disconnected from server.\n");
        } catch (IOException e) {
            responseArea.append("Error while stopping: " + e.getMessage() + "\n");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LectureClientGUI::new);
    }
}
