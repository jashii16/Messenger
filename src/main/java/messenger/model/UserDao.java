package messenger.model;

import messenger.db.Database;
import messenger.exception.UsernameTakenException;
import org.jspecify.annotations.Nullable;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.Locale;

public class UserDao {
    private Database db;

    public UserDao(Database db) {
        this.db = db;
    }

    public User  register(String username,String password) throws SQLException,UsernameTakenException{
        String sql = "insert into  users(username,password) Values (?,?)";

        try(Connection connection = db.getConnection();
            PreparedStatement preparedStatement =  connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)){

            preparedStatement.setString(1,username);
            preparedStatement.setString(2,password);
            preparedStatement.executeUpdate();


            try(ResultSet keys = preparedStatement.getGeneratedKeys()){
                if (keys.next()){
                    int id = keys.getInt(1);
                return findById(id);
            }
        }

    }catch (SQLIntegrityConstraintViolationException e ){
            throw  new UsernameTakenException(username);
        }
    throw   new SQLException("failed to register and retrieve generated id");
}

    private User findById(int id) throws  SQLException {
        String  sql =  "select  id,username,password,created_at From users where id = ?";

        try(Connection connection = db.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql)){

                preparedStatement.setInt(1,id);

            try(ResultSet  resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()){

                    return  mapRow(resultSet);
                }

            }

        }return  null;




    }

    public  User checkLogin(String username,String password) throws SQLException{
        String sql = "select id,username,password,created_at  from  users where users = ? and password= ?";
        try(Connection connection = db.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            preparedStatement.setString(1, username);
            preparedStatement.setString(2, password);

            try(ResultSet resultSet = preparedStatement.executeQuery()){
                if(resultSet.next()){

                    return mapRow(resultSet);
                }
            }
        }
        return  null;
    }

    private User mapRow(ResultSet resultSet) throws  SQLException {
        int id = resultSet.getInt("id");
        String username = resultSet.getString("username");
        String password =  resultSet.getString("password");
        Timestamp timestamp = resultSet.getTimestamp("created-at");
        LocalDateTime createdAt =  timestamp != null ? timestamp.toLocalDateTime() : null;
        return  new User(id,username,password,createdAt);
    }

    public User findByUsername(String username) throws SQLException {
        String sql = "SELECT id, username, password, created_at FROM users WHERE username = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }
}
