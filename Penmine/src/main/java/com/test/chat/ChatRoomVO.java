package com.test.chat;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "chat_roomvo")
public class ChatRoomVO {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;  // 채팅방 ID

    @Column(nullable = false)
    private String sender;  // 첫 번째 사용자 ID (username)

    @Column(nullable = false)
    private String receiver;  // 두 번째 사용자 ID (username)

    @OneToMany(mappedBy = "chatRoom", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<ChatVO> messages;

    // 상대방 이름을 반환하는 메서드
    public String getOtherParticipant(String username) {
        return sender.equals(username) ? receiver : sender;
    }
}