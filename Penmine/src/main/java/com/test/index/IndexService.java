package com.test.index;

import com.test.novel.NovelVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class IndexService {
    @Autowired
    IndexDAO indexDAO;

    public List<NovelVO> top5Views() {
        List<NovelVO> list = indexDAO.top5Views();
        return list;
    }

    public String getNicknameByEmail(String email) {
        return indexDAO.getNicknameByEmail(email);
    }

    public int getUserno(String userid) {
        return indexDAO.getUserno(userid);
    }

    public int getUsernoByEmail(String email) {
        return indexDAO.getUsernoByEmail(email);
    }

    public int getNotRead(int no) {
        return indexDAO.getNotRead(no);
    }

    public List<NovelVO> subNovel(int no) {
        return indexDAO.subNovelList(no);
    }

    public List<Map<Integer, Integer>> subNovelEP(List<NovelVO> nlist) {
        return indexDAO.subNovelEP(nlist);
    }
}
