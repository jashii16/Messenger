package messenger.model;

import messenger.db.Database;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class MessageDao {
    private Database db;

    public MessageDao(Database db) {
        this.db = db;
    }


    public Message SaveRoomMessage(int senderId, int roomId, String text) throws SQLException {
        String sql = "Insert into messages(sender_id,room_id,receiver_id,text) values (?,?,null,?)";
        try(Connection connection = db.getConnection();

            PreparedStatement preparedStatement = connection.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){
            preparedStatement.setInt(1,senderId);
            preparedStatement.setInt(2,roomId);
            preparedStatement.setString(3,text);
            preparedStatement.executeUpdate();

            try(ResultSet keys = preparedStatement.getGeneratedKeys()) {
                if (keys.next()){
                    return  findById(keys.getInt(1));
                }

            }

        }
        throw new SQLException("failed to save room massage");
    }

    public Message savePrivateMessage(int sender_id,int receiver_id,String text) throws SQLException{
        String sql = "insert into messages(sender_id,room_id,receiver_id,text) values(?,?,null,?)";
        try(Connection connection = db.getConnection();

            PreparedStatement preparedStatement = connection.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){

            preparedStatement.setInt(1,sender_id);
            preparedStatement.setInt(2,receiver_id);
            preparedStatement.setString(3,text);

            try(ResultSet keys = preparedStatement.getGeneratedKeys()){
                if (keys.next()){
                    return  findById(keys.getInt(1));
                }

            }
        }
        throw  new SQLException("failed to save  private message");

    }

    private Message findById(int id) throws  SQLException {
        String sql = """
                SELECT m.id, m.sender_id, u.username AS sender_name, m.room_id, m.receiver_id, m.text, m.sent_at
                FROM messages m
                JOIN users u ON m.sender_id = u.id
                WHERE m.id = ?
                """;

        try(Connection connection = db.getConnection();

            PreparedStatement preparedStatement = connection.prepareStatement(sql)){

            preparedStatement.setInt(1,id);

            try(ResultSet resultSet = preparedStatement.executeQuery()) {

                if (resultSet.next()){
                    return mapRow(resultSet);

            }
        }
    }
        return  null;
}

    public  List<Message> findLastInRoom(int room_id,int limit)  throws  SQLException{
        String sql = """
                SELECT m.id, m.sender_id, u.username AS sender_name, m.room_id, m.receiver_id, m.text, m.sent_at
                FROM messages m
                JOIN users u ON m.sender_id = u.id
                WHERE m.room_id = ?
                ORDER BY m.id DESC
                LIMIT ?
                """;

        List<Message> messages = new ArrayList<>();

        try(Connection connection = db.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql)){

            preparedStatement.setInt(1,room_id);
            preparedStatement.setInt(2,limit);

            try(ResultSet resultSet = preparedStatement.executeQuery()) {
                    while (resultSet.next()){
                        messages.add(mapRow(resultSet));
                    }
            }
        }

        Collections.reverse(messages);
        return messages;

    }


    public int count() throws  SQLException{
        String sql = "SELECT COUNT(*) FROM messages";

        try(Connection connection = db.getConnection();

            PreparedStatement preparedStatement = connection.prepareStatement(sql);

          ResultSet resultSet = preparedStatement.executeQuery()){
                if (resultSet.next()){
                    return  resultSet.getInt(1);
        }
    }
    return  0;
}

    private Message mapRow(ResultSet resultSet)throws  SQLException {
        int  id = resultSet.getInt("id");
        int senderId = resultSet.getInt("sender_id");
        String senderName = resultSet.getString("sender_name");

        int rawRoomId = resultSet.getInt("room_id");
        Integer roomId = resultSet.wasNull() ? null : rawRoomId;
        int rawReceiverId = resultSet.getInt("receiver_id");
        Integer receiverId = resultSet.wasNull() ? null : rawReceiverId;

        String text = resultSet.getString("text");
        Timestamp ts = resultSet.getTimestamp("sent_at");
        LocalDateTime sentAt = ts != null ? ts.toLocalDateTime() : null;

        return new Message(id, senderId, senderName, roomId, receiverId, text, sentAt);
    }
}