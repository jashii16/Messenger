package org.example;

public class InvalidCommandException extends Exception {
    public InvalidCommandException(String message) {
        super(message);
    }

    public static class UsernameTakenException extends Exception {
        public UsernameTakenException(String username) {
            super("Username " + username + " is taken");
        }
    }
}