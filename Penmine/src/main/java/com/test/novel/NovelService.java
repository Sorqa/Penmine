package com.test.novel;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.util.FileCopyUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.util.*;

@Slf4j
@Service
public class NovelService {
    @Autowired
    private NovelDAO novelDAO;

    @Autowired
    private NovelMapper novelMapper;

    private final String savePath = "c:" + File.separator + "penorama_test" + File.separator + "Penorama"
            + File.separator + "src" + File.separator + "main" + File.separator + "resources" + File.separator + "static"
            + File.separator + "img" + File.separator + "epfiles";

    public int getUserno() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserDetails) {
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String username = userDetails.getUsername();

            // 데이터베이스에서 userno를 가져오는 코드가 필요
            return novelDAO.getUserno(username);
        } else {
            // 로그인된 사용자가 없는 경우 처리
            return -1;
        }
    }

    /*public int addNovel(NovelVO nv, MultipartFile file,
                        HttpServletRequest request) throws IOException {

        String fpath = "c:" + File.separator + "penorama_test" + File.separator + "Penorama"
                + File.separator + "src" + File.separator + "main" + File.separator + "resources" + File.separator + "static" + File.separator + "img" + File.separator + "cover";

        UUID uuid = UUID.randomUUID();
        String cover_path = UUID.randomUUID().toString() + file.getOriginalFilename();
        file.transferTo(new File(fpath + "/" + cover_path ));

        nv.setCover_path(cover_path);
        nv.setUserno(getUserno());
        return novelDAO.addNovel(nv);
    }*/

    public int addNovel(NovelVO nv, MultipartFile file, HttpServletRequest request) throws IOException {
        // 파일 저장 로직
        String fpath = "c:" + File.separator + "penorama_test" + File.separator + "Penorama"
                + File.separator + "src" + File.separator + "main" + File.separator + "resources" + File.separator + "static" + File.separator + "img" + File.separator + "cover";
        UUID uuid = UUID.randomUUID();
        String coverPath = uuid.toString() + file.getOriginalFilename();
        file.transferTo(new File(fpath + "/" + coverPath));

        nv.setCover_path(coverPath);
        nv.setUserno(getUserno());

        // 소설 정보 추가
        novelMapper.addNovel(nv);
        int nv_id = nv.getNv_id();
        System.out.println("소설 아이디:  " + nv.getNv_id());

        Map<String, Object> params = new HashMap<>();
        params.put("nv_id", nv_id);
        params.put("nvctg_name", nv.getNvctg_name());
        // 카테고리 추가
        novelMapper.addNovelCategory(params);


        Map<String, Integer> tags = new HashMap<>();
        tags.put("nv_id", nv.getNv_id());
        // 태그 추가
        for (String tagName : nv.getNvtag_name()) {
            int nvtag_id = getOrCreateTagId(tagName);
            tags.put("nvtag_id", nvtag_id);
            novelMapper.insertTag(tags);
        } return nv_id;
    }

    public Integer getOrCreateTagId(String tagName) {
        // 태그 ID 조회
        Integer tagId = novelMapper.getTagId(tagName);

        // 태그가 없으면 새로 생성
        if (tagId == null) {
            novelMapper.createTag(tagName);
            // 방금 생성한 태그 ID 가져오기
            tagId = novelMapper.getLastInsertTagId();
        }
        return tagId;
    }



    public List<NovelVO> getList() { return novelDAO.getList(getUserno()); }

    public NovelVO getNovel(int nv_id) {
        int userno = getUserno();
        return novelDAO.getNovel(nv_id, userno);
    }

    public List<EpisodeVO> getEpList(int nv_id) {
        List<EpisodeVO> list = novelDAO.getEpList(nv_id);
        for(EpisodeVO ep : list) {
            if(ep.getCommentCount() == null) {
                ep.setCommentCount(0);
            }
        } return list;
    }

    public EpisodeVO getEp(int ep_id) {
        int userno = getUserno();
        return novelDAO.getEp(ep_id, userno);
    }

    @Transactional
    public Map<String, Object> handleEpisodeUpload(int nv_id, String ep_title, String editorContent) {
        EpisodeVO ev = createEpisode(nv_id, ep_title, editorContent);
        int ep_id = novelDAO.addEp(ev);  // 데이터베이스에 에피소드 추가

        // 응답 데이터 구성
        Map<String, Object> result = new HashMap<>();
        result.put("ep_id", ep_id);
        result.put("uploaded", ep_id > 0);

        return result;
    }

    // 에피소드 생성 로직을 별도로 분리
    private EpisodeVO createEpisode(int nv_id, String ep_title, String editorContent) {
        EpisodeVO ev = new EpisodeVO();
        ev.setNv_id(nv_id);
        ev.setEp_title(ep_title);
        ev.setEp_contents(editorContent);
        return ev;
    }

    @Transactional
    public boolean editNovel(NovelVO nv, MultipartFile file, HttpServletRequest request) throws IOException {
        String originalCover = novelDAO.getCover(nv.getNv_id());
        handleFileUpload(nv, file, originalCover);  // 파일 업로드 로직을 별도로 처리

        nv.setUpdated_at(new java.sql.Date(new java.util.Date().getTime()));  // 수정된 날짜 설정

        boolean editNovel = novelDAO.editNovel(nv);
        boolean editCtg = novelDAO.editCtg(nv);

        handleTags(nv);  // 태그 추가/삭제 로직을 별도로 처리

        return editNovel && editCtg;
    }

    // 파일 업로드 처리 로직
    private void handleFileUpload(NovelVO nv, MultipartFile file, String originalCover) throws IOException {
        String fpath = "c:" + File.separator + "penorama_test" + File.separator + "Penorama"
                + File.separator + "src" + File.separator + "main" + File.separator + "resources"
                + File.separator + "static" + File.separator + "img" + File.separator + "cover";

        if (file != null && !file.isEmpty()) {
            String newCoverPath = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
            file.transferTo(new File(fpath + "/" + newCoverPath));
            nv.setCover_path(newCoverPath);

            deleteOldFile(fpath, originalCover);  // 기존 파일 삭제
        } else {
            nv.setCover_path(originalCover);  // 파일이 없으면 기존 경로 유지
        }
    }

    // 기존 파일 삭제 로직
    private void deleteOldFile(String fpath, String originalCover) {
        File oldFile = new File(fpath + "/" + originalCover);
        if (oldFile.exists() && oldFile.delete()) {
            log.info("기존 커버 파일 삭제 성공: {}", originalCover);
        }
    }

    // 태그 처리 로직
    private void handleTags(NovelVO nv) {
        if (nv.getTagsAdded() != null) {
            for (String tag : nv.getTagsAdded()) {
                novelDAO.addNovelTag(nv.getNv_id(), tag);
            }
        }
        if (nv.getTagsRemoved() != null) {
            for (String tag : nv.getTagsRemoved()) {
                novelDAO.removeNovelTag(nv.getNv_id(), tag);
            } novelDAO.removeOrphanTags();  // 고아 태그 삭제
        }
    }

    public boolean editEp(EpisodeVO ev) { return novelDAO.editEp(ev); }

    public List<CommentVO> getComments(int ep_id) { return novelDAO.getCommentList(ep_id); }

    public List<CommentDTO> getCommentsWithLikes(int epId) {
        int userno = getUserno();
        return novelDAO.getCommentsWithLikes(epId, userno);
    }

    public int addComment(CommentDTO cv) {
        cv.setUserno(getUserno());
        cv.setIsUpdated(0);
        return novelDAO.addComment(cv);
    }

    public List<CommentVO> getReplyList(int commentId) { return novelDAO.getReplyList(commentId); }

    public List<NovelVO> getMyNovelList() { return novelDAO.getMyNovelList(getUserno()); }

    public CommentDTO getComment(int commentId) {
        int userno = getUserno();
        return novelDAO.getComment(commentId, userno);
    }


    public boolean updateLikeStatus(int commentId, boolean liked) {
        int userno = getUserno();
        if(liked) {
            return novelDAO.removeLike(commentId, userno);
        } else {
            return novelDAO.addLike(commentId, userno);
        }
    }

    public List<CommentDTO> getReplyWithLikes(int comment_id) {
        int userno = getUserno();
        return novelDAO.getReplyWithLikes(comment_id, userno);
    }

    public boolean delComment(int commentId) {
        int commentDeleted = novelDAO.delComment(commentId);
        int repliesDeleted = novelDAO.delReplies(commentId);
        // 댓글이 삭제되었고, 답글이 삭제되었거나 답글이 없는 경우도 성공으로 간주
        return commentDeleted > 0;
    }

    public List<String> uploadEpisodeImages(MultipartFile[] uploadFiles) {
        java.io.File uploadPath = new java.io.File(savePath);

        // 파일 저장 경로가 없으면 신규 생성
        if (!uploadPath.exists()) {
            uploadPath.mkdirs();
        }

        List<String> fileNames = new ArrayList<>();
        for (MultipartFile multipartFile : uploadFiles) {
            String uploadFileName = multipartFile.getOriginalFilename();
            String uuid = UUID.randomUUID().toString();
            uploadFileName = uuid + "_" + uploadFileName;

            java.io.File saveFile = new java.io.File(uploadPath, uploadFileName);
            try {
                multipartFile.transferTo(saveFile);
                fileNames.add(uploadFileName);
            } catch (IOException e) {
                // 로그로 에러 출력
                e.printStackTrace();
            }
        }
        return fileNames;
    }

    public ResponseEntity<byte[]> showImage(String fileName) {
        File file = new File(savePath, fileName);
        ResponseEntity<byte[]> result = null;

        try {
            HttpHeaders header = new HttpHeaders();
            header.add("Content-type", Files.probeContentType(file.toPath()));

            // 이미지 파일을 byte 배열로 변환하여 ResponseEntity에 담아 반환
            result = new ResponseEntity<>(FileCopyUtils.copyToByteArray(file), header, HttpStatus.OK);
        } catch (NoSuchFileException e) {
            log.error("No Such FileException: {}", e.getFile());
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (IOException e) {
            log.error("IOException: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        } return result;
    }

    public ResponseEntity<String> deleteImage(String fileName) {
        File file = new File(savePath, fileName);

        if (file.exists() && file.delete()) {
            return ResponseEntity.ok("파일 삭제 성공");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("파일 삭제 실패");
        }
    }

    public boolean updateEpLikeStatus(int epId, boolean liked) {
        int userno = getUserno();
        if(liked) {
            return novelDAO.removeEpLike(epId, userno);
        } else {
            return novelDAO.addEpLike(epId, userno);
        }
    }

    public boolean updateNovelSubscribeStatus(int nvId, boolean subscribed) {
        int userno = getUserno();
        if(subscribed) {
            return novelDAO.removeNvSubscribe(nvId, userno);
        } else {
            return novelDAO.addNvSubscribe(nvId, userno);
        }
    }
}
