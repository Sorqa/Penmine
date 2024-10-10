package com.test.message;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MessageMapper {

    void sendMessageANDfile(MessageDto dto);

    void sendMessage(MessageDto dto);

    String getSenderName(int receiver);

    int getSenderNo(String receiver);
}
