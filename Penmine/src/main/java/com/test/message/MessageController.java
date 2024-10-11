package com.test.message;

import com.test.novel.NovelVO;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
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

    @GetMapping("/send")
    @ResponseBody
    @Transactional
    public Map<String, Object> sendMessage(@ModelAttribute MessageDto dto,
                                           @RequestParam(value = "file", required = false) MultipartFile file,
                                           HttpServletRequest request,
                                           Model model) throws IOException {
        Long ms_id;
        // 파일 처리 (파일이 비어있지 않을 때)
        if (!file.isEmpty()) {
            ms_id = messageService.sendMessageANDfile(dto, file, request);
        }else{
             ms_id = messageService.sendMessage(dto, request);
        }
        Map<String, Object> map = new HashMap<>();
        map.put("send", ms_id > 0);
        map.put("ms_id", ms_id);
        return map;
    }

    @GetMapping("/storage/{no}")
    public String storage(@PathVariable("no") int no, Model model) {
        List<MessageDto> messages = messageService.receiverStorage(no);
        model.addAttribute("messages", messages);
        log.info("노는 {}",no);
        model.addAttribute("no", no);
        return "message/storage";
    }

    @GetMapping("/sentMsg")
    @ResponseBody
    public List<MessageDto> sentMsg() {
        List<MessageDto> messages = messageService.sentMsg();

        return messages;
    }

    @GetMapping("/receivedMsg")
    @ResponseBody
    public List<MessageDto> receivedMsg() {
        List<MessageDto> messages = messageService.receivedMsg();
        return messages;
    }

    @GetMapping("/deletedMsg")
    @ResponseBody
    public List<MessageDto> deletedMsg() {
        List<MessageDto> messages = messageService.deletedMsg();
        return messages;
    }

    @GetMapping("/{msId}")
    public String getMessage(@PathVariable("msId") Long msId,Model model) {
        MessageDto dto = messageService.getMessage(msId);
        if(dto.getMsImg() != null) {
            String imgpath = messageService.getOriginalName(dto.getMsImg());
            model.addAttribute("imgpath", imgpath);
        }
        model.addAttribute("dto", dto);
        return "message/message";
    }

}
