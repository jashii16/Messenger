package messenger.model;

import messenger.db.Database;
import messenger.exception.UsernameTakenException;
import messenger.model.User;
import messenger.model.UserDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

class UserDaoTest {
    private Database db;
    private UserDao userDao;

    @BeforeEach
    void setUp() throws SQLException {
        db = new Database("messenger_test");
        userDao = new UserDao(db);

        try (Connection conn = db.getConnection();
             Statement st = conn.createStatement()) {
            st.executeUpdate("delete from messages");
            st.executeUpdate("delete from users");
            st.executeUpdate("delete from rooms where name <> 'general'");
        }
    }

    @Test
    void registerReturnsUserWithIdAndRejectsDuplicate() throws Exception {
        User created = userDao.register("luka", "secret123");
        assertNotNull(created);
        assertTrue(created.getId() > 0);
        assertEquals("luka", created.getUsername());

        assertThrows(UsernameTakenException.class, () -> userDao.register("luka", "otherpass"));
    }

    @Test
    void findByUsernameReturnsNullForUnknownUser() throws SQLException {
        assertNull(userDao.findByUsername("nonexistent_user"));
    }

    @Test
    void checkLoginValidatesRightAndWrongPassword() throws Exception {
        userDao.register("nino", "mypassword");

        assertNotNull(userDao.checkLogin("nino", "mypassword"));
        assertNull(userDao.checkLogin("nino", "wrongpassword"));
        assertNull(userDao.checkLogin("unknown", "mypassword"));
    }
}