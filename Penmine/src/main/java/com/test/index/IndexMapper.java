package com.test.index;

import com.test.novel.NovelVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
@Repository
public interface IndexMapper {
    List<NovelVO> top5Views();

    String getNicknameByEmail(String email);

    int getUserno(String userid);

    int getUsernoByEmail(String email);

    int getNotRead(int no);

    List<NovelVO> getSubNovelList(int no);

    List<Map<Integer, Integer>> getEpIds(List<Integer> nvIds);

    List<NovelVO> getNovelListByid(List<Integer> recommendlist, int no);

    void insertRecommend(@Param("n") int n, @Param("recommendlist") List<Integer> recommendlist);

    List<NovelVO> getNovelListByno(int no);

    List<NovelVO> top6Views();

    List<NovelVO> top6Likes();

    List<NovelVO> top6Ratings();

    List<Integer> getnvidByview(Integer userno);
}
