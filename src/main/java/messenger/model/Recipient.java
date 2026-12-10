package messenger.model;

public interface Recipient {
    String getUsername();
    String getCurrentRoom();
    void send(String line);
}