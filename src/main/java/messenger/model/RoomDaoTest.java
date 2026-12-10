package messenger.model;

import messenger.db.Database;
import messenger.model.Room;
import messenger.model.RoomDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RoomDaoTest {
    private Database db;
    private RoomDao roomDao;

    @BeforeEach
    void setUp() throws SQLException {
        db = new Database("messenger_test");
        roomDao = new RoomDao(db);

        try (Connection conn = db.getConnection();
             Statement st = conn.createStatement()) {
            st.executeUpdate("delete from messages");
            st.executeUpdate("delete from users");
            st.executeUpdate("delete from rooms where name <> 'general'");
        }
    }

    @Test
    void generalRoomExists() throws SQLException {
        Room general = roomDao.findByName("general");
        assertNotNull(general);
        assertEquals("general", general.getName());
    }

    @Test
    void findOrCreateTwiceCreatesOnlyOneRoom() throws SQLException {
        Room first = roomDao.findOrCreate("java");
        Room second = roomDao.findOrCreate("java");

        assertNotNull(first);
        assertEquals(first.getId(), second.getId());
        assertEquals("java", second.getName());
    }

    @Test
    void findAllIsSorted() throws SQLException {
        roomDao.findOrCreate("zebra");
        roomDao.findOrCreate("alpha");

        List<Room> rooms = roomDao.findAll();
        List<String> names = rooms.stream().map(Room::getName).toList();
        List<String> sortedNames = names.stream().sorted().toList();

        assertEquals(sortedNames, names);
        assertTrue(names.contains("general"));
        assertTrue(names.contains("alpha"));
        assertTrue(names.contains("zebra"));
    }
}