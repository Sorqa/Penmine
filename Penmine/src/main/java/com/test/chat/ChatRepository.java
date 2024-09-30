package com.test.chat;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatRepository extends JpaRepository<ChatVO, Long> {
    @Query("SELECT c FROM ChatVO c WHERE c.chatRoom.id = :chatRoomId ORDER BY c.timestamp ASC")
    List<ChatVO> findByChatRoomId(@Param("chatRoomId") Long chatRoomId);
}
