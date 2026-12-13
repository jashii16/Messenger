package messenger.model;

import messenger.exception.InvalidCommandException;
import messenger.exception.UsernameTakenException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ClientHandler implements Runnable, Recipient {
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("hh:mm");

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

    public ClientHandler(Socket socket, ChatService chat, UserDao users, RoomDao rooms, MessageDao messages) throws IOException {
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
                    dispatch(cmd);
                    if ("QUIT".equals(cmd.getName())) {
                        break;
                    }
                } catch (InvalidCommandException e) {
                    send("error " + e.getMessage().toLowerCase());
                } catch (SQLException e) {
                    e.printStackTrace();
                    send("error database error");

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
        if (user != null) return user.getUsername();
        return null;
    }

    @Override
    public String getCurrentRoom() {
        if (currentRoom != null) return currentRoom.getName();
        return null;
    }

    private void dispatch(Command cmd) throws SQLException {
        String name = cmd.getName();

        if ("QUIT".equals(name)) {
            handleQuit(cmd);
            return;
        }

        if (user == null && !"REGISTER".equals(name) && !"LOGIN".equals(name)) {
            send("error please log in first");
            return;
        }

        switch (name) {
            case "REGISTER" -> handleRegister(cmd);
            case "LOGIN" -> handleLogin(cmd);
            case "MSG" -> handleMsg(cmd);
            case "HISTORY" -> handleHistory(cmd);
            case "USERS" -> handleUsers(cmd);
            case "JOIN" -> handleJoin(cmd);
            case "ROOMS" -> handleRooms(cmd);
            case "W" -> handleWhisper(cmd);
            default -> send("error unknown command: " + name.toLowerCase());
        }
    }

    private void handleRegister(Command cmd) throws SQLException {
        if (user != null) {
            send("error you are already logged in");
            return;
        }
        String username = cmd.getArg(0);
        String password = cmd.getArg(1);

        if (!username.matches("[a-z0-9_]{3,30}")) {
            send("error username must be 3-30 letters, digits or _");
            return;
        }
        if (password.length() < 4) {
            send("error password must be at least 4 characters");
            return;
        }

        try {
            users.register(username, password);
            send("ok registered. please log in.");
        } catch (UsernameTakenException e) {
            send("error username " + username + " is taken");
        }
    }

    private void handleLogin(Command cmd) throws SQLException {
        if (user != null) {
            send("error you are already logged in");
            return;
        }
        String username = cmd.getArg(0);
        String password = cmd.getArg(1);

        User found = users.checkLogin(username, password);
        if (found == null) {
            send("error wrong username or password");
            return;
        }
        if (chat.isOnline(found.getUsername())) {
            send("error " + found.getUsername() + " is already logged in");
            return;
        }

        Room general = rooms.findOrCreate("general");
        this.user = found;
        this.currentRoom = general;

        if (!chat.addOnline(this)) {
            this.user = null;
            this.currentRoom = null;
            send("error " + found.getUsername() + " is already logged in");
            return;
        }

        int count = chat.countInRoom(general.getName());
        send("ok welcome " + user.getUsername() + "! you are in general. " + count + " online here.");

        List<Message> history = messages.findLastInRoom(general.getId(), 20);
        for (Message m : history) {
            send("msg " + formatMessage(m));
        }

        chat.broadcastToRoom(general.getName(), "info " + user.getUsername() + " joined general", user.getUsername());
    }

    private void handleMsg(Command cmd) throws SQLException {
        String text = cmd.getArg(0);
        if (text.length() > 500) {
            send("error message is too long (max 500)");
            return;
        }
        Message saved = messages.saveRoomMessage(user.getId(), currentRoom.getId(), text);
        chat.broadcastToRoom(currentRoom.getName(), "msg " + formatMessage(saved), null);
    }

    private void handleHistory(Command cmd) throws SQLException {
        List<Message> history = messages.findLastInRoom(currentRoom.getId(), 20);
        if (history.isEmpty()) {
            send("info no messages yet");
            return;
        }
        for (Message m : history) {
            send("msg " + formatMessage(m));
        }
    }

    private void handleUsers(Command cmd) {
        List<String> list = chat.onlineUsers();
        send("ok online: " + String.join(", ", list));
    }

    private void handleJoin(Command cmd) throws SQLException {
        String targetName = cmd.getArg(0).toLowerCase();
        if (!targetName.matches("[a-z0-9-]{2,30}")) {
            send("error room name must be 2-30 letters, digits or -");
            return;
        }
        if (targetName.equals(currentRoom.getName())) {
            send("error you are already in " + targetName);
            return;
        }

        Room oldRoom = currentRoom;
        Room newRoom = rooms.findOrCreate(targetName);

        chat.broadcastToRoom(oldRoom.getName(), "info " + user.getUsername() + " left " + oldRoom.getName(), user.getUsername());
        this.currentRoom = newRoom;
        send("ok you are now in " + newRoom.getName());

        List<Message> history = messages.findLastInRoom(newRoom.getId(), 20);
        for (Message m : history) {
            send("msg " + formatMessage(m));
        }

        chat.broadcastToRoom(newRoom.getName(), "info " + user.getUsername() + " joined " + newRoom.getName(), user.getUsername());
    }

    private void handleRooms(Command cmd) throws SQLException {
        List<Room> all = rooms.findAll();
        List<String> names = all.stream().map(Room::getName).toList();
        send("ok rooms: " + String.join(", ", names));
    }

    private void handleWhisper(Command cmd) throws SQLException {
        String targetUsername = cmd.getArg(0);
        String text = cmd.getArg(1);

        if (user.getUsername().equals(targetUsername)) {
            send("error you cannot message yourself");
            return;
        }

        User targetUser = users.findByUsername(targetUsername);
        if (targetUser == null) {
            send("error user " + targetUsername + " not found");
            return;
        }
        if (!chat.isOnline(targetUsername)) {
            send("error " + targetUsername + " is not online");
            return;
        }
        if (text.length() > 500) {
            send("error message is too long (max 500)");
            return;
        }

        Message saved = messages.savePrivateMessage(user.getId(), targetUser.getId(), text);
        chat.sendPrivate(targetUsername, "private " + formatMessage(saved));
        send("ok sent to " + targetUsername);
    }

    private void handleQuit(Command cmd) {
        send("ok bye!");
    }

    private void logout() {
        if (user != null) {
            String leftUser = user.getUsername();
            String leftRoom;
            if (currentRoom != null) leftRoom = currentRoom.getName();
            else leftRoom = null;
            chat.removeOnline(leftUser);
            if (leftRoom != null) {
                chat.broadcastToRoom(leftRoom, "info " + leftUser + " left " + leftRoom, leftUser);
            }
            user = null;
            currentRoom = null;
        }
    }

    private String formatMessage(Message m) {
        String time;
        if (m.getSentAt() != null) time = m.getSentAt().format(TIME_FORMAT);
        else time = "00:00";
        return "[" + time + "] " + m.getSenderName() + ": " + m.getText();
    }
}