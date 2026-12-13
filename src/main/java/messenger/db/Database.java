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

    public Database(String dbName) {
        this.url = "jdbc:mysql://localhost:3306/" + dbName + "?useSSL=false&serverTimezone=UTC";
        this.user = "root";
        this.password = "";
    }

    public Connection getConnection() throws  SQLException{
        return DriverManager.getConnection(url,user,password);
    }
}
