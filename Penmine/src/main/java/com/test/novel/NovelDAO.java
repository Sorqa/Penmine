package com.test.novel;

import com.test.users.UserVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
@Slf4j
@Repository
public class NovelDAO {
    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private NovelMapper novelMapper;

    public int addNovel(NovelVO nv) {
        String sql = "INSERT INTO novels (nv_id, nv_title, nv_desc, userno, created_at, updated_at, is_adult, is_secret, cover_path)"
                + "VALUES(NV_SEQ.NEXTVAL, ?, ?, ?, SYSDATE, SYSDATE, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(conn-> {
            PreparedStatement pstmt;
            pstmt = conn.prepareStatement(sql, new String[] {"nv_id"});
            pstmt.setString(1, nv.getNv_title());
            pstmt.setString(2, nv.getNv_desc());
            pstmt.setInt(3, nv.getUserno());
            pstmt.setInt(4, nv.getIs_adult());
            pstmt.setInt(5, nv.getIs_secret());
            pstmt.setString(6, nv.getCover_path());
            return pstmt;
        }, keyHolder);

        String sql2 = "INSERT INTO nvctg_list (nv_id, nvctg_id)"
                + "VALUES (? , (SELECT nvctg_id FROM nvctg WHERE nvctg_name = ? ))";
        jdbcTemplate.update(sql2, keyHolder.getKey().intValue(), nv.getNvctg_name());

        for (String tagName : nv.getNvtag_name()) {
            String sqlInsertNvtagList = "INSERT INTO nvtag_list (nv_id, nvtag_id) VALUES (?, ?)";
            jdbcTemplate.update(sqlInsertNvtagList, keyHolder.getKey().intValue(), getOrCreateTagId(tagName));
        } return keyHolder.getKey().intValue();
    }

    private Integer getOrCreateTagId(String tagName) {
        Integer nvtag_id = null;
        String sqlCheckTagExists = "SELECT nvtag_id FROM nvtag WHERE nvtag_name = ?";

        try {
            nvtag_id = jdbcTemplate.queryForObject(sqlCheckTagExists, Integer.class, tagName);
        } catch (EmptyResultDataAccessException e) {
            String sqlCreateTag = "INSERT INTO nvtag (nvtag_id, nvtag_name) VALUES (nvtag_seq.NEXTVAL, ?)";
            KeyHolder tagKeyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(conn -> {
                PreparedStatement pstmt = conn.prepareStatement(sqlCreateTag, new String[] {"nvtag_id"});
                pstmt.setString(1, tagName);
                return pstmt;
            }, tagKeyHolder);
            nvtag_id = tagKeyHolder.getKey().intValue();
        } return nvtag_id;
    }

    /* public List<NovelVO> getList() {
         String sql = "SELECT * FROM novels nv JOIN users u ON nv.userno = u.userno WHERE is_secret = 0";
         List<NovelVO> list = jdbcTemplate.query(sql, (rs, i) ->
                 new NovelVO(rs.getInt("nv_id"), rs.getString("nv_title"), rs.getString("nv_desc"), rs.getString("nickname"), rs.getDate("updated_at"), rs.getInt("is_adult"), rs.getInt("is_secret"), rs.getString("cover_path")));
         return list;
     }*/
    public List<NovelVO> getList(int userno) {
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
                "LEFT JOIN (\n" +
                "            SELECT nv_id, SUM(rating) / NULLIF(COUNT(rating), 0) AS totalRating\n" +
                "            FROM ratings\n" +
                "            GROUP BY nv_id\n" +
                "        ) ra ON nv.nv_id = ra.nv_id " +
                "WHERE nv.is_secret = 0 " +
                "GROUP BY nv.nv_id, nv.nv_title, nv.nv_desc, nv.cover_path, nv.updated_at, nv.is_adult, nv.is_secret, u.nickname, ra.totalRating  " +
                "ORDER BY nv.nv_id DESC";

        List<NovelVO> list = jdbcTemplate.query(sql, new Object[]{userno}, (rs, i) ->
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



    public NovelVO getNovel(int nv_id, int userno) {
        String sql = "SELECT nv.nv_id, nv.nv_title, nv.nv_desc, nv.cover_path, nv.updated_at, nv.is_adult, nv.is_secret, \n" +
                "    u.nickname, nv.end, \n" +
                "    (SELECT COUNT(*) FROM novel_subscribe WHERE nv_id = nv.nv_id) AS subscribeCount, \n" +
                "    COALESCE((SELECT 1 FROM novel_subscribe WHERE userno = ? AND nv_id = nv.nv_id), 0) AS isSubscribed, \n" +
                "    COALESCE(SUM(ra.rating), 0) / NULLIF(COUNT(ra.rating), 0) AS totalRating \n" +
                "FROM novels nv \n" +
                "JOIN users u ON nv.userno = u.userno \n" +
                "LEFT JOIN ratings ra ON nv.nv_id = ra.nv_id \n" +
                "WHERE nv.nv_id = ?\n" +
                "GROUP BY nv.nv_id, nv.nv_title, nv.nv_desc, nv.cover_path, nv.updated_at, nv.is_adult, nv.is_secret, u.nickname," +
                "nv.end";

        NovelVO nv = jdbcTemplate.queryForObject(sql, (rs, i) -> {
            return new NovelVO(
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
                    rs.getFloat("totalRating"),
                    rs.getInt("end")
            );
        }, userno, nv_id);


        String sqlGetCtg = "SELECT nt.nvctg_name FROM nvctg nt " +
                "JOIN nvctg_list nvl ON  nt.nvctg_id = nvl.nvctg_id " +
                "JOIN novels nv ON nv.nv_id = nvl.nv_id " +
                "WHERE nv.nv_id = ?";
        String ctg = jdbcTemplate.queryForObject(sqlGetCtg, String.class, nv_id);

        String sqlGetTags = "SELECT nt.nvtag_name FROM nvtag nt \n" +
                "JOIN nvtag_list nvl ON  nt.nvtag_id = nvl.nvtag_id\n" +
                "JOIN novels nv ON nv.nv_id = nvl.nv_id \n" +
                "WHERE nv.nv_id = ?";
        List<String> tagsList = jdbcTemplate.query(sqlGetTags, new Object[]{nv_id},
                (rs, rowNum) -> rs.getString("NVTAG_NAME"));
        String[] tags = tagsList.toArray(new String[0]);

        // 쿼리 실행 및 Map<String, Object> 반환
        String sqlEpStats = "SELECT ev.nv_id, " +
                "COALESCE(SUM(lk.likeCount), 0) AS likeCount, " +
                "COALESCE(SUM(co.commentCount), 0) AS commentCount, " +
                "COALESCE(SUM(ev.ep_views), 0) AS totalViews " +
                "FROM episode ev " +
                "LEFT JOIN (SELECT ep_id, COUNT(*) AS likeCount FROM ep_likes GROUP BY ep_id) lk ON ev.ep_id = lk.ep_id " +
                "LEFT JOIN (SELECT ep_id, COUNT(*) AS commentCount FROM comments WHERE enabled = 1 GROUP BY ep_id) co ON ev.ep_id = co.ep_id " +
                "WHERE ev.nv_id = ? " +
                "GROUP BY ev.nv_id";

        Map<String, Object> epStats;
        try {
            epStats = jdbcTemplate.queryForMap(sqlEpStats, nv_id);
        } catch (EmptyResultDataAccessException e) {
            // 결과가 없을 경우 빈 Map으로 초기화
            epStats = new HashMap<>();
        }

// Map에서 값을 추출하고 변환
        int likeCount = 0;
        int commentCount = 0;
        int totalViews = 0;

        if (epStats.get("likeCount") != null) {
            likeCount = ((Number) epStats.get("likeCount")).intValue();
        }
        if (epStats.get("commentCount") != null) {
            commentCount = ((Number) epStats.get("commentCount")).intValue();
        }
        if (epStats.get("totalViews") != null) {
            totalViews = ((Number) epStats.get("totalViews")).intValue();
        }

// 소설 정보에 에피소드 통계 추가
        nv.setLikeCount(likeCount);
        nv.setCommentCount(commentCount);
        nv.setTotalViews(totalViews);

        nv.setNvctg_name(ctg);
        nv.setNvtag_name(tags);

        return nv;
    }

    public NovelVO novelDetails(int novelId) {
        String sql = "SELECT * FROM novels WHERE nv_id = ?";
        /*Emp e = jdbcTemplate.queryForObject(sql, (rs, i) ->
                new Emp(rs.getInt("EMPNO"), rs.getString("ENAME"), rs.getString("JOB"), rs.getInt("SAL"), rs.getDate("HIREDATE")), empno);
        return e;*/
        return null;
    }

    public boolean novelUpdate(int novelId) {
        return false;
    }

    public boolean novelDelete(int novelId) {
        return false;
    }

    public List<EpisodeVO> getEpList(int nv_id) {
        String sql = "SELECT ev.ep_id, ev.ep_title, ev.ep_contents, ev.ep_date, ev.ep_views, " +
                "COUNT(co.ep_id) AS commentCount " +
                "FROM episode ev " +
                "LEFT JOIN comments co ON ev.ep_id = co.ep_id AND co.enabled = 1 " +
                "JOIN Novels nv ON ev.nv_id = nv.nv_id " +
                "WHERE nv.nv_id = ?  " +
                "GROUP BY ev.ep_id, ev.ep_title, ev.ep_contents, ev.ep_date, ev.ep_views " +
                "ORDER BY ev.ep_id DESC";

        List<EpisodeVO> list = jdbcTemplate.query(sql, (rs, i) ->
                new EpisodeVO(
                        rs.getInt("ep_id"),
                        rs.getString("ep_title"),
                        rs.getString("ep_contents"),
                        rs.getDate("ep_date"),
                        rs.getInt("ep_views"),
                        rs.getInt("commentCount") // 댓글 수 추가
                ), nv_id);

        return list;
    }


    public EpisodeVO getEp(int ep_id, int userno) {
        String sql = "SELECT ep.ep_id, ep.nv_id, ep.ep_title, ep.ep_contents, ep.ep_date, ep.ep_views, \n" +
                "       COALESCE(l.is_liked, 0) AS is_liked, \n" +
                "       (SELECT COUNT(*) FROM ep_likes el WHERE el.ep_id = ep.ep_id) AS like_count, \n" +
                "       (SELECT rating FROM ratings ra WHERE ra.ep_id = ep.ep_id AND ra.userno = ?) AS rating \n" +
                "FROM episode ep \n" +
                "LEFT JOIN (SELECT ep_id, 1 AS is_liked FROM ep_likes WHERE userno = ?) l \n" +
                "ON l.ep_id = ep.ep_id\n" +
                "WHERE ep.ep_id = ?";

        EpisodeVO ev = jdbcTemplate.queryForObject(sql, (rs, i) ->
                new EpisodeVO(
                        rs.getInt("ep_id"),
                        rs.getInt("nv_id"),
                        rs.getString("ep_title"),
                        rs.getString("ep_contents"),
                        rs.getDate("ep_date"),
                        rs.getInt("ep_views"),
                        rs.getInt("is_liked"),
                        rs.getInt("like_count"),
                        rs.getInt("rating")
                ), userno, userno, ep_id);
        return ev;
    }


    public int addEp(EpisodeVO ev) {
        String sql = "INSERT INTO episode (ep_id, nv_id, ep_title, ep_contents, ep_date, ep_views)"
                + "VALUES(EP_SEQ.NEXTVAL, ?, ?, ?, SYSDATE, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(conn-> {
            PreparedStatement pstmt;
            pstmt = conn.prepareStatement(sql, new String[] {"ep_id"});
            pstmt.setInt(1, ev.getNv_id());
            pstmt.setString(2, ev.getEp_title());
            pstmt.setString(3, ev.getEp_contents());
            pstmt.setInt(4, ev.getEp_views());
            return pstmt;
        }, keyHolder);
        return keyHolder.getKey().intValue();
    }

    public boolean editNovel(NovelVO nv) {
        String sql = "UPDATE novels SET is_secret = ?, is_adult = ?, nv_title = ?, " +
                "nv_desc = ?, cover_path = ?, updated_at = ?, end = ? WHERE nv_id = ?";
        int rowsAffected = jdbcTemplate.update(sql, nv.getIs_secret(), nv.getIs_adult(), nv.getNv_title(),
                nv.getNv_desc(), nv.getCover_path(), nv.getUpdated_at(),nv.getEnd(), nv.getNv_id());
        return rowsAffected > 0;
    }

    public boolean editCtg(NovelVO nv) {
        String sql = "UPDATE nvctg_list SET nvctg_id = (SELECT nvctg_id FROM nvctg WHERE nvctg_name = ? ) WHERE nv_id = ?";
        int rowsAffected = jdbcTemplate.update(sql, nv.getNvctg_name(), nv.getNv_id());
        return rowsAffected > 0;
    }

    public String getCover(int nv_id) {
        String sql = "SELECT cover_path FROM novels WHERE nv_id = ?";
        String cover_path = jdbcTemplate.queryForObject(sql, String.class, nv_id);
        return cover_path;
    }

    public void addNovelTag(int nvId, String tagName) {
        String sqlInsertNvtagList = "INSERT INTO nvtag_list (nv_id, nvtag_id) VALUES (?, ?)";
        jdbcTemplate.update(sqlInsertNvtagList, nvId, getOrCreateTagId(tagName));
    }
    public void removeNovelTag(int novelId, String tagName) {
        String sqlDeleteTag = "DELETE FROM nvtag_list WHERE nv_id = ? AND nvtag_id = (SELECT nvtag_id FROM nvtag WHERE nvtag_name = ?)";
        jdbcTemplate.update(sqlDeleteTag, novelId, tagName);
    }
    public void removeOrphanTags() {
        // 자식이 없는 태그(즉, nvtag_list 테이블에 존재하지 않는 태그)를 삭제하는 쿼리
        String sqlDeleteOrphanTags = "DELETE FROM nvtag WHERE nvtag_id NOT IN (SELECT nvtag_id FROM nvtag_list)";
        jdbcTemplate.update(sqlDeleteOrphanTags);
    }

    public boolean editEp(EpisodeVO ev) {
        System.out.println("다오");
        System.out.println(ev.getEp_contents());
        System.out.println(ev.getEp_title());
        System.out.println(ev.getEp_id());

        String sql = "UPDATE episode SET ep_title = ?, ep_contents = ? WHERE ep_id = ?";
        int rowsAffected = jdbcTemplate.update(sql, ev.getEp_title(), ev.getEp_contents(), ev.getEp_id());
        return rowsAffected > 0;
    }

    public List<CommentVO> getCommentList(int ep_id) {
        String sql = "SELECT co.comment_id, co.ep_id, co.comment_contents, co.created_at, co.is_updated, " +
                "u.nickname " +
                "FROM comments co " +
                "JOIN users u ON co.userno = u.userno " +
                "WHERE co.ep_id = ? AND co.parent_comment_id = 0";

        return jdbcTemplate.query(sql, (rs, i) ->
                new CommentVO(
                        rs.getInt("comment_id"),
                        rs.getInt("ep_id"),
                        rs.getString("comment_contents"),
                        rs.getDate("created_at"),
                        rs.getInt("is_updated"),
                        rs.getString("nickname")
                ), ep_id);
    }


    public int addComment(CommentDTO cv) {
        String sql = "INSERT INTO comments (comment_id, ep_id, userno, comment_contents, created_at, is_updated, parent_comment_id)"
                + " VALUES (COMMENT_SEQ.NEXTVAL, ?, ?, ?, SYSDATE, 0, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(conn -> {
            PreparedStatement pstmt = conn.prepareStatement(sql, new String[] {"comment_id"});
            pstmt.setInt(1, cv.getEpId());
            pstmt.setInt(2, cv.getUserno());
            pstmt.setString(3, cv.getCommentContents());
            pstmt.setInt(4, cv.getParentCommentId());
            return pstmt;
        }, keyHolder);

        return keyHolder.getKey().intValue();
    }

    public List<CommentVO> getReplyList(int commentId) {
        String sql = "SELECT co.comment_id, co.ep_id, co.comment_contents, co.created_at, co.is_updated, " +
                "co.parent_comment_id, u.nickname " +
                "FROM comments co " +
                "JOIN users u ON co.userno = u.userno " +
                "WHERE co.parent_comment_id = ?";

        return jdbcTemplate.query(sql, (rs, i) ->
                new CommentVO(
                        rs.getInt("comment_id"),
                        rs.getInt("ep_id"),
                        rs.getString("comment_contents"),
                        rs.getDate("created_at"),
                        rs.getInt("is_updated"),
                        rs.getInt("parent_comment_id"),
                        rs.getString("nickname")
                ), commentId);
    }

    public int getUserno(String userid) {
        String sql = "SELECT userno FROM users WHERE userid = ?";
        try {
            return jdbcTemplate.queryForObject(sql, Integer.class, userid);
        } catch (EmptyResultDataAccessException e) {
            // 사용자 없는 경우 처리
            throw new RuntimeException("사용자를 찾을 수 없습니다.", e);
        }
    }

    public List<NovelVO> getMyNovelList(int userno) {
        String sql = "SELECT * FROM novels nv JOIN users u ON nv.userno = u.userno WHERE nv.userno = ?";
        //String sql = "SELECT * FROM novels WHERE userno = ?";
        List<NovelVO> myList = jdbcTemplate.query(sql, (rs, i) ->
                new NovelVO(rs.getInt("nv_id"), rs.getString("nv_title"), rs.getString("nv_desc"), rs.getString("nickname"), rs.getDate("updated_at"), rs.getInt("is_adult"), rs.getInt("is_secret"), rs.getString("cover_path")), userno);
        return myList;
    }

    /*public CommentVO getComment(int comment_id) {
        String sql = "SELECT c.comment_id, c.ep_id, u.nickname, c.comment_contents, c.created_at, c.is_updated " +
                "FROM comments c " +
                "JOIN users u ON c.userno = u.userno " +
                "WHERE c.comment_id = ?";
        return jdbcTemplate.queryForObject(sql, (rs, i) ->
                new CommentVO(
                        rs.getInt("comment_id"),
                        rs.getInt("ep_id"),
                        rs.getString("nickname"),  // 닉네임을 가져옵니다
                        rs.getString("comment_contents"),
                        rs.getDate("created_at"),
                        rs.getInt("is_updated")
                ), comment_id);
    }*/

    public CommentDTO getComment(int comment_id, int userno) {
        String sql = "SELECT c.comment_id, c.ep_id, c.comment_contents, c.created_at, u.nickname, \n" +
                "       COALESCE(l.is_liked, 0) AS is_liked, \n" +
                "       (SELECT COUNT(*) FROM comment_likes cl WHERE cl.comment_id = c.comment_id) AS like_count\n" +
                "FROM comments c \n" +
                "LEFT JOIN users u ON c.userno = u.userno\n" +
                "LEFT JOIN (SELECT comment_id, 1 AS is_liked FROM comment_likes WHERE userno = ?) l\n" +
                "ON c.comment_id = l.comment_id\n" +
                "WHERE c.comment_id = ?";

        return jdbcTemplate.queryForObject(sql, new Object[]{userno, comment_id}, (rs, rowNum) -> {
            CommentDTO comment = new CommentDTO();
            comment.setCommentId(rs.getInt("comment_id"));
            comment.setEpId(rs.getInt("ep_id"));
            comment.setCommentContents(rs.getString("comment_contents"));
            comment.setCreatedAt(rs.getDate("created_at"));
            comment.setNickname(rs.getString("nickname"));
            comment.setIsLiked(rs.getInt("is_liked"));
            comment.setLikeCount(rs.getInt("like_count"));
            return comment;
        });
    }


    public List<CommentDTO> getCommentsWithLikes(int epId, int userno) {
        String sql = "SELECT c.comment_id, c.ep_id, c.comment_contents, c.created_at, u.nickname, \n" +
                "       COALESCE(l.is_liked, 0) AS is_liked, \n" +
                "       (SELECT COUNT(*) FROM comment_likes cl WHERE cl.comment_id = c.comment_id) AS like_count,\n" +
                "(SELECT COUNT(*) FROM comments r WHERE r.parent_comment_id = c.comment_id) AS reply_count \n" +
                "FROM comments c \n" +
                "LEFT JOIN users u ON c.userno = u.userno\n" +
                "LEFT JOIN (SELECT comment_id, 1 AS is_liked FROM comment_likes WHERE userno = ?) l\n" +
                "ON c.comment_id = l.comment_id\n" +
                "WHERE c.ep_id = ? AND c.parent_comment_id = 0 AND c.enabled = 1 "+
                "ORDER BY c.comment_id DESC";
        return jdbcTemplate.query(sql, new Object[]{userno, epId}, (rs, rowNum) -> {
            CommentDTO commentDTO = new CommentDTO();
            commentDTO.setCommentId(rs.getInt("comment_id"));
            commentDTO.setEpId(rs.getInt("ep_id"));
            commentDTO.setCommentContents(rs.getString("comment_contents"));
            commentDTO.setCreatedAt(rs.getDate("created_at"));
            commentDTO.setNickname(rs.getString("nickname"));
            commentDTO.setIsLiked(rs.getInt("is_liked"));
            commentDTO.setLikeCount(rs.getInt("like_count"));
            commentDTO.setReplyCount(rs.getInt("reply_count"));
            return commentDTO;
        });

    }


    public boolean addLike(int commentId, int userno) {
        String sql = "INSERT INTO comment_likes (comment_id, userno, created_at) VALUES (?, ?, SYSDATE)";
        return jdbcTemplate.update(sql, commentId, userno) > 0;
    }

    public boolean removeLike(int commentId, int userno) {
        String sql = "DELETE FROM comment_likes WHERE comment_id = ? AND userno = ?";
        return jdbcTemplate.update(sql, commentId, userno) > 0;
    }

    public List<CommentDTO> getReplyWithLikes(int commentId, int userno) {
        String sql = "SELECT c.comment_id, c.ep_id, c.comment_contents, c.created_at, u.nickname, \n" +
                "       COALESCE(l.is_liked, 0) AS is_liked, \n" +
                "       (SELECT COUNT(*) FROM comment_likes cl WHERE cl.comment_id = c.comment_id) AS like_count\n" +
                "FROM comments c \n" +
                "LEFT JOIN users u ON c.userno = u.userno\n" +
                "LEFT JOIN (SELECT comment_id, 1 AS is_liked FROM comment_likes WHERE userno = ?) l\n" +
                "ON c.comment_id = l.comment_id\n" +
                "WHERE c.parent_comment_id = ? "+  // 대댓글을 가져오기 위해 parent_comment_id로 필터링
                "ORDER BY c.comment_id";

        return jdbcTemplate.query(sql, new Object[]{userno, commentId}, (rs, rowNum) -> {
            CommentDTO commentDTO = new CommentDTO();
            commentDTO.setCommentId(rs.getInt("comment_id"));
            commentDTO.setEpId(rs.getInt("ep_id"));  // 대댓글이 속한 댓글의 ep_id도 설정
            commentDTO.setCommentContents(rs.getString("comment_contents"));
            commentDTO.setCreatedAt(rs.getDate("created_at"));
            commentDTO.setNickname(rs.getString("nickname"));
            commentDTO.setIsLiked(rs.getInt("is_liked"));
            commentDTO.setLikeCount(rs.getInt("like_count"));
            return commentDTO;
        });
    }

    public int delComment(int commentId) {
        String sql = "UPDATE comments SET enabled = 0  WHERE comment_id = ?";
        return jdbcTemplate.update(sql, commentId);
    }

    public int delReplies(int commentId) {
        String sql = "UPDATE comments SET enabled = 0 WHERE parent_comment_id = ?";
        return jdbcTemplate.update(sql, commentId);
    }

    public boolean removeEpLike(int epId, int userno) {
        String sql = "DELETE FROM ep_likes WHERE ep_id = ? AND userno = ?";
        return jdbcTemplate.update(sql, epId, userno) > 0;
    }

    public boolean addEpLike(int epId, int userno) {
        String sql = "INSERT INTO ep_likes (ep_id, userno) VALUES (?, ?)";
        return jdbcTemplate.update(sql, epId, userno) > 0;
    }

    public boolean removeNvSubscribe(int nvId, int userno) {
        String sql = "DELETE FROM NOVEL_SUBSCRIBE WHERE nv_id = ? AND userno = ?";
        return jdbcTemplate.update(sql, nvId, userno) > 0;
    }

    public boolean addNvSubscribe(int nvId, int userno) {
        String sql = "INSERT INTO NOVEL_SUBSCRIBE (nv_id, userno, created_at) VALUES (?, ?, SYSDATE)";
        return jdbcTemplate.update(sql, nvId, userno) > 0;
    }

    public boolean incrementViewCount(int epId) {
        String sql = "UPDATE episode SET ep_views = ep_views + 1 WHERE ep_id = ?";
        return jdbcTemplate.update(sql, epId) > 0;
    }

    public int getUsernoByEmail(String email) {
        return novelMapper.getUsernoByEmail(email);
    }

    public List<EpisodeVO> getEpListSortedByLatest(int nvId) {
        return novelMapper.getEpListSortedByLatest(nvId);
    }

    public List<EpisodeVO> getEpListSortedByFirst(int nvId) {
        return novelMapper.getEpListSortedByFirst(nvId);
    }

    public void addViewHistory(ViewHistoryVO viewHistory) {
        String sql = "SELECT COUNT(1) FROM view_history WHERE userno = ? AND nv_id = ?";
        int count = jdbcTemplate.queryForObject(sql, Integer.class, viewHistory.getUserno(), viewHistory.getNv_id());

        if(count > 0) {
           String sql2 = "UPDATE view_history SET ep_id =? ,rdate = SYSDATE WHERE userno = ? AND nv_id = ?";
           jdbcTemplate.update(sql2, viewHistory.getEp_id(), viewHistory.getUserno(),viewHistory.getNv_id());
        } else{
            novelMapper.addViewHistory(viewHistory);
        }
    }

    public List<NovelVO> getNewNovelsByCategory(String category) {
        return novelMapper.getNewNovelsByCategory(category);
    }

    public List<NovelVO> getCurrentNovelsByCategory(String category) {
        return novelMapper.getCurrentNovelsByCategory(category);
    }

    public List<String> getAllCategories() {
        return novelMapper.getAllCategories();
    }

    public UserVO getUserByNo(int userno) {
        return novelMapper.getUserByNo(userno);
    }

    public List<NovelVO> getNovelsBySubCategory(String subCategoryUID, int userno) {
        List<Integer> li = novelMapper.getNvcIdBySubCategory(subCategoryUID);
        List<NovelVO> novels = new ArrayList<>();
        for(Integer nvId: li){
            NovelVO novel = novelMapper.getNovelsBySubCategory(nvId,userno);
            novels.add(novel);
        }
        log.info(novels.toString());
        return novels;
    }

    public int saveRatting(EpisodeVO ev, int userno) {
        int i = novelMapper.okRating(ev,userno);
        int re =0;
        if(i >0){
            re = novelMapper.updateRatting(ev,userno);
        }else{
            re = novelMapper.insertRatting(ev,userno);
        }
        return re;
    }

    public List<NovelVO> getCateByRedate(String subCategoryUID, int userno) {
        return novelMapper.getCateByRedate(subCategoryUID,userno);
    }

    public List<NovelVO> getCateByViews(String subCategoryUID, int userno) {
        return novelMapper.getCateByViews(subCategoryUID,userno);
    }

    public List<NovelVO> getCateByFavorite(String subCategoryUID, int userno) {
        return novelMapper.getCateByFavorite(subCategoryUID,userno);
    }

    public List<NovelVO> getCateByRecom(String subCategoryUID, int userno) {
        return  novelMapper.getCateByRecom(subCategoryUID,userno);
    }

    public List<NovelVO> getCateByRating(String subCategoryUID, int userno) {
        return novelMapper.getCateByRating(subCategoryUID,userno);
    }

    public List<NovelVO> getOrderByRedate(int userno) {
        return novelMapper.getOrderByRedate(userno);
    }

    public List<NovelVO> getOrderByViews(int userno) {
        return novelMapper.getOrderByViews(userno);
    }

    public List<NovelVO> getOrderByFavorite(int userno) {
        return novelMapper.getOrderByFavorite(userno);
    }

    public List<NovelVO> getOrderByRecom(int userno) {
        return novelMapper.getOrderByRecom(userno);
    }

    public List<NovelVO> getOrderByRating(int userno) {
        return novelMapper.getOrderByRating(userno);
    }

    public List<NovelVO> getEndListByEpend(int userno) {
        return novelMapper.getEndNovelByEpend(userno);
    }

    public List<Map<String, BigDecimal>> getAllDeleteSender() { return novelMapper.getAllDeleteSender();}

    public List<Map<String, BigDecimal>> getAllDeleteReceiver() { return novelMapper.getAllDeleteReceiver();}
    //메신저 지우기
    public int updateIsDelete(Integer key) { return novelMapper.updateIsDelete(key);}

    public List<Integer> getAllIsDeleteMsg() { return novelMapper.getAllDeleteMsg();}

    public void delete() { novelMapper.DeleteMsg(); }

    public void deleteDM(Integer i) { novelMapper.deleleteDM(i);}

    public List<NovelVO> getBestNovelsByCategory(String category) {
        List<Integer> nvid = novelMapper.getYesterDay(category);
        List<NovelVO> novels = new ArrayList<>();
        for(Integer id : nvid){
            NovelVO novel = novelMapper.getNovels(id);
            novels.add(novel);
        }
        return novels;
    }

    public List<NovelVO> getCateByName(String subCategoryUID, int userno) {
        return novelMapper.getCateByName(subCategoryUID,userno);
    }

    public List<NovelVO> getOrderByName(int userno) {
        return novelMapper.getOrderByName(userno);
    }

    public List<NovelVO> getLatestList(int userno) {
        return novelMapper.getLatestList(userno);
    }

    public List<NovelVO> getBestList(int userno) {
        return novelMapper.getBestList(userno);
    }

    public List<NovelVO> getEndOrderByRedate(int userno) {
        return novelMapper.getEndOrderByRedate(userno);
    }

    public List<NovelVO> getEndOrderBySub(int userno) {
        return novelMapper.getEndOrderBySub(userno);
    }

    public List<NovelVO> getEndOrderByViews(int userno) {
        return novelMapper.getEndOrderByViews(userno);
    }

    public List<NovelVO> getEndOrderByRecom(int userno) {
        return novelMapper.getEndOrderByRecom(userno);
    }

    public List<NovelVO> getEndOrderByRating(int userno) {
        return novelMapper.getEndOrderByRating(userno);
    }

    public List<NovelVO> getBestOrderByToday(int userno) {
        return novelMapper.getBestOrderByToday(userno);
    }

    public List<NovelVO> getBestOrderByWeek(int userno) {
        return novelMapper.getBestOrderByWeek(userno);
    }

    public List<NovelVO> getBestOrderByMonth(int userno) {
        return novelMapper.getBestOrderByMonth(userno);
    }

    public List<NovelVO> search(String search, int userno) {
        return novelMapper.searchTitile(search,userno);
    }

    public int searchTC(String search) {
        return novelMapper.searchTC(search);
    }

    public int searchNC(String search) {
        return novelMapper.searchNC(search);
    }

    public int searchTAGC(String search) {
        return novelMapper.searchTAGC(search);
    }

    public List<NovelVO> searchTotal(String search, int userno) {
        return novelMapper.searchTotal(search,userno);
    }

    public List<NovelVO> searchNickname(String search, int userno) {
        return novelMapper.searchNickname(search,userno);
    }

    public List<NovelVO> searchTag(String search, int userno) {
        return novelMapper.searchTag(search,userno);
    }

    public int searchDC(String search) {
        return novelMapper.searchDC(search);
    }

    public List<NovelVO> searchDesc(String search, int userno) {
        return novelMapper.searchDesc(search,userno);
    }

    public List<NovelVO> getEndBestOrderByToday(int userno) {return novelMapper.getEndBestOrderByToday(userno);}

    public List<NovelVO> getEndBestOrderByWeek(int userno) {
        return novelMapper.getEndBestOrderByWeek(userno);
    }


    public List<NovelVO> getEndBestOrderByMonth(int userno) { return novelMapper.getEndBestOrderByMonth(userno);}

    public int searchTOC(String search) {
        return novelMapper.searchTOC(search);
    }

    public void insertORupdateKeyword(String search) {
        String sql="MERGE INTO search_keywords sk " +
                "USING (SELECT ? AS keyword FROM dual) src\n" +
                "ON (sk.keyword = src.keyword) WHEN MATCHED THEN UPDATE SET sk.search_count = sk.search_count + 1,\n" +
                "sk.last_searched = CURRENT_TIMESTAMP WHEN NOT MATCHED THEN INSERT (keyword) VALUES (src.keyword)";

        jdbcTemplate.update(sql,search);
    }

    public List<Map<String, Object>> getpoluskeyword() {
        String sql= "SELECT keyword, search_count FROM search_keywords ORDER BY search_count DESC FETCH FIRST 10 ROWS ONLY";
        return jdbcTemplate.queryForList(sql);
    }

    public List<NovelVO> searchFilter(String minChapter, String maxChapter, String interval, String orderby, String search, int userno) {
        return novelMapper.searchFilterByCondition(minChapter, maxChapter, interval, orderby, search, userno);
    }


    public List<NovelVO> searchFilterCate(String minChapter, String maxChapter, String interval, String orderby, String search, int userno, List<String> genIds) {
        return novelMapper.CatesearchFilterByCondition(minChapter,maxChapter,interval,orderby,search,userno,genIds);
    }

    //필터 제목 갯수
    public int searchFTC(String minChapter, String maxChapter, String interval, String search) {
        return novelMapper.searchFTC(minChapter,maxChapter,interval,search);
    }

    public int CatesearchFTC(String minChapter, String maxChapter, String interval, String search, List<String> genIds) {
        return novelMapper.CatesearchFTC(minChapter,maxChapter,interval,search,genIds);
    }
    //필터 작가명 갯수
    public int searchFNCException(String minChapter, String maxChapter, String interval, String search, int e, List<String> keywords, List<String> exIds) {
        return novelMapper.searchFNCException(minChapter,maxChapter,interval,search,e,keywords,exIds);
    }

    public int CatesearchFNCException(String minChapter, String maxChapter, String interval, String search, List<String> genIds, int e, List<String> keywords, List<String> exIds) {
        return novelMapper.CatesearchFNCException(minChapter,maxChapter,interval,search,genIds,e,keywords,exIds);
    }

    public int searchFNC(String minChapter, String maxChapter, String interval, String search, int e) {
        return novelMapper.searchFNC(minChapter,maxChapter,interval,search,e);
    }

    public int CatesearchFNC(String minChapter, String maxChapter, String interval, String search, List<String> genIds, int e) {
        return novelMapper.CatesearchFNC(minChapter,maxChapter,interval,search,genIds,e);
    }

    public int searchFTAGC(String minChapter, String maxChapter, String interval, String search, int e) {
        return novelMapper.searchFTAGC(minChapter,maxChapter,interval,search,e);
    }

    public int CatesearchFTAGC(String minChapter, String maxChapter, String interval, String search, List<String> genIds, int e) {
        return novelMapper.CatesearchFTAGC(minChapter,maxChapter,interval,search,genIds, e);
    }

    public int searchFDC(String minChapter, String maxChapter, String interval, String search,int e) {
        return novelMapper.searchFDC(minChapter,maxChapter,interval,search, e);
    }

    public int CatesearchFDC(String minChapter, String maxChapter, String interval, String search, List<String> genIds, int e) {
        return novelMapper.CatesearchFDC(minChapter,maxChapter,interval,search,genIds, e);
    }

    public int searchFTOC(String minChapter, String maxChapter, String interval, String search, int e) {
        return novelMapper.searchFTOC(minChapter,maxChapter,interval,search, e);
    }

    public int CatesearchFTOC(String minChapter, String maxChapter, String interval, String search, List<String> genIds, int e) {
        return novelMapper.CatesearchFTOC(minChapter,maxChapter,interval,search,genIds, e);
    }

    public List<NovelVO> searchTotalFilter(String minChapter, String maxChapter, String interval, String orderby, String search, int userno,String n, int e) {
        log.info("서치필터"); //수정필요 갯수랑 결과 불일치
        int nInt = Integer.parseInt(n);
        return novelMapper.searchTotalFilter(minChapter,maxChapter,interval,orderby,search,userno,nInt,e);
    }

    public List<NovelVO> CatesearchTotalFilter(String minChapter, String maxChapter, String interval, String search, List<String> genIds, String orderby, int userno, String n, int e) {
        int nInt = Integer.parseInt(n); // String을 int로 변환

        List<NovelVO> novelList = novelMapper.getBasicNovelInfo(minChapter, maxChapter, interval, search, genIds,  userno, nInt,e);
        log.info("노블리스트 {}",novelList);
        if(!novelList.isEmpty()){
            return novelMapper.getNovelStatistics(novelList,orderby, userno);
        }
        return null;
    }

    public int firstEp(int nvId) {
        String sql = "SELECT count(ep.ep_id) FROM novels nv JOIN episode ep ON ep.nv_id = nv.nv_id WHERE nv.nv_id = ?";
        return jdbcTemplate.queryForObject(sql, Integer.class, nvId);
    }

    public List<NovelVO> anotherNovels(String nickname ,int no, int nvid) {
        /* novelDetail에서 오류나면 수정
        List<NovelVO> novelList = novelMapper.anotherNovels(nickname);
        if(!novelList.isEmpty()){
            return novelList;
        }
        return null;*/
        return novelMapper.anotherNovels(nickname,no,nvid);
    }


    public List<Map<Integer, Integer>> getCountEp(List<Integer> epIdList, List<Integer> nvIdList) {
        return novelMapper.getCountEp(epIdList, nvIdList);
    }

    public int getViewEpid(int nvId, int userno) {
        String sql = "SELECT ep_id FROM view_history WHERE nv_id = ? AND userno = ?";
        List<Integer> results = jdbcTemplate.query(sql, new Object[]{nvId, userno}, (rs, rowNum) -> rs.getInt("ep_id"));
        try {
            return jdbcTemplate.queryForObject(sql, Integer.class, nvId, userno);
        } catch (EmptyResultDataAccessException e) {
            // 결과가 없을 때의 처리
            return 0;
        }

    }

    public int getCountEpid(int b, int nvId) {
        return novelMapper.getCountEpid(b,nvId);
    }


    public int getBeforeEpid(int b, int nvId) {
        return novelMapper.getBeforeEpid(b,nvId);
    }

    public int getMaxEpid(int nvId) {
        String sql = "SELECT max(ep_id) FROM episode WHERE nv_id = ?";
        return jdbcTemplate.queryForObject(sql,Integer.class,nvId);
    }

    public int getNextEpid(int b, int nvId) {
        return novelMapper.getNextEpid(b,nvId);
    }

    public int getMinEpid(int nvId) {
        String sql = "SELECT min(ep_id) FROM episode WHERE nv_id = ?";
        return jdbcTemplate.queryForObject(sql,Integer.class,nvId);
    }

    public List<NovelVO> searchFilterNoEndException(String minChapter, String maxChapter, String interval, String orderby, String search, int userno, List<String> keywords, List<String> exIds) {
        List<Integer> nvList = novelMapper.searchFilterNoEndException(minChapter,maxChapter,interval,search,keywords,exIds);
        log.info("엔브이{}",nvList);
        if(!nvList.isEmpty()){
            List<NovelVO> novelVOList = novelMapper.getNovelListBYNolistOrderBy(nvList,userno,orderby);
            log.info("책{}",novelVOList);
            return novelVOList;
        }
        return null;

    }

    public List<NovelVO> searchFilterCateNoEndException(String minChapter, String maxChapter, String interval, String orderby, String search, int userno, List<String> genIds, List<String> keywords, List<String> exIds) {
        List<Integer> nvList = novelMapper.searchFilterCateNoEndException(minChapter,maxChapter,interval,search,genIds,keywords,exIds);
        if(!nvList.isEmpty()){
            List<NovelVO> novelVOList = novelMapper.getNovelListBYNolistOrderBy(nvList,userno,orderby);
            log.info("책{}",novelVOList);
            return novelVOList;
        }
        return null;
    }

    public List<NovelVO> searchFilterEndException(String minChapter, String maxChapter, String interval, String orderby, String search, int userno, List<String> keywords, List<String> exIds) {
        List<Integer> nvList = novelMapper.searchFilterEndException(minChapter,maxChapter,interval,search,keywords,exIds);
        if(!nvList.isEmpty()){
            List<NovelVO> novelVOList = novelMapper.getNovelListBYNolistOrderBy(nvList,userno,orderby);
            log.info("책{}",novelVOList);
            return novelVOList;
        }
        return null;
    }

    public List<NovelVO> searchFilterCateEndException(String minChapter, String maxChapter, String interval, String orderby, String search, int userno, List<String> genIds, List<String> keywords, List<String> exIds) {
        List<Integer> nvList = novelMapper.searchFilterCateEndException(minChapter,maxChapter,interval,search,genIds,keywords,exIds);
        if(!nvList.isEmpty()){
            List<NovelVO> novelVOList = novelMapper.getNovelListBYNolistOrderBy(nvList,userno,orderby);
            log.info("책{}",novelVOList);
            return novelVOList;
        }
        return null;

    }

    public List<NovelVO> searchFilterEnd(String minChapter, String maxChapter, String interval, String orderby, String search, int userno) {
        return novelMapper.searchFilterEnd(minChapter,maxChapter,interval,orderby,search,userno);
    }

    public List<NovelVO> searchFilterCateEnd(String minChapter, String maxChapter, String interval, String orderby, String search, int userno, List<String> genIds) {
        return novelMapper.searchFilterCateEnd(minChapter,maxChapter,interval,orderby,search,userno,genIds);
    }

    public int searchFTCEnd(String minChapter, String maxChapter, String interval, String search) {
        return novelMapper.searchFTCEnd(minChapter,maxChapter,interval,search);
    }

    public int CatesearchFTCEnd(String minChapter, String maxChapter, String interval, String search, List<String> genIds) {
        return novelMapper.CatesearchFTCEnd(minChapter,maxChapter,interval,search,genIds);
    }


    public int searchFTCNoEndException(String minChapter, String maxChapter, String interval, String search, List<String> keywords, List<String> exIds) {
        return novelMapper.searchFTCNoEndException(minChapter,maxChapter,interval,search,keywords,exIds);
    }

    public int CatesearchFTCNoEndException(String minChapter, String maxChapter, String interval, String search, List<String> genIds, List<String> keywords, List<String> exIds) {
        return novelMapper.CatesearchFTCNoEndException(minChapter,maxChapter,interval,search,genIds,keywords,exIds);
    }

    public int searchFTCEndException(String minChapter, String maxChapter, String interval, String search, List<String> keywords, List<String> exIds) {
        return novelMapper.searchFTCEndException(minChapter,maxChapter,interval,search,keywords,exIds);
    }

    public int CatesearchFTCEndException(String minChapter, String maxChapter, String interval, String search, List<String> genIds, List<String> keywords, List<String> exIds) {
        return novelMapper.CatesearchFTCEndException(minChapter,maxChapter,interval,search,genIds,keywords,exIds);
    }


    public int searchFTAGCException(String minChapter, String maxChapter, String interval, String search, int e, List<String> keywords, List<String> exIds) {
        return novelMapper.searchFTAGCException(minChapter,maxChapter,interval,search,e,keywords,exIds);
    }

    public int CatesearchFTAGCException(String minChapter, String maxChapter, String interval, String search, List<String> genIds, int e, List<String> keywords, List<String> exIds) {
        return novelMapper.CatesearchFTAGCException(minChapter,maxChapter,interval,search,genIds,e,keywords,exIds);
    }

    public int searchFDCException(String minChapter, String maxChapter, String interval, String search, int e, List<String> keywords, List<String> exIds) {
        return novelMapper.searchFDCException(minChapter,maxChapter,interval,search,e,keywords,exIds);
    }

    public int CatesearchFDCException(String minChapter, String maxChapter, String interval, String search, List<String> genIds, int e, List<String> keywords, List<String> exIds) {
        return novelMapper.CatesearchFDCException(minChapter,maxChapter,interval,search,genIds,e,keywords,exIds);
    }

    public int searchFTOCException(String minChapter, String maxChapter, String interval, String search, int e, List<String> keywords, List<String> exIds) {
        return novelMapper.searchFTOCException(minChapter,maxChapter,interval,search,e,keywords,exIds);
    }

    public int CatesearchFTOCException(String minChapter, String maxChapter, String interval, String search, List<String> genIds, int e, List<String> keywords, List<String> exIds) {
        return novelMapper.CatesearchFTOCException(minChapter,maxChapter,interval,search,genIds,e,keywords,exIds);
    }


    public List<NovelVO> searchTotalFilterException(String minChapter, String maxChapter, String interval, String orderby, String search, int userno, String n, int e, List<String> keywords, List<String> exIds) {
        int nInt = Integer.parseInt(n);
        return novelMapper.searchTotalFilterException(minChapter,maxChapter,interval,orderby,search,userno,nInt,e,keywords,exIds);
    }

    public List<NovelVO> CatesearchTotalFilterException(String minChapter, String maxChapter, String interval, String search, List<String> genIds, String orderby, int userno, String n, int e, List<String> keywords, List<String> exIds) {
        int nInt = Integer.parseInt(n); // String을 int로 변환

        List<NovelVO> novelList = novelMapper.CatesearchTotalFilterException(minChapter, maxChapter, interval, search, genIds,  userno, nInt,e,keywords,exIds);

        if(!novelList.isEmpty()){
            return novelMapper.getNovelStatistics(novelList,orderby, userno);
        }
        return null;
    }


    public List<NovelVO> getNovels(List<Integer> novelNumbers) {
        List<NovelVO> list = novelMapper.getNovelsByids(novelNumbers);
        for(NovelVO novelVO : list){
            novelVO.setIsSubscribed(0);
        }
        return list;
    }

    public int getIsAuthor(int nvId) {
        String sql = "SELECT userno FROM novels WHERE nv_id = ?";
        return jdbcTemplate.queryForObject(sql,Integer.class,nvId);
    }

    public List<CommentDTO> getmyCommentList(int userno) {
        String sql = "SELECT c.comment_id, c.ep_id, c.comment_contents, c.created_at, c.parent_comment_id \n" +
                "FROM comments c \n" +
                "LEFT JOIN users u ON c.userno = u.userno\n" +
                "WHERE c.userno = ? "+  // 대댓글을 가져오기 위해 parent_comment_id로 필터링
                "ORDER BY c.created_at DESC";

        return jdbcTemplate.query(sql, new Object[]{userno}, (rs, rowNum) -> {
            CommentDTO commentDTO = new CommentDTO();
            commentDTO.setCommentId(rs.getInt("comment_id"));
            commentDTO.setEpId(rs.getInt("ep_id"));  // 대댓글이 속한 댓글의 ep_id도 설정
            commentDTO.setCommentContents(rs.getString("comment_contents"));
            commentDTO.setCreatedAt(rs.getDate("created_at"));
            commentDTO.setParentCommentId(rs.getInt("parent_comment_id"));
            return commentDTO;
        });
    }
}
