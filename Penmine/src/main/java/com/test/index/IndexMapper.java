package com.test.index;

import com.test.novel.NovelVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;
@Mapper
@Repository
public interface IndexMapper {
    List<NovelVO> top5Views();

    String getNicknameByEmail(String email);

    int getUserno(String userid);

    int getUsernoByEmail(String email);

    int getNotRead(int no);
}
