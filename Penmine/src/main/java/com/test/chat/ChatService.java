package com.test.chat;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class ChatService {
    @Autowired
    private ChatRoomRepository chatRoomRepository;

    @Autowired
    private ChatRepository chatRepository;

    @Autowired
    private ChatDAO chatDAO;

    // 메시지를 보내기 전 채팅방을 확인하고, 없으면 새로 생성
    @Transactional
    public void sendMessage(String sender, String receiver, String message) {
        // 채팅방 확인
        ChatRoomVO chatRoom = chatRoomRepository.findChatRoomByParticipants(sender, receiver);
        if (chatRoom == null) {
            // 채팅방이 없으면 새로 생성
            chatRoom = new ChatRoomVO();
            chatRoom.setSender(sender);
            chatRoom.setReceiver(receiver);
            chatRoom = chatRoomRepository.save(chatRoom);
        }

        // 메시지 저장
        ChatVO chatVO = new ChatVO();
        chatVO.setChatRoom(chatRoom);
        chatVO.setSender(sender);
        chatVO.setReceiver(receiver);
        chatVO.setMessage(message);
        chatRepository.save(chatVO);
    }


    public List<ChatRoomVO> findChatRoomsByUser(String sender) {
        return chatRoomRepository.findBySenderOrReceiver(sender, sender);
    }

    public void saveMessage(ChatVO chatVO) {
        chatRepository.save(chatVO);
    }

    public List<ChatVO> getMessagesByChatRoomId(Long chatRoomId) {
        return chatRepository.findByChatRoomId(chatRoomId);
    }
}
