package com.test.index;

import org.apache.ibatis.annotations.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecommendRepository extends JpaRepository<Recommend, Integer> {
    @Query("SELECT r.nvId FROM Recommend r WHERE r.userNo = :userNo")
    List<Integer> findNvIdsByUserNo(@Param("userNo") int userNo);
}
