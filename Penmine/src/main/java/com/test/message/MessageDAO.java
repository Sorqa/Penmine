package com.test.message;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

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

    public String getSenderName(int receiver) {
        return mapper.getSenderName(receiver);
    }

    public int getSenderNo(String receiver) {
        return mapper.getSenderNo(receiver);
    }
}
