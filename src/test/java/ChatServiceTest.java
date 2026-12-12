import messenger.model.ChatService;
import messenger.model.Recipient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ChatServiceTest {
    private static class FakeRecipient implements Recipient {
        private final String username;
        private String room;
        final List<String> received = new ArrayList<>();

        FakeRecipient(String username, String room) {
            this.username = username;
            this.room = room;
        }

        @Override
        public String getUsername() {
            return username;
        }

        @Override
        public String getCurrentRoom() {
            return room;
        }

        @Override
        public void send(String line) {
            received.add(line);
        }
    }

    private ChatService service;
    private FakeRecipient luka;
    private FakeRecipient ana;
    private FakeRecipient giorgi;

    @BeforeEach
    void setUp() {
        service = new ChatService();
        luka = new FakeRecipient("luka", "general");
        ana = new FakeRecipient("ana", "general");
        giorgi = new FakeRecipient("giorgi", "random");
    }

    @Test
    void addOnlineDuplicateReturnsFalse() {
        assertTrue(service.addOnline(luka));
        assertFalse(service.addOnline(new FakeRecipient("luka", "other")));
        assertTrue(service.isOnline("luka"));
    }

    @Test
    void broadcastToRoomReachesOnlyRoomAndSkipsExceptUser() {
        service.addOnline(luka);
        service.addOnline(ana);
        service.addOnline(giorgi);

        service.broadcastToRoom("general", "MSG luka hi", "luka");

        assertTrue(luka.received.isEmpty());
        assertEquals(List.of("MSG luka hi"), ana.received);
        assertTrue(giorgi.received.isEmpty());
    }

    @Test
    void sendPrivateReturnsFalseWhenOffline() {
        assertFalse(service.sendPrivate("luka", "WHISPER from ana: hi"));

        service.addOnline(luka);
        assertTrue(service.sendPrivate("luka", "WHISPER from ana: hi"));
        assertEquals(List.of("WHISPER from ana: hi"), luka.received);
    }

    @Test
    void onlineUsersIsSortedAndDefensiveCopy() {
        service.addOnline(new FakeRecipient("zura", "general"));
        service.addOnline(new FakeRecipient("ana", "random"));
        service.addOnline(new FakeRecipient("luka", "general"));

        List<String> users = service.onlineUsers();
        assertEquals(List.of("ana (random)", "luka (general)", "zura (general)"), users);

        users.clear();
        assertEquals(3, service.onlineUsers().size());
    }
}