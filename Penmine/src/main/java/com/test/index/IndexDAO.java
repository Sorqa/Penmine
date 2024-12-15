package com.test.index;

import com.test.novel.NovelVO;
import com.test.users.UserVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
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


    public Map<String, Integer> machingtitleEpid(Integer epId) {
        // SQL 쿼리 작성
        String sql = "WITH ranked_episodes AS (\n" +
                "    SELECT ep.nv_id,\n" +
                "           ep.ep_id,\n" +
                "           nv.nv_title,\n" +
                "           ROW_NUMBER() OVER (PARTITION BY ep.nv_id ORDER BY ep.ep_id ASC) AS row_num\n" +
                "    FROM episode ep\n" +
                "    JOIN novels nv ON ep.nv_id = nv.nv_id\n" +
                "    WHERE ep.ep_id <= ?\n" +
                ")\n" +
                "SELECT nv.nv_title, \n" +
                "       re.row_num\n" +
                "FROM ranked_episodes re\n" +
                "JOIN novels nv ON re.nv_id = nv.nv_id\n" +
                "WHERE re.ep_id = ?";

        // 결과를 담을 Map 객체 생성
        // 결과를 담을 Map 객체 생성
        Map<String, Integer> resultMap = jdbcTemplate.query(sql, new Object[]{epId, epId}, rs -> {
            Map<String, Integer> map = new HashMap<>();
            while (rs.next()) {
                map.put(rs.getString("nv_title"), rs.getInt("row_num")); // row_num을 가져와서 map에 저장
            }
            return map;
        });

        return resultMap; // 반환값 설정
    }


    public int getClusterId(int no) {
        String sql = "SELECT cluster_id FROM user_cluster WHERE userno = ?";
        return jdbcTemplate.queryForObject(sql,Integer.class,no);
    }

    public List<NovelVO> top6Views() {
        return indexMapper.top6Views();
    }

    public List<NovelVO> top6Likes() {
        return indexMapper.top6Likes();
    }

    public List<NovelVO> top6Ratings() {
        return indexMapper.top6Ratings();
    }

    public List<Integer> getnvidByview(Integer userno) {
        List<Integer> nvIds = indexMapper.getnvidByview(userno);
        return (nvIds != null) ? nvIds : new ArrayList<>(); // null일 경우 빈 리스트 반환
    }

    public List<Integer> getUsernoListBygroupid(int clusteid) {
        String sql = "SELECT userno FROM user_cluster WHERE cluster_id = ?";
        return jdbcTemplate.query(sql, new Object[]{clusteid}, (rs, rowNum) -> rs.getInt("userno"));
    }

    public List<Integer> getRandomnvid() {
        String sql = "SELECT nv_id FROM( SELECT nv_id FROM novels ORDER BY DBMS_RANDOM.VALUE) WHERE ROWNUM <= 20";
        return jdbcTemplate.query(sql, (rs, rowNum) -> rs.getInt("nv_id"));
    }
}
