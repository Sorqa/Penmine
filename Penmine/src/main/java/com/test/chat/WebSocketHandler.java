package com.test.chat;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class WebSocketHandler extends TextWebSocketHandler {

    private static Map<String, WebSocketSession> userMap = new HashMap<>();

    @Autowired
    private ChatService chatService;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String userid = (String) session.getAttributes().get("userid");
        log.info("웹소켓핸들러, userid={}", userid);
        userMap.put(userid, session);
        log.info("Client Connected");
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        log.info("서버에서 받은 메시지: {}", message.getPayload());

        JSONParser parser = new JSONParser();
        JSONObject jsObj = (JSONObject) parser.parse(message.getPayload());
        String receiver = (String) jsObj.get("receiver");
        String sender = (String) jsObj.get("sender");
        String mes = (String) jsObj.get("message");

        // 채팅방 존재 여부 확인 및 메시지 처리
        chatService.sendMessage(sender, receiver, mes);

        // 메시지를 JSON 형식으로 재구성하여 보냄
        JSONObject jsonMessage = new JSONObject();
        jsonMessage.put("receiver", receiver);
        jsonMessage.put("sender", sender);
        jsonMessage.put("message", mes);

        TextMessage textMessage = new TextMessage(jsonMessage.toString());

        // 수신자에게 메시지 전송
        WebSocketSession receiverSession = userMap.get(receiver);
        if (receiverSession != null && receiverSession.isOpen()) {
            receiverSession.sendMessage(textMessage);
        }

        // 발신자에게도 메시지 전송 (클라이언트에 즉시 표시되도록)
        WebSocketSession senderSession = userMap.get(sender);
        if (senderSession != null && senderSession.isOpen()) {
            senderSession.sendMessage(textMessage);
        }
    }


    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        log.info("Connection Closed");
        for (Entry<String, WebSocketSession> entry : userMap.entrySet()) {
            if (entry.getValue() == session) {
                String userid = entry.getKey();
                userMap.remove(userid);
                log.info("퇴장: {}", userid);
                break;
            }
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        log.error("Error: " + exception);
        super.handleTransportError(session, exception);
    }
}
