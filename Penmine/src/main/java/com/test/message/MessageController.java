package com.test.message;

import com.test.novel.NovelVO;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Controller
@RequestMapping("/message")
public class MessageController {
    @Autowired
    private MessageService messageService;

    @GetMapping("/write")
    public String sendForm(@RequestParam("receiver") String receiver, Model model) {
        log.info("receiver : {}", receiver);
        int no = messageService.getSenderNo(receiver);
        model.addAttribute("receiverName",receiver);
        model.addAttribute("receiver", no);
       return "message/senderForm";
    }

    @PostMapping("/send")
    @ResponseBody
    @Transactional
    public Map<String, Object> sendMessage(@ModelAttribute MessageDto dto,
                                           @RequestParam(value = "file", required = false) MultipartFile file,
                                           HttpServletRequest request,
                                           Model model) throws IOException {
        Long ms_id;
        log.info("왔음");
        // 파일 처리 (파일이 비어있지 않을 때)
        if (!file.isEmpty()) {
            log.info("파일있음");
            ms_id = messageService.sendMessageANDfile(dto, file, request);
        }else{
            log.info("파일없음");
             ms_id = messageService.sendMessage(dto, request);
        }
        Map<String, Object> map = new HashMap<>();
        map.put("send", ms_id > 0);
        map.put("ms_id", ms_id);
        return map;
    }
}
