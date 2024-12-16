package com.test.users;

import com.test.chat.ChatVO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SaveRepository extends JpaRepository<Savescript, Long> {

    List<Savescript> findByNvIdAndUserNoOrderByEpIdAsc(int nvId, int userNo);

    Optional<Savescript> findByNvIdAndUserNoAndEpIdAndText(int nvId, int userno, int epId, String text);
}
