import messenger.db.Database;
import messenger.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MessageDaoTest {
    private Database db;
    private UserDao userDao;
    private RoomDao roomDao;
    private MessageDao messageDao;

    @BeforeEach
    void setUp() throws SQLException {
        db = new Database("messenger_test");
        userDao = new UserDao(db);
        roomDao = new RoomDao(db);
        messageDao = new MessageDao(db);

        try (Connection conn = db.getConnection();
             Statement st = conn.createStatement()) {
            st.executeUpdate("delete from messages");
            st.executeUpdate("delete from users");
            st.executeUpdate("delete from rooms where name <> 'general'");
        }
    }

    @Test
    void savedRoomAndPrivateMessagesIncludeMetadata() throws Exception {
        User sender = userDao.register("luka", "pass123");
        User receiver = userDao.register("ana", "pass123");
        Room general = roomDao.findByName("general");

        Message roomMsg = messageDao.saveRoomMessage(sender.getId(), general.getId(), "hello room");
        assertTrue(roomMsg.getId() > 0);
        assertEquals("luka", roomMsg.getSenderName());
        assertNotNull(roomMsg.getSentAt());
        assertFalse(roomMsg.isPrivate());

        Message privateMsg = messageDao.savePrivateMessage(sender.getId(), receiver.getId(), "secret hi");
        assertTrue(privateMsg.getId() > 0);
        assertEquals("luka", privateMsg.getSenderName());
        assertNotNull(privateMsg.getSentAt());
        assertTrue(privateMsg.isPrivate());
    }

    @Test
    void findLastInRoomReturns20NewestOldestFirstAndExcludesOtherRooms() throws Exception {
        User sender = userDao.register("luka", "pass123");
        Room general = roomDao.findByName("general");
        Room other = roomDao.findOrCreate("other");

        messageDao.saveRoomMessage(sender.getId(), other.getId(), "other room msg");

        for (int i = 1; i <= 25; i++) {
            messageDao.saveRoomMessage(sender.getId(), general.getId(), "msg-" + i);
        }

        List<Message> last20 = messageDao.findLastInRoom(general.getId(), 20);
        assertEquals(20, last20.size());
        assertEquals("msg-6", last20.get(0).getText());
        assertEquals("msg-25", last20.get(19).getText());
        assertTrue(last20.stream().noneMatch(m -> m.getText().equals("other room msg")));
    }
}