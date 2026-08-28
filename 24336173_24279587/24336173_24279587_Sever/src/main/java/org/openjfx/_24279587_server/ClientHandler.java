/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.openjfx._24279587_server;

import java.io.*;
import java.net.Socket;

public class ClientHandler extends Thread {
    private Socket socket;
    private ScheduleManager manager;

    public ClientHandler(Socket socket, ScheduleManager manager) {
        this.socket = socket;
        this.manager = manager;
    }

    @Override
    public void run() {
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            String message;

            while ((message = in.readLine()) != null) {
                System.out.println("Received from " + Thread.currentThread().getName() + ": " + message);

                if (message.equalsIgnoreCase("STOP")) {
                    out.println("TERMINATE");
                    break;
                }

                try {
                    String response = manager.processRequest(message);
                    out.println(response);
                } catch (IncorrectActionException e) {
                    out.println("EXCEPTION: " + e.getMessage());
                } catch (Exception e) {
                    out.println("ERROR: " + e.getMessage());
                }
            }

            socket.close();

        } catch (IOException e) {
            System.out.println("Client handler error: " + e.getMessage());
        }
    }
}