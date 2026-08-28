import java.io.*;
import java.net.*;

public class LectureServer {
    public static void main(String[] args) {
        final int PORT = 5000;
        ScheduleManager manager = new ScheduleManager();

        System.out.println("Server is running on port " + PORT + "...");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            Socket socket = serverSocket.accept();
            System.out.println("Client connected: " + socket.getInetAddress());

            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

            String clientMessage;

            while ((clientMessage = in.readLine()) != null) {
                System.out.println("Received from client: " + clientMessage);

                if (clientMessage.equalsIgnoreCase("STOP")) {
                    out.println("TERMINATE");
                    System.out.println("Connection terminated.");
                    break;
                }

                try {
                    String response = manager.processRequest(clientMessage);
                    out.println(response);
                } catch (IncorrectActionException e) {
                    out.println("EXCEPTION: " + e.getMessage());
                } catch (Exception e) {
                    out.println("ERROR: " + e.getMessage());
                }
            }

            socket.close();

        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }
}
