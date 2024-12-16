package com.test.users;

import com.test.novel.CommentDTO;
import com.test.novel.CommentVO;
import com.test.novel.NovelVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.RestTemplate;

import java.sql.Date;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Map;

@Slf4j
@Repository
public class UserDAO {
    @Autowired
    UserMapper userMapper;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final RestTemplate restTemplate;

    @Autowired
    @Lazy
    public UserDAO(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public UserVO getUserByID(String username) {
        return userMapper.findByID(username);
    }

    // users 테이블에 사용자 정보 저장
    public void insertUser(UserVO userVO) {
        String sql = "INSERT INTO users (userno, USERID, PASSWORD, USERNAME, NICKNAME, GENDER, BIRTH, CONTACT, EMAIL, SIGNUP_DATE, enabled) " +
                "VALUES (USERS_SEQ.NEXTVAL, ?, ?, ?, ?, ?, ?, ?, ?, SYSDATE, 1)";

        jdbcTemplate.update(sql,
                userVO.getUserid(),
                userVO.getPassword(),
                userVO.getUsername(),
                userVO.getNickname(),
                userVO.getGender(),
                userVO.getBirth(),
                userVO.getContact(),
                userVO.getEmail());
    }

    public int getUsernoByUserid(String userid) {
        String sql = "SELECT userno FROM users WHERE userid = ?";
        return jdbcTemplate.queryForObject(sql, Integer.class, userid);
    }

    public void insertAuthority(String userid, String authority) {
        // userid를 기반으로 userno 조회
        int userno = getUsernoByUserid(userid);

        // 조회한 userno로 authorities 테이블에 권한 추가
        String sql = "INSERT INTO authorities (userno, authority) VALUES (?, ?)";
        jdbcTemplate.update(sql, userno, authority);
    }

    public String getNickname(String userid) {
        try {
            return jdbcTemplate.queryForObject("SELECT nickname FROM users WHERE userid = ?", new Object[]{userid}, String.class);
        } catch (EmptyResultDataAccessException e) {
            return null; // 또는 기본값 반환
        }
    }


    public List<NovelVO> getSubscribedNovels(int viewerUserno, int profileUserno) {
        String sql = "SELECT nv.nv_id, nv.nv_title, nv.nv_desc, nv.cover_path, nv.updated_at, nv.is_adult, nv.is_secret, " +
                "u.nickname, " +
                "(SELECT COUNT(*) FROM novel_subscribe WHERE nv_id = nv.nv_id) AS subscribeCount, " +
                "COALESCE((SELECT 1 FROM novel_subscribe WHERE userno = ? AND nv_id = nv.nv_id), 0) AS isSubscribed, " +
                "COALESCE(SUM(lk.likeCount), 0) AS likeCount, " +
                "COALESCE(SUM(co.commentCount), 0) AS commentCount, " +
                "COALESCE(SUM(ev.ep_views), 0) AS totalViews, " +
                "ROUND(COALESCE(ra.totalRating, 0), 2) AS totalRating "+
                "FROM novels nv " +
                "JOIN users u ON nv.userno = u.userno " +
                "LEFT JOIN episode ev ON nv.nv_id = ev.nv_id " +
                "LEFT JOIN (SELECT ep_id, COUNT(*) AS likeCount FROM ep_likes GROUP BY ep_id) lk ON ev.ep_id = lk.ep_id " +
                "LEFT JOIN (SELECT ep_id, COUNT(*) AS commentCount FROM comments GROUP BY ep_id) co ON ev.ep_id = co.ep_id " +
                "LEFT JOIN (SELECT nv_id, SUM(rating) / NULLIF(COUNT(rating), 0) AS totalRating FROM ratings GROUP BY nv_id) ra ON nv.nv_id = ra.nv_id " +
                "WHERE nv.is_secret = 0 AND nv.nv_id IN (SELECT nv_id FROM novel_subscribe WHERE userno = ?) " + // profileUserno의 구독 소설만 가져옴
                "GROUP BY nv.nv_id, nv.nv_title, nv.nv_desc, nv.cover_path, nv.updated_at, nv.is_adult, nv.is_secret, u.nickname,  ra.totalRating " +
                "ORDER BY (SELECT MAX(ep_date) FROM episode WHERE nv_id = nv.nv_id) DESC ";

        List<NovelVO> list = jdbcTemplate.query(sql, new Object[]{viewerUserno, profileUserno}, (rs, i) ->
                new NovelVO(
                        rs.getInt("nv_id"),
                        rs.getString("nv_title"),
                        rs.getString("nv_desc"),
                        rs.getString("nickname"),
                        rs.getDate("updated_at"),
                        rs.getInt("is_adult"),
                        rs.getInt("is_secret"),
                        rs.getString("cover_path"),
                        rs.getInt("subscribeCount"),
                        rs.getInt("isSubscribed"),
                        rs.getInt("likeCount"),
                        rs.getInt("commentCount"),
                        rs.getInt("totalViews"),
                        rs.getFloat("totalRating")
                )
        );

        return list;
    }




    public List<CommentDTO> getCommentsByUser(int viewerUserno, int profileUserno) {
        String sql = "SELECT c.comment_id AS commentId, c.ep_id, c.comment_contents AS commentContents, " +
                "       c.created_at AS createdAt, u.nickname, u.userid AS userId, " + // userno 추가
                "       COALESCE(l.is_liked, 0) AS isLiked, " +
                "       (SELECT COUNT(*) FROM comment_likes cl WHERE cl.comment_id = c.comment_id) AS likeCount, " +
                "       (SELECT COUNT(*) FROM comments r WHERE r.parent_comment_id = c.comment_id) AS replyCount " +
                "FROM comments c " +
                "LEFT JOIN users u ON c.userno = u.userno " +
                "LEFT JOIN (SELECT comment_id, 1 AS is_liked FROM comment_likes WHERE userno = ?) l " +
                "ON c.comment_id = l.comment_id " +
                "WHERE c.userno = ? ORDER BY c.created_at DESC ";

        List<CommentDTO> comments = jdbcTemplate.query(sql, new Object[]{viewerUserno, profileUserno}, (rs, rowNum) -> {
            CommentDTO comment = new CommentDTO();
            comment.setCommentId(rs.getInt("commentId"));
            comment.setEpId(rs.getInt("ep_id"));
            comment.setCommentContents(rs.getString("commentContents"));
            comment.setCreatedAt(rs.getDate("createdAt"));
            comment.setNickname(rs.getString("nickname"));
            comment.setIsLiked(rs.getInt("isLiked"));
            comment.setLikeCount(rs.getInt("likeCount"));
            comment.setReplyCount(rs.getInt("replyCount"));
            comment.setUserId(rs.getString("userId")); // userId 설정
            return comment;
        });


        return comments;
    }




    public List<NovelVO> getNovelsByAuthor(int viewerUserno, int profileUserno) {
        String sql = "SELECT nv.nv_id, nv.nv_title, nv.nv_desc, nv.cover_path, nv.updated_at, nv.is_adult, nv.is_secret, " +
                "u.nickname, " +
                "(SELECT COUNT(*) FROM novel_subscribe WHERE nv_id = nv.nv_id) AS subscribeCount, " +
                "COALESCE((SELECT 1 FROM novel_subscribe WHERE userno = ? AND nv_id = nv.nv_id), 0) AS isSubscribed, " +
                "COALESCE(SUM(lk.likeCount), 0) AS likeCount, " +
                "COALESCE(SUM(co.commentCount), 0) AS commentCount, " +
                "COALESCE(SUM(ev.ep_views), 0) AS totalViews, " +
                "ROUND(COALESCE(ra.totalRating, 0), 2) AS totalRating " +
                "FROM novels nv " +
                "JOIN users u ON nv.userno = u.userno " +
                "LEFT JOIN episode ev ON nv.nv_id = ev.nv_id " +
                "LEFT JOIN (SELECT ep_id, COUNT(*) AS likeCount FROM ep_likes GROUP BY ep_id) lk ON ev.ep_id = lk.ep_id " +
                "LEFT JOIN (SELECT ep_id, COUNT(*) AS commentCount FROM comments GROUP BY ep_id) co ON ev.ep_id = co.ep_id " +
                "LEFT JOIN (SELECT nv_id, SUM(rating) / NULLIF(COUNT(rating), 0) AS totalRating FROM ratings GROUP BY nv_id) ra ON nv.nv_id = ra.nv_id "+
                "WHERE nv.userno = ? AND nv.is_secret = 0 " +
                "GROUP BY nv.nv_id, nv.nv_title, nv.nv_desc, nv.cover_path, nv.updated_at, nv.is_adult, nv.is_secret, u.nickname, ra.totalRating " +
                "ORDER BY (SELECT MAX(ep_date) FROM episode WHERE nv_id = nv.nv_id) DESC";

        List<NovelVO> list = jdbcTemplate.query(sql, new Object[]{viewerUserno, profileUserno}, (rs, i) ->
                new NovelVO(
                        rs.getInt("nv_id"),
                        rs.getString("nv_title"),
                        rs.getString("nv_desc"),
                        rs.getString("nickname"),
                        rs.getDate("updated_at"),
                        rs.getInt("is_adult"),
                        rs.getInt("is_secret"),
                        rs.getString("cover_path"),
                        rs.getInt("subscribeCount"),
                        rs.getInt("isSubscribed"),
                        rs.getInt("likeCount"),
                        rs.getInt("commentCount"),
                        rs.getInt("totalViews"),
                        rs.getFloat("totalRating")
                )
        );

        return list;
    }


    public Integer getUserno(String nickname) {
        String sql = "SELECT userno FROM users WHERE nickname = ?";
        return jdbcTemplate.queryForObject(sql, Integer.class, nickname);
    }

    public int scanNameAndEmail(String username, String email) {
        return userMapper.scanNameAndEmail(username,email);
    }

    public UserVO getUserByNameAndEmail(String username, String email) {
        return userMapper.getUserByNameAndEmail(username,email);
    }

    public Integer scanID(String id) {
        return userMapper.scanID(id);
    }

    public Integer updatepwdByID(String encodedPwd, String savedUserId) {
        return userMapper.updatepwdByID(encodedPwd,savedUserId);
    }

    public String getNicknameByNo(int userno) {
        return userMapper.getNicknameByNo(userno);
    }


    public void updateAdult(int no) {
        String sql = "UPDATE users SET is_adult = 1 WHERE userno = ?";
        jdbcTemplate.update(sql,no);
    }

    public void insertGroup(int no, Date birth, int gender, List<Integer> genres) {
        LocalDate birthDate = birth.toLocalDate();
        LocalDate currentDate = LocalDate.now();

        // 나이 계산
        int age = Period.between(birthDate, currentDate).getYears();

        int groupid = getgroupId(age,gender,genres);
        insertgroupid(no,groupid);
    }

    private void insertgroupid(int no, int groupid) {
        String sql = "INSERT INTO user_cluster(userno,cluster_id) VALUES(?,?)";
        jdbcTemplate.update(sql,no,groupid);
    }

    public Integer getgroupId(int age, int gender, List<Integer> genres) {
        String genresPath = String.join("/",
                genres.stream()
                        .map(String::valueOf) // Integer를 String으로 변환
                        .toArray(String[]::new)
        );

        //String url = "http://15.156.6.109:8080/userCluster/" + age + "/" + gender;
        String url = "http://15.156.6.109:8080/userCluster/" + age + "/" + gender + "/" + genresPath;

        log.info("url:{}",url);
        ResponseEntity<Map<String, List<Integer>>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<Map<String, List<Integer>>>() {}
        );

        List<Integer> clusterList =  response.getBody().get("cluster");
        Integer groupId = (clusterList != null && !clusterList.isEmpty()) ? clusterList.get(0) : null;

        System.out.println("Status Code: " + response.getStatusCodeValue());
        System.out.println("Response Body: " + response.getBody());
        log.info("Response Body:{} ",groupId);

        return groupId;
    }
}
