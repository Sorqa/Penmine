package com.test.message;

import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface MessageMapper {

    void sendMessageANDfile(MessageDto dto);

    void sendMessage(MessageDto dto);

    String getSenderName(int sender);

    int getSenderNo(String receiver);

    List<MessageDto> receiverStorage(int no);

    List<MessageDto> sentMsg(int no);

    List<MessageDto> deletedMsg(int userno);

    String getReceiverName(int receiver);

    MessageDto getMessage(Long msId);
}
