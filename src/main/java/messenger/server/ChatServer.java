package messenger.server;

import messenger.db.Database;
import messenger.model.*;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ChatServer {
    private final int port;
    private final Database db;

    public ChatServer(int port, Database db) {
        this.port = port;
        this.db = db;
    }

    public void start() throws IOException {
        UserDao users = new UserDao(db);
        RoomDao rooms = new RoomDao(db);
        MessageDao messages = new MessageDao(db);
        ChatService chat = new ChatService();

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server started on port " + port);
            while (true) {
                Socket clientSocket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(clientSocket, chat, users, rooms, messages);
                new Thread(handler).start();
            }
        }
    }

    public static void main(String[] args) throws IOException {
        Database db = new Database("messenger");
        new ChatServer(5000, db).start();
    }


}