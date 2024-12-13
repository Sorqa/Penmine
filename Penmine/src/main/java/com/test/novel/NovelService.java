package com.test.novel;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.test.index.IndexService;
import com.test.message.MessageService;
import com.test.payment.PortOneService;
import com.test.users.Savescript;
import com.test.users.UserService;
import com.test.users.UserVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.util.FileCopyUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;



import java.io.File;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class NovelService {
    @Autowired
    private NovelDAO novelDAO;

    @Autowired
    private NovelMapper novelMapper;

    @Autowired
    private PuchasedRepository puchasedRepository;

    @Autowired
    private CacheManager cacheManager;
    private static final String NOVEL_CACHE_NAME = "novelCache";

    private final MessageService messageService;
    private final RestTemplate restTemplate;
    private final UserService userService;
    private final PortOneService portOneService;


    @Autowired
    @Lazy  // 순환 의존성 해결
    public NovelService(MessageService messageService, RestTemplate restTemplate, UserService userService,PortOneService portOneService) {
        this.messageService = messageService;
        this.restTemplate = restTemplate;
        this.userService = userService;
        this.portOneService = portOneService;
    }


    public int getUserno() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null) {
            Object principal = authentication.getPrincipal();

            if (principal instanceof UserDetails) {
                UserDetails userDetails = (UserDetails) principal;
                String username = userDetails.getUsername();

                // Fetch userno from the database using username
                return novelDAO.getUserno(username);
            }else if (principal instanceof OAuth2User) {
                OAuth2User oAuth2User = (OAuth2User) principal;

                // Retrieve user attributes
                Map<String, Object> attributes = oAuth2User.getAttributes();
                String email = null;

                // Kakao email extraction
                if (attributes.containsKey("kakao_account")) {
                    Map<String, Object> kakaoAccount = (Map<String, Object>) attributes.get("kakao_account");
                    email = (String) kakaoAccount.get("email");

                    // Naver email extraction
                } else if (attributes.containsKey("response")) {
                    Map<String, Object> naverResponse = (Map<String, Object>) attributes.get("response");
                    email = (String) naverResponse.get("email");

                    // Google email extraction
                } else if (attributes.containsKey("email")) {
                    email = (String) attributes.get("email");
                }

                // Log the extracted email
                log.info("이메일: " + email);

                // Return user number by email
                if (email != null) {
                    return novelDAO.getUsernoByEmail(email);
                }
            }

        }
        // No authenticated user or userno found
        return -1;
    }

    public int addNovel(NovelVO nv, MultipartFile file, HttpServletRequest request) throws IOException {
        // 파일 저장 로직
        String relativePath = "src/main/resources/static/img/cover/";
        String absolutePath = new File("").getAbsolutePath() + "/" + relativePath;
        log.info("절대경로: {}", absolutePath);

        UUID uuid = UUID.randomUUID();
        String coverPath = uuid.toString() + file.getOriginalFilename();

        File directory = new File(absolutePath);
        if (!directory.exists()) {
            directory.mkdirs();  // 디렉터리 생성
        }
        file.transferTo(new File(absolutePath +  coverPath));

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


    @Transactional
    public int SaveAI(int ep_id,int nv_id){
        int ok = firstEp(nv_id);
        if(ok == 1){
            int r = gptRating(ep_id,nv_id);
            int c = gptComment(ep_id);
            return r+c;
        }return 0;
    }

    private int firstEp(int nv_id){
        return novelDAO.firstEp(nv_id);
    }

    private int gptRating(int ep_id,int nv_id) {
        String rating = chatgptRating(ep_id);
        EpisodeVO ev = new EpisodeVO();
        ev.setEp_id(ep_id);
        ev.setNv_id(nv_id);
        float ratings = Float.valueOf(rating);
        ev.setRating(ratings);
        int key = novelDAO.saveRatting(ev,7);
        return key;
    }

    //gpt rating
    public String chatgptRating(int ep_id) {
        String url = "http://15.156.6.109:8080/rating"; //220.67.113.238 15.156.6.109:8080
        String json = """
            {
                "n": "%d"
            }
            """.formatted(ep_id);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Content-Type", "application/json");

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, new HttpEntity<>(json, headers), String.class);
            System.out.println("Status Code: " + response.getStatusCodeValue());

            String responseBody = response.getBody();
            System.out.println("Response Body: " + responseBody);

            Type listType = new TypeToken<List<String>>() {}.getType();
            List<String> banners = new Gson().fromJson(responseBody, listType);

            if (responseBody == null) {
                return "Error: Empty response body";
            }

            if (!banners.isEmpty()) {
                String firstBanner = banners.get(0); // "최종 평점: 5.0점" 추출

                // "최종 평점: "을 제거하고, "점"도 제거하여 숫자만 남김
                String score = firstBanner.replace("최종 평점: ", "").replace("점", "").trim();

                System.out.println(score); // 결과: 5.0
                return score;
            } else {
                return "Error: No banners found in response";
            }

        } catch (Exception e) {
            e.printStackTrace();
            return "Error: Exception occurred while processing the response";
        }
    }

    public int gptComment(int ep_id) {
        log.info("ep_id는{}", ep_id);
        String comment = chatgptComment(ep_id);
        CommentDTO cv = new CommentDTO();
        cv.setEpId(ep_id);
        cv.setUserno(7);
        cv.setCommentContents(comment);
        cv.setParentCommentId(0);
        cv.setIsUpdated(0);
        return novelDAO.addComment(cv);
    }

    //gpt comment
    public String chatgptComment(int ep_id) {
        String url = "http://15.156.6.109:8080/review"; //220.67.113.238 15.156.6.109:8080
        String json = """
            {
                "n": "%d"
            }
            """.formatted(ep_id);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Content-Type", "application/json");

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, new HttpEntity<>(json, headers), String.class);
            System.out.println("Status Code: " + response.getStatusCodeValue());

            String responseBody = response.getBody();
            System.out.println("Response Body: " + responseBody);

            // 응답 본문이 null이 아닌지 확인
            if (responseBody == null) {
                return "Error: Empty response body";
            }
            if (responseBody != null) {
                // JSON을 배열로 가정
                Type listType = new TypeToken<List<String>>() {}.getType();
                List<String> banners = new Gson().fromJson(responseBody, listType);

                // 첫 번째 배너 가져오기
                if (!banners.isEmpty()) {
                    String firstBanner = banners.get(0);
                    firstBanner = firstBanner.replace("리뷰: ", "").replace("조언: ", "");

                    System.out.println(firstBanner);

                    return firstBanner;
                } else {
                    return "Error: No banners found";
                }
            } else {
                return "Error: Empty response body";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "Error: Exception occurred while processing the response";
        }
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

        String relativePath = "src/main/resources/static/img/cover"; // /없는이유는 "/"를 추가했으므로
        String fpath = new File("").getAbsolutePath() + "/" + relativePath;

        File directory = new File(fpath);
        if (!directory.exists()) {
            directory.mkdirs();  // 디렉터리 생성
        }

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

    public List<String> uploadEpisodeImages(MultipartFile[] uploadFiles) throws IOException {
        String relativePath = "src/main/resources/static/img/epfiles";
        String savePath = new File("").getAbsolutePath() + "/" + relativePath;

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

    public ResponseEntity<byte[]> showImage(String fileName) throws IOException {
        String relativePath = "src/main/resources/static/img/epfiles";
        String savePath = new File("").getAbsolutePath() + "/" + relativePath;

        File file = new File(savePath, fileName);
        if (!file.exists()) {
            file.mkdirs();  // 디렉터리 생성
        }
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

    public ResponseEntity<String> deleteImage(String fileName) throws IOException {
        String relativePath = "src/main/resources/static/img/epfiles";
        String savePath = new File("").getAbsolutePath() + "/" + relativePath;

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

    public List<EpisodeVO> getEpListSortedByLatest(int nvId) {
        return novelDAO.getEpListSortedByLatest(nvId);
    }

    public List<EpisodeVO> getEpListSortedByFirst(int nvId) {
        return novelDAO.getEpListSortedByFirst(nvId);
    }

    public void addViewHistory(EpisodeVO ev) {
        ViewHistoryVO viewHistory = new ViewHistoryVO();
        viewHistory.setEp_id(ev.getEp_id());
        viewHistory.setNv_id(ev.getNv_id());
        viewHistory.setUserno(getUserno());

        UserVO user = novelDAO.getUserByNo(getUserno());
        if(user.getBirth() != null) {
            LocalDate birthDate = user.getBirth().toLocalDate();  // Date나 Timestamp 타입일 경우 LocalDate로 변환
            int birthYear = birthDate.getYear();
            int currentYear = LocalDate.now().getYear();
            int age = currentYear - birthYear+1;
            viewHistory.setAge(age);
        }

        viewHistory.setGender(user.getGender());

        novelDAO.addViewHistory(viewHistory);
    }

    // 카테고리별 신작과 인기 소설을 가져오는 메서드
    public List<NovelVO> getNovelsByCategory(String category, boolean isNew) {
        Cache cache = cacheManager.getCache(NOVEL_CACHE_NAME);
        String cacheKey = isNew ? "newNovels_" + category : "currentNovels_" + category;

        List<NovelVO> novels = cache.get(cacheKey, List.class);

        if (novels == null) {
            novels = isNew ? novelDAO.getNewNovelsByCategory(category) : novelDAO.getCurrentNovelsByCategory(category);
            cache.put(cacheKey, novels);
        }

        return novels;
    }

    public List<NovelVO> getNovelsBySubCategory(String subCategoryUID) {
        return novelDAO.getNovelsBySubCategory(subCategoryUID,getUserno());
    }

    public int saveRating(int nvId, int evId, float rating) {
        EpisodeVO ev = new EpisodeVO();
        ev.setEp_id(evId);
        ev.setNv_id(nvId);
        ev.setRating(rating);
        int userno = getUserno();
        int key = novelDAO.saveRatting(ev,userno);
        return key;
    }
    //카테고리별 정렬
    public List<NovelVO> getNovelsBySubCOrder(String subCategoryUID, String orderBy) {
        List<NovelVO> list;
        switch (orderBy){
            case "redate": //최신순
                list = novelDAO.getCateByRedate(subCategoryUID,getUserno());
                return list;
            case "cnt_views": //조회순
                list = novelDAO.getCateByViews(subCategoryUID,getUserno());
                return list;
            case "cnt_favorite": //선호작순
                list = novelDAO.getCateByFavorite(subCategoryUID,getUserno());
                return list;
            case "cnt_recom": //추천순
                list = novelDAO.getCateByRecom(subCategoryUID,getUserno());
                return list;
            case "cnt_rating": //평점순
                list = novelDAO.getCateByRating(subCategoryUID,getUserno());
                return list;
            case "name": //가나다순
                list = novelDAO.getCateByName(subCategoryUID,getUserno());
                return list;
            default: list = null;
                log.info("예외");
                return list;
        }
    }
    //전체에서 정렬
    public List<NovelVO> getNovelsByOrdery(String orderBy) {
        List<NovelVO> list;
        switch (orderBy){
            case "redate":
                list = novelDAO.getOrderByRedate(getUserno());
                return list;
            case "cnt_views":
                list = novelDAO.getOrderByViews(getUserno());
                return list;
            case "cnt_favorite":
                list = novelDAO.getOrderByFavorite(getUserno());
                return list;
            case "cnt_recom":
                list = novelDAO.getOrderByRecom(getUserno());
                return list;
            case "cnt_rating":
                list = novelDAO.getOrderByRating(getUserno());
                return list;
            case "name":
                list = novelDAO.getOrderByName(getUserno());
                return list;
            default: list = null;
                return list;
        }
    }

    public List<NovelVO> getNovelsByCategoryBest(String category) {
        Cache cache = cacheManager.getCache(NOVEL_CACHE_NAME);
        String cacheKey = "bestNovels_" + category;

        List<NovelVO> novels = cache.get(cacheKey, List.class);

        if (novels == null) {
            novels = novelDAO.getBestNovelsByCategory(category);
            cache.put(cacheKey, novels);
        }
        log.info("노블보내기전");
        return novels;
    }

    public List<NovelVO> getResult(int n) {
        List<NovelVO> list = new ArrayList<>();
        switch (n){
            case 1: //완결
                list = novelDAO.getEndListByEpend(getUserno());
                return list;
            case 2: //최신
                list = novelDAO.getLatestList(getUserno());
                return list;
            case 3: //베스트
                list = novelDAO.getBestList(getUserno());
                return list;
            default:
                list = null;
                return list;
        }
    }

    public Object finishbookOrder(String orderby) {
        List<NovelVO> list;
        switch (orderby){
            case "redate":
                list = novelDAO.getEndOrderByRedate(getUserno());
                return list;
            case "cnt_page_read":
                list = novelDAO.getEndOrderByViews(getUserno());
                return list;
            case "cnt_favorite":
                list = novelDAO.getEndOrderBySub(getUserno());
                return list;
            case "cnt_recom":
                list = novelDAO.getEndOrderByRecom(getUserno());
                return list;
            case "cnt_rating":
                list = novelDAO.getEndOrderByRating(getUserno());
                return list;
            default: list = null;
                return list;
        }
    }

    public Object bestbookOrder(String orderby) {
        List<NovelVO> list;
        switch (orderby){
            case "today":
                list = novelDAO.getBestOrderByToday(getUserno());
                return list;
            case "weekly":
                list = novelDAO.getBestOrderByWeek(getUserno());
                return list;
            case "monthly":
                list = novelDAO.getBestOrderByMonth(getUserno());
                return list;
            default: list = null;
                return list;
        }
    }

    public Object endbestbookOrder(String orderby) {
        List<NovelVO> list;
        switch (orderby){
            case "today":
                list = novelDAO.getEndBestOrderByToday(getUserno());
                return list;
            case "weekly":
                list = novelDAO.getEndBestOrderByWeek(getUserno());
                return list;
            case "monthly":
                list = novelDAO.getEndBestOrderByMonth(getUserno());
                return list;
            default: list = null;
                return list;
        }
    }

    @Transactional
    public List<NovelVO> search(String search) {
        novelDAO.insertORupdateKeyword(search);
        return novelDAO.search(search,getUserno());
    }

    public int searchTC(String search) {
        return novelDAO.searchTC(search);
    }

    public int searchNC(String search) {
        return novelDAO.searchNC(search);
    }

    public int searchTAGC(String search) {
        return novelDAO.searchTAGC(search);
    }

    @Transactional
    public List<NovelVO> searchY(String search, int n) {
        List<NovelVO> list;
        novelDAO.insertORupdateKeyword(search);
        switch (n){
            case 1: //전체 ->근데 기준을 모르겠음
                list = novelDAO.searchTotal(search,getUserno());
                return list;
            case 2: //작가
                list = novelDAO.searchNickname(search,getUserno());
                return list;
            case 3: //태그
                list = novelDAO.searchTag(search,getUserno());
                return list;
            case 4: //소개
                list = novelDAO.searchDesc(search,getUserno());
                return list;
            default: list = null;
                return list;
        }
    }

    public int searchDC(String search) {
        return novelDAO.searchDC(search);
    }

    public Object endbookRedate() {
        return novelDAO.getEndOrderByRedate(getUserno());
    }

    public Object redatebooklist() {
        return novelDAO.getLatestList(getUserno());
    }

    public int searchTOC(String search) {
        return novelDAO.searchTOC(search);
    }

    public List<Map<String, Object>> getPoplusKeyword() {
        return novelDAO.getpoluskeyword();
    }

    public List<NovelVO> searchFilter(String minChapter, String maxChapter, String interval, String orderby, String search, List<String> genIds, List<String> keywords, Map<String, Object> end, List<String> exIds) {
        List<NovelVO> list;
        novelDAO.insertORupdateKeyword(search);
        if(end.containsValue(null)){
            log.info("end는 널");
            if(!keywords.isEmpty()){
                if (genIds.contains("0")){
                    //완결 x,키워드 0, 전체, 제목은 됨
                    return novelDAO.searchFilterNoEndException(minChapter, maxChapter, interval, orderby, search, getUserno(),keywords,exIds);
                }else {
                    //완결 x,키워드 0, 장르, 제목은 됨
                    return novelDAO.searchFilterCateNoEndException(minChapter,maxChapter,interval,orderby,search,getUserno(),genIds,keywords,exIds);
                }
            }else{
                log.info("제외 키워드 널");
                if (genIds.contains("0")){
                    // 확인함
                    return novelDAO.searchFilter(minChapter, maxChapter, interval, orderby, search, getUserno());
                }else {
                    //확인 완결 선택 x,키워드 x 장르선택
                    return novelDAO.searchFilterCate(minChapter,maxChapter,interval,orderby,search,getUserno(),genIds);
                }
            }
        }else{
            log.info("end는 널 아님");
            if(!keywords.isEmpty()){
                if (genIds.contains("0")){
                    //완결 0, 제외단어 0 전체 확인
                    return novelDAO.searchFilterEndException(minChapter, maxChapter, interval, orderby, search, getUserno(),keywords,exIds);
                }else {
                    //완결 0, 제외단어 0 장르 확인
                    return novelDAO.searchFilterCateEndException(minChapter,maxChapter,interval,orderby,search,getUserno(),genIds,keywords,exIds);
                }
            }else{
                log.info("제외 키워드 널");
                if (genIds.contains("0")){
                    //완결0,키워드 x,전체 확인
                    return novelDAO.searchFilterEnd(minChapter, maxChapter, interval, orderby, search, getUserno());
                }else {
                    //완결 0, 키ㅝ드 x, 장르 확인
                    return novelDAO.searchFilterCateEnd(minChapter,maxChapter,interval,orderby,search,getUserno(),genIds);
                }
            }
        }

    }

    public int searchFTC(String minChapter, String maxChapter, String interval, String search, List<String> genIds, List<String> keywords, Map<String, Object> end, List<String> exIds) {
        if(end.containsValue(null)){
            log.info("완결 아님");
            if(!keywords.isEmpty()){
                if (genIds.contains("0")){
                    int n = novelDAO.searchFTCNoEndException(minChapter, maxChapter, interval,search,keywords,exIds);
                    log.info("에은{},",n);
                    return n;
                }else {
                    return novelDAO.CatesearchFTCNoEndException(minChapter,maxChapter,interval,search,genIds,keywords,exIds);
                }
            }else{
                log.info("키워드 없음");
                if (genIds.contains("0")){
                    int n = novelDAO.searchFTC(minChapter, maxChapter, interval,search);
                    log.info("에은{},",n);
                    return n;
                }else {
                    return novelDAO.CatesearchFTC(minChapter,maxChapter,interval,search,genIds);
                }
            }
        }else{
            log.info("완결 ");
            if(!keywords.isEmpty()){
                if (genIds.contains("0")){
                    int n = novelDAO.searchFTCEndException(minChapter, maxChapter, interval,search,keywords,exIds);
                    log.info("에은{},",n);
                    return n;
                }else {
                    return novelDAO.CatesearchFTCEndException(minChapter,maxChapter,interval,search,genIds,keywords,exIds);
                }
            }else{
                log.info("키워드 없음");
                if (genIds.contains("0")){
                    int n = novelDAO.searchFTCEnd(minChapter, maxChapter, interval,search);
                    log.info("에은{},",n);
                    return n;
                }else {
                    return novelDAO.CatesearchFTCEnd(minChapter,maxChapter,interval,search,genIds);
                }
            }
        }
    }

    public int searchFNC(String minChapter, String maxChapter, String interval, String search, List<String> genIds, List<String> keywords, Map<String, Object> end, List<String> exIds) {
        int e =0;
        if(end.containsValue(null)){
            e = 1;
        }else{
            e = 0;
        }

        if(!keywords.isEmpty()){
            if (genIds.contains("0")){
                return novelDAO.searchFNCException(minChapter, maxChapter, interval,search,e,keywords,exIds);
            }else {
                return novelDAO.CatesearchFNCException(minChapter,maxChapter,interval,search,genIds,e,keywords,exIds);
            }
        }else {
            if (genIds.contains("0")){
                return novelDAO.searchFNC(minChapter, maxChapter, interval,search,e);
            }else {
                return novelDAO.CatesearchFNC(minChapter,maxChapter,interval,search,genIds,e);
            }
        }

    }

    public int searchFTAGC(String minChapter, String maxChapter, String interval, String search, List<String> genIds, List<String> keywords, Map<String, Object> end, List<String> exIds) {
        int e =0;
        if(end.containsValue(null)){
            e = 1;
        }else{
            e = 0;
        }

        if(!keywords.isEmpty()){
            if (genIds.contains("0")){
                return novelDAO.searchFTAGCException(minChapter, maxChapter, interval,search,e,keywords,exIds);
            }else {
                return novelDAO.CatesearchFTAGCException(minChapter,maxChapter,interval,search,genIds,e,keywords,exIds);
            }
        }else {
            if (genIds.contains("0")){
                return novelDAO.searchFTAGC(minChapter, maxChapter, interval,search,e);
            }else {
                return novelDAO.CatesearchFTAGC(minChapter,maxChapter,interval,search,genIds,e);
            }
        }

    }

    public int searchFDC(String minChapter, String maxChapter, String interval, String search, List<String> genIds, List<String> keywords, Map<String, Object> end, List<String> exIds) {
        int e =0;
        if(end.containsValue(null)){
            e = 1;
        }else{
            e = 0;
        }
        if(!keywords.isEmpty()){
            if (genIds.contains("0")){
                return novelDAO.searchFDCException(minChapter, maxChapter, interval,search,e,keywords,exIds);
            }else {
                return novelDAO.CatesearchFDCException(minChapter,maxChapter,interval,search,genIds,e,keywords,exIds);
            }
        }else{
            if (genIds.contains("0")){
                return novelDAO.searchFDC(minChapter, maxChapter, interval,search,e);
            }else {
                return novelDAO.CatesearchFDC(minChapter,maxChapter,interval,search,genIds,e);
            }
        }

    }

    public int searchFTOC(String minChapter, String maxChapter, String interval, String search, List<String> genIds, List<String> keywords, Map<String, Object> end, List<String> exIds) {
        int e =0;
        if(end.containsValue(null)){
            e = 1;
        }else{
            e = 0;
        }
        if(!keywords.isEmpty()){
            if (genIds.contains("0")){
                return novelDAO.searchFTOCException(minChapter, maxChapter, interval,search,e,keywords,exIds);
            }else {
                return novelDAO.CatesearchFTOCException(minChapter,maxChapter,interval,search,genIds,e,keywords,exIds);
            }
        }else{
            if (genIds.contains("0")){
                return novelDAO.searchFTOC(minChapter, maxChapter, interval,search,e);
            }else {
                return novelDAO.CatesearchFTOC(minChapter,maxChapter,interval,search,genIds,e);
            }
        }

    }

    public List<NovelVO> searchFilterY(String minChapter, String maxChapter, String interval, String orderby, String search, List<String> genIds, String n, List<String> keywords, Map<String, Object> end, List<String> exIds) {
        int e =0;
        if(end.containsValue(null)){
            e = 1;
        }else{
            e = 0;
        }
        novelDAO.insertORupdateKeyword(search);
        if(!keywords.isEmpty()){
            if(genIds.contains("0")){
                return novelDAO.searchTotalFilterException(minChapter,maxChapter,interval,orderby,search,getUserno(),n,e,keywords,exIds);
            }else {
                return novelDAO.CatesearchTotalFilterException(minChapter,maxChapter,interval,search,genIds,orderby,getUserno(),n,e,keywords,exIds);
            }
        }else{
            if(genIds.contains("0")){
                return novelDAO.searchTotalFilter(minChapter,maxChapter,interval,orderby,search,getUserno(),n,e);
            }else {
                return novelDAO.CatesearchTotalFilter(minChapter,maxChapter,interval,search,genIds,orderby,getUserno(),n,e);
            }
        }

    }

    public List<NovelVO> anotherNovels(String nickname,int nvid) {
        return novelDAO.anotherNovels(nickname,getUserno(),nvid);
    }

    public List<Map<Integer, Integer>> getCountEp(List<Savescript> list) {
        if (list != null && !list.isEmpty()) {
            // epIds Map 생성
            Map<Integer, Integer> epIds = list.stream()
                    .collect(Collectors.toMap(
                            Savescript::getEpId,
                            Savescript::getNvId,
                            (existing, replacement) -> existing // 중복 처리
                    ));
            log.info("epIds{}", epIds);

            // Map의 key 값들만 List로 변환
            List<Integer> epIdList = new ArrayList<>(epIds.keySet());

            // nvId 추출 (첫 번째 값을 사용)
            Integer nvId = epIds.values().stream().findFirst().orElse(null); // nvId 값을 추출

            if (epIdList.size() > 0 && nvId != null) {
                // nvId를 List<Integer>로 감싸서 전달
                return novelDAO.getCountEp(epIdList, Collections.singletonList(nvId)); // nvId를 List로 감싸서 전달
            }
        }
        return null;
    }

    public int getViewEpid(int nvId) {
        return novelDAO.getViewEpid(nvId,getUserno());
    }

    public int getCountEpid(int b, int nv_id) {
        return novelDAO.getCountEpid(b,nv_id);
    }

    public int getBeforeEpid(int b, int nv_id) {
        return novelDAO.getBeforeEpid(b,nv_id);
    }

    public int getMaxEpid(int nvId) {
        return novelDAO.getMaxEpid(nvId);
    }

    public int getNextEpid(int b, int nvId) {
        return novelDAO.getNextEpid(b,nvId);
    }

    public int getMinEpid(int nvId) {
        return novelDAO.getMinEpid(nvId);
    }


    public List<NovelVO> getNovels(List<Integer> novelNumbers) {
        return novelDAO.getNovels(novelNumbers);
    }

    //작가본인지 확인
    public boolean IsAuthor(int nvId) {
        int authhor = novelDAO.getIsAuthor(nvId);
        int no = getUserno();
        return authhor == no;
    }

    public List<Integer> getPuchases() {
        List<Integer> puchases = puchasedRepository.findEpIdByUserNo(getUserno());
        return (puchases != null && !puchases.isEmpty()) ? puchases : Collections.emptyList();
    }

    public void insertPuchases(int epid) {
        Puchased puchased = new Puchased();
        puchased.setEpId(epid);
        puchased.setUserNo(getUserno());

        puchasedRepository.save(puchased);
    }

    public List<Puchased> getpuchasedList() {
        return puchasedRepository.findAllByUserNo(getUserno());
    }

    public List<CommentDTO> getmyCommentList() {
        return novelDAO.getmyCommentList(getUserno());
    }
}
