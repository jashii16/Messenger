package messenger.client;

import messenger.server.ServerListener;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class ChatClient {
    public static void main(String[] args) {
        String host = "localhost";
        int port = 5000;

        try (Socket socket = new Socket(host, port);
             BufferedReader serverIn = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter serverOut = new PrintWriter(
                     new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
             BufferedReader consoleIn = new BufferedReader(
                     new InputStreamReader(System.in, StandardCharsets.UTF_8))) {

            Thread listenerThread = new Thread(new ServerListener(serverIn));
            listenerThread.setDaemon(true);
            listenerThread.start();

            String line;
            while ((line = consoleIn.readLine()) != null) {
                serverOut.println(line);
                if ("QUIT".equalsIgnoreCase(line.trim())) {
                    break;
                }
            }
        } catch (IOException e) {
            System.out.println("Cannot connect to localhost:5000. Is the server running?");
        }
    }
}