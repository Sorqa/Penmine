package com.test.chat;

import com.test.users.UserDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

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

    @PostMapping("/in")
    public String joinChatRoom(@RequestParam("receiver") String receiver,
                               @RequestParam("chatRoomId") Long chatRoomId,
                               HttpServletRequest request, Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String sender = ((UserDetails) authentication.getPrincipal()).getUsername();

        // 이전 메시지 불러오기
        //List<ChatVO> messages = chatService.getMessagesByChatRoomId(chatRoomId);
        String nickname = userDAO.getNickname(receiver);
        // 모델에 필요한 데이터 추가
        model.addAttribute("sender", sender);
        model.addAttribute("receiver", receiver);
        model.addAttribute("chatRoomId", chatRoomId);
       // model.addAttribute("messages", messages); // 이전 메시지 목록 추가
        model.addAttribute("nickname", nickname);

        return "chat/chatForm"; // 채팅 페이지로 리다이렉트
    }

    @GetMapping("/public")
    @ResponseBody
    public String getReg(){
        String ask = "배너의 기준이 뭐예요?";
        String value = chatService.chatgptAsk(ask);
        return value;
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

