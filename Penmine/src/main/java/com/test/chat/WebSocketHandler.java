package com.test.chat;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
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
    private static final String AI_USER_ID = "ai";
    private static Map<String, WebSocketSession> userMap = new HashMap<>();

    @Autowired
    private ChatService chatService;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String userid = (String) session.getAttributes().get("userid");
        log.info("웹소켓핸들러, userid={}", userid);
        userMap.put(userid, session);
        userMap.put(AI_USER_ID, session);
        log.info("Client Connected");

        WebSocketSession mySession = userMap.get(userid);
        JSONObject jsonMessage = new JSONObject();
        jsonMessage = new JSONObject();
        jsonMessage.put("sender", AI_USER_ID);
        if(!userid.equals("고객")){
            String nickname = chatService.getNickname(userid);
            log.info(nickname);
            jsonMessage.put("message", "안녕하세요."+nickname+"님 ! 펜마인 AI 챗봇 miny이에요. 무엇을 도와드릴까요?");
            chatService.sendMessage(AI_USER_ID, userid ,"안녕하세요."+nickname+"님 ! 펜마인 AI 챗봇 miny이에요. 무엇을 도와드릴까요?");
        }else{
            jsonMessage.put("message", "안녕하세요."+userid+"님 ! 펜마인 AI 챗봇 miny이에요. 무엇을 도와드릴까요?");
        }
        TextMessage textMessage = new TextMessage(jsonMessage.toString());
        mySession.sendMessage(textMessage);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        log.info("서버에서 받은 메시지: {}", message.getPayload());

        JSONParser parser = new JSONParser();
        JSONObject jsObj = (JSONObject) parser.parse(message.getPayload());
        String receiver = (String) jsObj.get("receiver");
        String sender = (String) jsObj.get("sender");
        String mes = (String) jsObj.get("message");
        log.info("보낸느자{}",sender);
        log.info("보내기전");
        // 채팅방 존재 여부 확인 및 메시지 처리
        if(!sender.equals("고객")) {
            chatService.sendMessage(sender,AI_USER_ID , mes);
        }
        // 메시지를 JSON 형식으로 재구성하여 보냄
        // AI에게 메시지를 보내기 위한 로직
        WebSocketSession aiSession = userMap.get(AI_USER_ID);
        if (aiSession != null && aiSession.isOpen()) {
            // AI에게 메시지를 전송
            JSONObject jsonMessage = new JSONObject();
            jsonMessage.put("sender", sender);
            jsonMessage.put("message", mes);

            TextMessage textMessage = new TextMessage(jsonMessage.toString());
            aiSession.sendMessage(textMessage);
            log.info("AI에게 메시지 전송됨: {}", mes);

            String response = chatService.chatgptAsk(mes);
            WebSocketSession mySession = userMap.get(sender);
            jsonMessage = new JSONObject();
            jsonMessage.put("sender", AI_USER_ID);
            jsonMessage.put("message", response);

            TextMessage textMessage2 = new TextMessage(jsonMessage.toString());

            if(!sender.equals("고객")) {
                chatService.sendMessage(AI_USER_ID, sender , response);
            }

            mySession.sendMessage(textMessage2);

        } else {
            log.warn("AI 세션이 연결되어 있지 않음. 메시지를 전송할 수 없습니다.");
            // 여기서 AI 세션 재연결 로직을 추가할 수 있습니다.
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
