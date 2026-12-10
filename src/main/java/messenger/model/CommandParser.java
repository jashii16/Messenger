package messenger.model;

import messenger.exception.InvalidCommandException;

import java.util.Arrays;
import java.util.List;

public class CommandParser {

    public Command parse(String line) throws InvalidCommandException {
        if (line == null || line.trim().isEmpty()) {
            throw new InvalidCommandException("Empty command");
        }

        String trimmed = line.trim();
        String[] parts = trimmed.split("\\s+");
        String name = parts[0].toUpperCase();
        List<String> args = Arrays.asList(Arrays.copyOfRange(parts, 1, parts.length));

        validate(name, args, trimmed);
        return new Command(name, args);
    }

    private void validate(String name, List<String> args, String rawLine) throws InvalidCommandException {
        switch (name) {
            case "LOGIN":
            case "REGISTER":
            case "JOIN":
                if (args.size() != 1) {
                    throw new InvalidCommandException(name + " requires exactly 1 argument");
                }
                break;
            case "MSG":
                if (args.isEmpty()) {
                    throw new InvalidCommandException("MSG requires a message");
                }
                break;
            case "WHISPER":
                if (args.size() < 2) {
                    throw new InvalidCommandException("WHISPER requires a username and a message");
                }
                break;
            case "HISTORY":
            case "USERS":
            case "ROOMS":
            case "QUIT":
                if (!args.isEmpty()) {
                    throw new InvalidCommandException(name + " takes no arguments");
                }
                break;
            default:
                throw new InvalidCommandException("Unknown command: " + name);
        }
    }
}