package com.test.chat;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class ChatDAO {

    private final JdbcTemplate jdbcTemplate;

    public ChatDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public ChatRoomVO findChatRoomByParticipants(String sender, String receiver) {
        String sql = "SELECT id, sender, receiver FROM chat_roomvo WHERE (sender = ? AND receiver = ?) OR (sender = ? AND receiver = ?)";

        try {
            return jdbcTemplate.queryForObject(sql, new Object[]{sender, receiver, receiver, sender}, new RowMapper<ChatRoomVO>() {
                @Override
                public ChatRoomVO mapRow(ResultSet rs, int rowNum) throws SQLException {
                    ChatRoomVO chatRoom = new ChatRoomVO();
                    chatRoom.setId(rs.getLong("id"));
                    chatRoom.setSender(rs.getString("sender"));
                    chatRoom.setReceiver(rs.getString("receiver"));
                    // `messages` 필드는 지연 로딩 때문에 여기서 설정할 수 없음
                    return chatRoom;
                }
            });
        } catch (EmptyResultDataAccessException e) {
            // 채팅방이 존재하지 않는 경우
            return null;
        }
    }

    public List<ChatVO> findMessagesByChatRoomId(Long chatRoomId) {
        String sql = "SELECT id, chat_room_id, sender, receiver, message, timestamp FROM chat_vo WHERE chat_room_id = ?";
        return jdbcTemplate.query(sql, new Object[]{chatRoomId}, new RowMapper<ChatVO>() {
            @Override
            public ChatVO mapRow(ResultSet rs, int rowNum) throws SQLException {
                ChatVO chat = new ChatVO();
                chat.setId(rs.getLong("id"));
                chat.setChatRoom(new ChatRoomVO(rs.getLong("chat_room_id"), null, null, null));
                chat.setSender(rs.getString("sender"));
                chat.setReceiver(rs.getString("receiver"));
                chat.setMessage(rs.getString("message"));
                chat.setTimestamp(rs.getTimestamp("timestamp").toLocalDateTime());
                return chat;
            }
        });
    }

    public String getNickname(String userid) {
        String sql = "SELECT nickname FROM users WHERE userid = ?";
        return jdbcTemplate.queryForObject(sql, new Object[]{userid}, String.class);
    }

    public String getUseridByEmail(String email) {
        String sql = "SELECT userid FROM users WHERE email = ?";
        return jdbcTemplate.queryForObject(sql, new Object[]{email}, String.class);
    }
}
