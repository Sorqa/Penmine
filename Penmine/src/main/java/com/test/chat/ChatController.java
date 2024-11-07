package com.test.chat;

import com.test.users.UserDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;

@Slf4j
@Controller
@RequestMapping("/ws")
public class ChatController {
    @Autowired
    private ChatService chatService;
    @Autowired
    private UserDAO userDAO;

    @GetMapping("")
    @ResponseBody
    public String index()
    {
        return "WebSocket Test";
    }

    @GetMapping("/in")
    public String joinChatRoom(
                               HttpServletRequest request, Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Object principal = authentication.getPrincipal();
        String sender;
        if (principal instanceof UserDetails) {
            sender = ((UserDetails) authentication.getPrincipal()).getUsername(); //id
            List<ChatRoomVO> chatRooms = chatService.findChatRoomsByUser(sender);
            Long chatRoomId = 0L;

            if (chatRooms.size() > 0 ) {
                for(ChatRoomVO chatRoom : chatRooms){
                    chatRoomId = chatRoom.getId();
                }
                List<ChatVO> messages = chatService.getMessagesByChatRoomId(chatRoomId);        //today인걸로 해야함 추가 필요
                model.addAttribute("chatRoomId", chatRoomId);
                model.addAttribute("messages", messages); // 이전 메시지 목록 추가}
            }

        } else if (principal instanceof OAuth2User) {
            OAuth2User oAuth2User = (OAuth2User) principal;

            // Retrieve user attributes
            Map<String, Object> attributes = oAuth2User.getAttributes();
            String email = null;

            // Kakao email extraction
            if (attributes.containsKey("kakao_account")) {
                Map<String, Object> kakaoAccount = (Map<String, Object>) attributes.get("kakao_account");
                email = (String) kakaoAccount.get("email");

                // Naver email extraction
            } else if (attributes.containsKey("response")) {
                Map<String, Object> naverResponse = (Map<String, Object>) attributes.get("response");
                email = (String) naverResponse.get("email");

                // Google email extraction
            } else if (attributes.containsKey("email")) {
                email = (String) attributes.get("email");
            }

            // Log the extracted email
            log.info("이메일: " + email);

            // Return user number by email

            sender = chatService.getUseridByEmail(email);
            List<ChatRoomVO> chatRooms = chatService.findChatRoomsByUser(sender);
            Long chatRoomId = 0L;

            if (chatRooms.size() > 0 ) {
                 for(ChatRoomVO chatRoom : chatRooms){
                    chatRoomId = chatRoom.getId();
                 }
                 List<ChatVO> messages = chatService.getMessagesByChatRoomId(chatRoomId);        //today인걸로 해야함 추가 필요
                 model.addAttribute("chatRoomId", chatRoomId);
                 model.addAttribute("messages", messages); // 이전 메시지 목록 추가}
            }

        } else {
            // 기본값 설정 또는 예외 처리
            sender = "고객"; // 임의로 지정
        }

        String receiver = "ai";
        String nickname = "miny";
        // 모델에 필요한 데이터 추가
        model.addAttribute("sender", sender);
        model.addAttribute("receiver", receiver);
        model.addAttribute("nickname", nickname);

        return "chat/chatForm :: chatForm"; // 채팅 페이지로 리다이렉트
    }

    @GetMapping("/rooms")
    public String chatRoomList(Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserDetails) {
            String username = ((UserDetails) authentication.getPrincipal()).getUsername();
            List<ChatRoomVO> chatRooms = chatService.findChatRoomsByUser(username);
            model.addAttribute("chatRooms", chatRooms);
            model.addAttribute("currentUser", username); // 현재 사용자 이름 추가
        }
        return "chat/chatRoomList"; // 채팅방 목록을 보여주는 페이지
    }
}

