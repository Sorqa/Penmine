package com.test.message;

import com.test.novel.NovelService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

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

    public Long sendMessageANDfile(MessageDto dto, MultipartFile file, HttpServletRequest request) throws IOException {
        // 파일 저장 로직
        String fpath = "c:" + File.separator + "Penmine" + File.separator + "Penmine"
                + File.separator + "src" + File.separator + "main" + File.separator + "resources" + File.separator + "static" + File.separator + "img" + File.separator + "message";
        UUID uuid = UUID.randomUUID();
        String messageImg = uuid.toString() + file.getOriginalFilename();
        file.transferTo(new File(fpath + "/" + messageImg));

        dto.setMsImg(messageImg);
        dto.setSender(novelService.getUserno());

        messageDAO.sendMessageANDfile(dto);
        log.info("디토확인",dto);
        Long ms_id = dto.getMsId();

        Map<String, Object> params = new HashMap<>();
        params.put("ms_id", ms_id);
        return ms_id;
    }

    public Long sendMessage(MessageDto dto, HttpServletRequest request) {
        dto.setSender(novelService.getUserno());

        messageDAO.sendMessage(dto);
        Long ms_id = dto.getMsId();

        Map<String, Object> params = new HashMap<>();
        params.put("ms_id", ms_id);
        return ms_id;
    }


}
