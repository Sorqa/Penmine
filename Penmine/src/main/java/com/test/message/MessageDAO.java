package com.test.message;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class MessageDAO {
    @Autowired
    MessageMapper mapper;

    public void sendMessageANDfile(MessageDto dto) {
        mapper.sendMessageANDfile(dto);
    }

    public void sendMessage(MessageDto dto) {
        mapper.sendMessage(dto);
    }

    public String getSenderName(int sender) {
        return mapper.getSenderName(sender);
    }

    public int getSenderNo(String receiver) {
        return mapper.getSenderNo(receiver);
    }

    public List<MessageDto> receiverStorage(int no) {
        return mapper.receiverStorage(no);
    }

    public List<MessageDto> sentMsg(int no) {
        return mapper.sentMsg(no);
    }

    public List<MessageDto> receivedMsg(int no) {
        return mapper.receiverStorage(no);
    }

    public List<MessageDto> deletedMsg(int userno) {
        return mapper.deletedMsg(userno);
    }

    public MessageDto getMessage(Long msId) {
        MessageDto dto = mapper.getMessage(msId);
        dto.setReceiverName(getReceiverName(dto.getReceiver()));
        return dto;
    }

    public String getReceiverName(int receiver){
        return mapper.getReceiverName(receiver);
    }
}
