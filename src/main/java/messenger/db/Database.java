package messenger.db;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {
    private String url;
    private String password;
    private String  user;

    public Database(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public Database(String messenger) {
    }

    public Connection getConnection() throws  SQLException{
        return DriverManager.getConnection(url,user,password);
    }
}
