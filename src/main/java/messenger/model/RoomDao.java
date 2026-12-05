package messenger.model;

import messenger.db.Database;
import messenger.model.Room;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.ListResourceBundle;

public class RoomDao {
    private Database db;

    public RoomDao(Database db) {
        this.db = db;
    }

    public Room findByName(String name) throws SQLException{
        String sql = "select id,name,created_at from rooms where name = ?";
        try(Connection connection = db.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql)){

            preparedStatement.setString(1,name);

            try(ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()){
                    return  mapRow(resultSet);
                }
            }
        }
        return  null;
    }

    public Room  create(String name) throws SQLException{
        String sql = "insert into rooms (name) values(?)";
        try(Connection connection  = db.getConnection();

            PreparedStatement preparedStatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            preparedStatement.setString(1,name);
            preparedStatement.executeUpdate();

            try(ResultSet keys = preparedStatement.getGeneratedKeys()){
                if (keys.next()){
                     int id = keys.getInt(1);
                     Room created = findById(id);
                     if (created != null) {
                         return created;
                     }
                     return new Room(id,name, LocalDateTime.now());
                }
            }
        }
        throw new SQLException("Failed to create room and retrieve generated ID.");

    }

    public  Room findOrCreate(String name) throws  SQLException{
        Room existing = findByName(name);
        if (existing != null){
            return  existing;
        }
        return  create(name);
    }

    public List<Room> findAll() throws  SQLException {
        String sql  = "select id,name,created_at from rooms order  by name asc ";
        List<Room> rooms =  new ArrayList<>();

        try(Connection connection = db.getConnection();

            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            ResultSet resultSet = preparedStatement.executeQuery()){
                while (resultSet.next()){
                    rooms.add(mapRow(resultSet));
                }
        }
        return rooms;
    }

    private   Room findById(int id ) throws  SQLException{
        String sql = "select id,name,password,created_at  from rooms where id = ?";
        try(Connection connection = db.getConnection();

        PreparedStatement preparedStatement =connection.prepareStatement(sql)){
            preparedStatement.setInt(1,id);

            try(ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()){
                    return  mapRow(resultSet);
                }

            }
        }
        return  null;
    }



    private Room mapRow(ResultSet resultSet) throws SQLException {
        int id = resultSet.getInt("id");
        String name = resultSet.getString("name");
        Timestamp timestamp = resultSet.getTimestamp("created_at");
        LocalDateTime createdAt =  timestamp !=  null  ? timestamp.toLocalDateTime() : null;
        return  new Room(id,name,createdAt);
    }
}
