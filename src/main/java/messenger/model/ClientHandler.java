package messenger.model;

import messenger.exception.InvalidCommandException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

public class ClientHandler implements Runnable, Recipient {
    private final Socket socket;
    private final BufferedReader in;
    private final PrintWriter out;
    private final ChatService chat;
    private final UserDao users;
    private final RoomDao rooms;
    private final MessageDao messages;
    private final CommandParser parser = new CommandParser();

    private User user;
    private Room currentRoom;

    public ClientHandler(Socket socket,
                         ChatService chat,
                         UserDao users,
                         RoomDao rooms,
                         MessageDao messages) throws IOException {
        this.socket = socket;
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        this.out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
        this.chat = chat;
        this.users = users;
        this.rooms = rooms;
        this.messages = messages;
    }

    @Override
    public void run() {
        try {
            String line;
            while ((line = in.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                try {
                    Command cmd = parser.parse(line);
                    switch (cmd.getName()) {
                        case "REGISTER":
                            handleRegister(cmd);
                            break;
                        case "LOGIN":
                            handleLogin(cmd);
                            break;
                        case "MSG":
                            handleMsg(cmd);
                            break;
                        case "HISTORY":
                            handleHistory(cmd);
                            break;
                        case "USERS":
                            handleUsers(cmd);
                            break;
                        case "JOIN":
                            handleJoin(cmd);
                            break;
                        case "ROOMS":
                            handleRooms(cmd);
                            break;
                        case "WHISPER":
                            handleWhisper(cmd);
                            break;
                        case "QUIT":
                            handleQuit(cmd);
                            return;
                        default:
                            send("ERROR Unknown command");
                            break;
                    }
                } catch (InvalidCommandException e) {
                    send("ERROR " + e.getMessage());
                } catch (SQLException e) {
                    send("ERROR Database error");
                }
            }
        } catch (IOException ignored) {

        } finally {
            logout();
            try {
                socket.close();
            } catch (IOException ignored) {
            }
        }
    }

    @Override
    public void send(String line) {
        out.println(line);
    }

    @Override
    public String getUsername() {
        return user != null ? user.getUsername() : null;
    }

    @Override
    public String getCurrentRoom() {
        return currentRoom != null ? currentRoom.getName() : null;
    }

    private void handleRegister(Command c) throws SQLException {

    }

    private void handleLogin(Command c) throws SQLException {

    }

    private void handleMsg(Command c) throws SQLException {

    }

    private void handleHistory(Command c) throws SQLException {

    }

    private void handleUsers(Command c) throws SQLException {

    }

    private void handleJoin(Command c) throws SQLException {

    }

    private void handleRooms(Command c) throws SQLException {

    }

    private void handleWhisper(Command c) throws SQLException {

    }

    private void handleQuit(Command c) {
        logout();
    }

    private void logout() {
        if (user != null) {
            String username = user.getUsername();
            String roomName = getCurrentRoom();
            chat.removeOnline(username);
            if (roomName != null) {
                chat.broadcastToRoom(roomName, "INFO " + username + " left " + roomName, username);
            }
            user = null;
            currentRoom = null;
        }
    }
}