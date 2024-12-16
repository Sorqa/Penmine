package com.test.message;

import com.test.novel.NovelService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@Service
@Slf4j
public class MessageService {

    @Autowired
    MessageDAO messageDAO;
    private final NovelService novelService;
    // 생성자 주입 (권장 방식)
    public MessageService(NovelService novelService) {
        this.novelService = novelService;
    }

    public int getSenderNo(String receiver) {
        return messageDAO.getSenderNo(receiver);
    }

    public String getSenderName(int sender) {
        return messageDAO.getSenderName(sender);
    }

    public Long sendMessageANDfile(MessageDto dto, MultipartFile file, HttpServletRequest request) throws IOException {
        // 파일 저장 로직
        String relativePath = "src/main/resources/static/img/message/";
        String absolutePath = new File("").getAbsolutePath() + "/" + relativePath;
        log.info("절대경로 메세지: {}", absolutePath);

        UUID uuid = UUID.randomUUID();

        File directory = new File(absolutePath);
        if (!directory.exists()) {
            directory.mkdirs();  // 디렉터리 생성
        }

        String messageImg = uuid.toString() + file.getOriginalFilename();
        file.transferTo(new File(absolutePath + "/" + messageImg));

        dto.setMsImg(messageImg);
        dto.setSender(novelService.getUserno());

        messageDAO.sendMessageANDfile(dto);

        Long ms_id = dto.getMsId();
        messageDAO.insertdeltemsg(ms_id);
        Map<String, Object> params = new HashMap<>();
        params.put("ms_id", ms_id);
        return ms_id;
    }

    public Long sendMessage(MessageDto dto, HttpServletRequest request) {
        dto.setSender(novelService.getUserno());

        messageDAO.sendMessage(dto);
        Long ms_id = dto.getMsId();
        messageDAO.insertdeltemsg(ms_id);
        Map<String, Object> params = new HashMap<>();
        params.put("ms_id", ms_id);
        return ms_id;
    }

    public List<MessageDto> receiverStorage(int no) {
        List<MessageDto> messages = messageDAO.receiverStorage(no);
        return getSenderName(messages);
    }

    public List<MessageDto> sentMsg() {
        List <MessageDto> messages = messageDAO.sentMsg(novelService.getUserno());
        return getSenderName(messages);
    }

    public List<MessageDto> getSenderName(List<MessageDto> messages) {
        for(MessageDto dto : messages) {
            String senderName = getSenderName(dto.getSender());
            dto.setSenderName(senderName);
        }
        return messages;
    }

    public List<MessageDto> receivedMsg() {
        List <MessageDto> messages = messageDAO.receivedMsg(novelService.getUserno());
        return getSenderName(messages);
    }

    public List<MessageDto> deletedMsg() {
        List<MessageDto> messages = messageDAO.deletedMsg(novelService.getUserno());
        return getSenderName(messages);
    }

    public MessageDto getMessage(Long msId) {
        MessageDto dto = messageDAO.getMessage(msId);
        dto.setSenderName(getSenderName(dto.getSender()));
        return dto;
    }


    public String getOriginalName(String msImg) {
        String originalFilename = msImg.substring(37); // 36 + 1
        return originalFilename;
    }

    public Resource loadFileAsResource(String msImg) {
        try {
            // 상대 경로 설정
            String relativePath = "src/main/resources/static/img/message/";
            // 현재 작업 디렉토리를 기준으로 절대 경로 생성
            String absolutePath = new File("").getAbsolutePath() + File.separator + relativePath;

            // 디렉토리 확인 및 생성
            File directory = new File(absolutePath);
            if (!directory.exists()) {
                directory.mkdirs(); // 디렉터리 생성
            }
            /* 파일이 저장된 경로를 다시 불러올 때 저장된 경로를 정확하게 가져옵니다.
            Path fileStorageLocation = Paths.get("c:" + File.separator + "Penmine" + File.separator + "Penmine"
                    + File.separator + "src" + File.separator + "main" + File.separator + "resources"
                    + File.separator + "static" + File.separator + "img" + File.separator + "message").toAbsolutePath().normalize();
            */
            // 파일 경로를 해결하고 정규화하여 로드할 파일의 전체 경로를 설정합니다.
            Path filePath = Paths.get(absolutePath).resolve(msImg).normalize();

            // 해당 파일이 존재하는지 확인
            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;  // 파일이 존재하면 리턴
            } else {
                throw new RuntimeException("파일을 찾을 수 없습니다. " + msImg);
            }
        } catch (MalformedURLException e) {
            throw new RuntimeException("파일을 찾을 수 없습니다. " + msImg, e);
        }
    }

    public int getNo(){
        return novelService.getUserno();
    }

    public Integer updateRead(int messageId) {
        int no = getNo();
        Integer isUpdated = messageDAO.updateRead(messageId,no);
        return isUpdated;
    }

    public int getNoReadMsg(int userid) {
        return messageDAO.getNoReadMsg(userid);
    }

    @Transactional
    public int deleteMessages(List<Integer> msIds) {
        int no = getNo();
        int totalDeleted = 0;
        for(Integer msId : msIds) {
            totalDeleted += messageDAO.deleteMsg(msId,no);
        }
        return totalDeleted;
    }
    @Transactional
    public Integer realdeleteMessages(List<Integer> msIds) {
        int no = getNo();
        int totalDeleted = 0;
        for(Integer msId : msIds) {
            totalDeleted += messageDAO.realdeleteMsg(msId,no);
        }
        return totalDeleted;
    }

    public Integer readMessages(List<Integer> msIds) {
        int no = getNo();
        int totalReaded = 0;
        for(Integer msId : msIds) {
            totalReaded += messageDAO.readedMsg(msId,no);
        }
        return totalReaded;
    }


}
