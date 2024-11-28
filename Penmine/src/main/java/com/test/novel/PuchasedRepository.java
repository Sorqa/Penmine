package com.test.novel;

import com.test.users.Savescript;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PuchasedRepository extends JpaRepository<Puchased, Long> {
    @Query("SELECT p.epId FROM Puchased p WHERE p.userNo = :userNo")
    List<Integer> findEpIdByUserNo(@Param("userNo") int userNo);

    List<Puchased> findAllByUserNo(@Param("userNo") int userNo);
}
