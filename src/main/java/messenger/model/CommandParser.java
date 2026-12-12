package messenger.model;

import messenger.exception.InvalidCommandException;
import messenger.model.Command;

import java.util.List;

public class CommandParser {

    public Command parse(String line) throws InvalidCommandException {
        if (line == null || line.trim().isEmpty()) {
            throw new InvalidCommandException("Empty command");
        }

        String[] parts = line.trim().split("\\s+");
        String cmd = parts[0].toUpperCase();

        if (cmd.equals("REGISTER") || cmd.equals("LOGIN")) {
            if (parts.length != 3) {
                throw new InvalidCommandException("Usage: " + cmd + " <username> <password>");
            }
            return new Command(cmd, List.of(parts[1], parts[2]));
        }

        if (cmd.equals("JOIN")) {
            if (parts.length != 2) {
                throw new InvalidCommandException("Usage: JOIN <room>");
            }
            return new Command(cmd, List.of(parts[1]));
        }

        if (cmd.equals("HISTORY") || cmd.equals("USERS") || cmd.equals("ROOMS") || cmd.equals("QUIT")) {
            if (parts.length != 1) {
                throw new InvalidCommandException("Usage: " + cmd);
            }
            return new Command(cmd, List.of());
        }

        if (cmd.equals("MSG")) {
            if (parts.length < 2) {
                throw new InvalidCommandException("Usage: MSG <text>");
            }
            String text = joinRest(parts, 1);
            return new Command(cmd, List.of(text));
        }

        if (cmd.equals("W")) {
            if (parts.length < 3) {
                throw new InvalidCommandException("Usage: W <username> <text>");
            }
            String text = joinRest(parts, 2);
            return new Command(cmd, List.of(parts[1], text));
        }

        throw new InvalidCommandException("Unknown command: " + cmd);
    }

    private String joinRest(String[] parts, int start) {
        StringBuilder sb = new StringBuilder();
        for (int i = start; i < parts.length; i++) {
            if (i > start) {
                sb.append(" ");
            }
            sb.append(parts[i]);
        }
        return sb.toString();
    }
}