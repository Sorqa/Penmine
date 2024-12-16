package com.test.message;

import com.test.novel.NovelVO;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;
import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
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
        int sender = messageService.getNo();
        model.addAttribute("sender",sender);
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

    @GetMapping("/files/download/{msImg}")
    @ResponseBody
    public ResponseEntity<Resource> download(
            HttpServletRequest request,
            @PathVariable String msImg)
    {

        // URL 인코딩된 파일명을 디코딩
        String decodedMsImg;
        try {
            decodedMsImg = URLDecoder.decode(msImg, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            log.error("파일명 디코딩 실패", e);
            return ResponseEntity.badRequest().build();
        }

        // 파일 리소스 로드

        Resource resource = messageService.loadFileAsResource(decodedMsImg);
        if (resource == null) {
            return ResponseEntity.notFound().build();
        }

        // 파일의 컨텐츠 타입 결정
        String contentType = null;
        try {
            contentType = request.getServletContext().getMimeType(resource.getFile().getAbsolutePath());
        } catch (IOException e) {
            log.error("MIME 타입 결정 실패", e);
            contentType = "application/octet-stream"; // 기본값 설정
        }

        // 파일명이 한글로 되어 있을 때 다운로드가 안 되는 문제 해결
        String originalFilename = messageService.getOriginalName(decodedMsImg);
        try {
            originalFilename = new String(originalFilename.getBytes("UTF-8"), "ISO-8859-1");
        } catch (UnsupportedEncodingException e) {
            log.error("파일명 인코딩 실패", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }

        // 다운로드 응답 생성
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + originalFilename + "\"")
                .body(resource);
    }

    @GetMapping("/read/{messageId}")
    @ResponseBody
    public Map<String,Object> readMessage(@PathVariable("messageId") int messageId) {
        // 메시지 읽음 상태로 변경하는 로직 추가
        Integer isUpdated = messageService.updateRead(messageId); // 서비스 호출 예시
        Map<String,Object> map = new HashMap<>();
        map.put("ok", isUpdated>0);
        return map;
    }

    @GetMapping("/getNoReadMsg/{userid}")
    @ResponseBody
    public ResponseEntity<Integer> getNoReadMsg(@PathVariable("userid") int userid) {
        log.info("userid : {}", userid);
        int msg = messageService.getNoReadMsg(userid);
        return ResponseEntity.ok(msg); // msg를 JSON 형태로 반환
    }

    @PostMapping("/delete")
    @ResponseBody
    public Map<String,Object> deleteMessage(@RequestBody List<Integer> msIds) {
        log.info(msIds.toString());
        Map<String, Object> response = new HashMap<>();
        Integer resulte = messageService.deleteMessages(msIds); // msIds 리스트를 이용해 메시지 삭제 처리
        response.put("deleted", resulte>0);
        return response;
    }

    @PostMapping("/realDelete")
    @ResponseBody
    public Map<String,Object> realdeleteMessage(@RequestBody List<Integer> msIds) {
        log.info(msIds.toString());
        Map<String, Object> response = new HashMap<>();
        Integer resulte = messageService.realdeleteMessages(msIds); // msIds 리스트를 이용해 메시지 삭제 처리
        response.put("deleted", resulte>0);
        return response;
    }

    @PostMapping("/readAll")
    @ResponseBody
    public Map<String,Object> readMessage(@RequestBody List<Integer> msIds) {
        log.info(msIds.toString());
        Map<String, Object> response = new HashMap<>();
        Integer resulte = messageService.readMessages(msIds); // msIds 리스트를 이용해 메시지 삭제 처리
        response.put("readed", resulte>0);
        return response;
    }



}
