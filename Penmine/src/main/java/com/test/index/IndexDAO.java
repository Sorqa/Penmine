package com.test.index;

import com.test.novel.NovelVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
@Slf4j
@Repository
public class IndexDAO {
    @Autowired
    IndexMapper indexMapper;

    public List<NovelVO> top5Views() {
        return indexMapper.top5Views();
    }

    public String getNicknameByEmail(String email) {
        return indexMapper.getNicknameByEmail(email);
    }

    public int getUserno(String userid) {
        return indexMapper.getUserno(userid);
    }

    public int getUsernoByEmail(String email) {
        return indexMapper.getUsernoByEmail(email);
    }

    public int getNotRead(int no) {
        return indexMapper.getNotRead(no);
    }
}
