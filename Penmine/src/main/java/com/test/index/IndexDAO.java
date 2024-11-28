package com.test.index;

import com.test.novel.NovelVO;
import com.test.users.UserVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Repository
public class IndexDAO {
    @Autowired
    IndexMapper indexMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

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

    public List<NovelVO> subNovelList(int no) {
        return indexMapper.getSubNovelList(no);
    }

    public List<Map<Integer, Integer>> subNovelEP(List<NovelVO> nlist) {
        List<Integer> nvIds = nlist.stream()
                .map(NovelVO::getNv_id)
                .collect(Collectors.toList());
        if(nvIds.size() > 0) {
            return indexMapper.getEpIds(nvIds);
        }
        return null;
    }

    public List<NovelVO> getNovelListByid(List<Integer> recommendlist, int no) {
        return indexMapper.getNovelListByid(recommendlist,no);
    }

    public void insertRecommend(int n,List<Integer> recommendlist) {
        indexMapper.insertRecommend(n,recommendlist);
    }

    public List<NovelVO> getNovelListByno(int no) {
        return indexMapper.getNovelListByno(no);
    }

    public List<Integer> getViewNvlistByno(int no) {
        String sql = "SELECT nv_id FROM view_history WHERE userno = ? ";

        return jdbcTemplate.query(
                sql,
                new Object[]{no},
                (rs, rowNum) -> rs.getInt("nv_id") // RowMapper 구현
        );
    }

    public String getUserByno(int no) {
        String sql = "SELECT nickname FROM users WHERE userno = ? ";
        return jdbcTemplate.queryForObject(sql,String.class,no);
    }

    public int getnoBynick(String nickname) {
        String sql = "SELECT userno FROM users WHERE nickname = ? ";
        return jdbcTemplate.queryForObject(sql,Integer.class,nickname);
    }
}
