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

    int updateRead(int messageId, int no);

    Integer okread(int messageId, int no);

    int getNoReadMsg(int userid);

    int updateDelete(Integer msId, int no);

    int insertrealdeletemsg(Integer msId, int no);

    Integer getdeleteCount(Integer msId);

    int updaterealdeltemsg(Integer msId, int no);

    void insertdeltemsg(Long msId);



}
