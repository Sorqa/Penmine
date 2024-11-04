package com.test.users;

import com.test.chat.ChatVO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SaveRepository extends JpaRepository<Savescript, Long> {
    Optional<Savescript> findByNvIdAndUserNo(int nvId, int userno);
}
