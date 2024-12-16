package com.test.chat;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ChatRepository extends JpaRepository<ChatVO, Long> {
    @Query("SELECT c FROM ChatVO c WHERE c.chatRoom.id = :chatRoomId AND c.timestamp BETWEEN :startOfDay AND :endOfDay ORDER BY c.timestamp ASC")
    List<ChatVO> findByChatRoomIdAndToday(@Param("chatRoomId") Long chatRoomId, @Param("startOfDay") LocalDateTime startOfDay,
                                          @Param("endOfDay") LocalDateTime endOfDay);

}
