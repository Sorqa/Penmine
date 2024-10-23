package com.test.chat;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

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

    private final RestTemplate restTemplate;

    public ChatService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }




    // 메시지를 보내기 전 채팅방을 확인하고, 없으면 새로 생성
    @Transactional
    public void sendMessage(String sender, String receiver, String message) {
        // 채팅방 확인
        /*ChatRoomVO chatRoom = chatRoomRepository.findChatRoomByParticipants(sender, receiver);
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
        chatRepository.save(chatVO);*/
        log.info("Sending message");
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

    public String chatgptAsk(String ask) {
        String url = "http://220.67.113.238:8000/ask"; //220.67.113.238
        String json = """
            {
                "question": "%s"
            }
            """.formatted(ask);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Content-Type", "application/json");

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, new HttpEntity<>(json, headers), String.class);
            System.out.println("Status Code: " + response.getStatusCodeValue());

            String responseBody = response.getBody();
            System.out.println("Response Body: " + responseBody);

            // 응답 본문이 null이 아닌지 확인
            if (responseBody == null) {
                return "Error: Empty response body";
            }
            return responseBody;
        } catch (Exception e) {
            e.printStackTrace();
            return "Error: Exception occurred while processing the response";
        }
    }
}
