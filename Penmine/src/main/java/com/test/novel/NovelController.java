package com.test.novel;


import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.test.message.MessageDto;
import com.test.users.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Slf4j
@Controller
@RequestMapping("/novel")
public class NovelController {
    @Autowired
    private NovelService novelService;
    @Autowired
    private UserService userService;
    @Autowired
    private NovelMapper novelMapper;
    @Autowired
    private NTimeService timeService;

    @GetMapping("nvup")
    public String uploadForm(NovelVO novelVO, Model model) {
        model.addAttribute("novel", novelVO);
        return "novel/novelAddForm";
    }

    @PostMapping("nvup")
    @ResponseBody
    @Transactional
    public Map<String, Object> uploadNovel(@ModelAttribute("nv") NovelVO nv,
                                            @RequestParam("file") MultipartFile file,
                                            HttpServletRequest request,
                                            Model model) throws IOException {
        int nv_id = novelService.addNovel(nv, file, request);
        Map<String, Object> map = new HashMap<>();
        map.put("uploaded", nv_id > 0);
        map.put("nv_id", nv_id);
        return map;
    }

    @GetMapping("list")
    public String novelList(Model model){
        List<NovelVO> list = novelService.getList();

        model.addAttribute("list", list);
        return "novel/novelList";
    }

    @GetMapping("list/genre")
    public String novelListByCategory(@RequestParam(value = "sub_category_uid", required = false) String subCategoryUID,
                                      @RequestParam(value = "orderBy", required = false) String orderBy,Model model) {

        List<NovelVO> list;
        if (subCategoryUID != null && !subCategoryUID.isEmpty()) {
            if(orderBy != null) {
                list = novelService.getNovelsBySubCOrder(subCategoryUID,orderBy);
            }else{
                list = novelService.getNovelsBySubCategory(subCategoryUID);
            }
        } else {
            log.info("카테고리 안옴");
            if(orderBy != null) {
                list = novelService.getNovelsByOrdery(orderBy);
            }else {
                list = novelService.getList();
            }
        }
        model.addAttribute("list", list);
        return "novel/novelContainer :: novelContainer"; // 부분 템플릿만 반환
    }


    @GetMapping("myNovelList")
    public String myList(Model model){
        List<NovelVO> myList = novelService.getMyNovelList();
        model.addAttribute("list", myList);
        return "novel/novelList";
    }

    @GetMapping("detail/{nv_id}")
    public String detail(@PathVariable("nv_id") int nv_id, Model model){
        NovelVO nv = novelService.getNovel(nv_id);
        log.info("nv_id: {}",nv_id);
        List<EpisodeVO> eplist = novelService.getEpList(nv_id);

        //어디까지 읽었는지 epid
        int b = novelService.getViewEpid(nv_id);

        int s = 1;
        if(b != 0){
            //s:화
            s = novelService.getCountEpid(b,nv_id);
            log.info("s{}", s);

        }else{
            b = novelService.getMinEpid(nv_id);
        }
        model.addAttribute("s",s);
        model.addAttribute("b", b);
        model.addAttribute("nv", nv);

        log.info("eplist:{}",eplist);
        model.addAttribute("eplist", eplist);

        List<Integer> purchasedEpisodes = novelService.getPuchases();
        model.addAttribute("purchasedEpisodes", purchasedEpisodes);

        boolean isOwner = novelService.IsAuthor(nv_id);
        model.addAttribute("isOwner", isOwner);

        return "novel/novelDetail";
    }

    @GetMapping("nvedit/{nv_id}")
    public String nvedit(@PathVariable("nv_id") int nv_id, Model model){
        NovelVO nv = novelService.getNovel(nv_id);
        model.addAttribute("nv", nv);
        return "novel/novelEditForm";
    }

    @PostMapping("nvedit")
    @ResponseBody
    @Transactional
    public Map<String, Boolean> nvedit(@ModelAttribute("nv") NovelVO nv,
                                       @RequestParam("file") MultipartFile file,
                                       HttpServletRequest request,
                                       Model model) throws IOException {
        boolean edited = novelService.editNovel(nv, file, request);
        Map<String, Boolean> map = new HashMap<>();
        map.put("edited", edited);
        return map;
    }

    @GetMapping("epup/{nv_id}")
    public String uploadForm(@PathVariable("nv_id") int nv_id,
                             EpisodeVO episodeVO, Model model) {
        episodeVO.setNv_id(nv_id);
        model.addAttribute("episode", episodeVO);
        return "ep/epAddForm";
    }

    @PostMapping("/epup/{nv_id}")
    @ResponseBody
    @Transactional
    public Map<String, Object> uploadEp(@ModelAttribute("episode") EpisodeVO episodeVO,
                                        @PathVariable("nv_id") int nv_id,
                                        @RequestParam("ep_title") String ep_title,
                                        @RequestParam("editorContent") String editorContent) {
        // 비즈니스 로직을 서비스로 위임
        Map<String, Object> response = novelService.handleEpisodeUpload(nv_id, ep_title, editorContent);
        return response;
    }

    @GetMapping("episode/{ep_id}")
    public String getEp(@PathVariable("ep_id") int ep_id, HttpServletRequest request, Model model) {
        String ip = request.getRemoteAddr(); // 클라이언트 IP 주소 얻기
        if (timeService.incrementViewCount(ep_id, ip)) {
            // 조회 수 증가 성공
            log.info("Episode {} view count incremented for IP {}", ep_id, ip);
        } else {
            log.info("Episode {} view count not incremented for IP {}", ep_id, ip);
        }

        EpisodeVO ev = novelService.getEp(ep_id);
        novelService.addViewHistory(ev);
        if(!(ev.getRating()> 0)){
            ev.setRating(0);
        }
        model.addAttribute("ev", ev);
        boolean isOwner = novelService.IsAuthor(ev.getNv_id());
        model.addAttribute("isOwner", isOwner);
        log.info("ep_id:{}",ep_id);
        int a = novelService.getBeforeEpid(ep_id,ev.getNv_id());
        log.info("a:{}",a);
        int b = novelService.getNextEpid(ep_id,ev.getNv_id());
        log.info("b:{}",b);

        int c = 0;  //전이 10화 이상인지
        int d = 0;  // 다음이 10화 이상인지
        boolean e = false;
        boolean f = false;

        if(a>0){
            c = novelService.getCountEpid(a,ev.getNv_id());
        }

        if(b >0){
            d = novelService.getCountEpid(b,ev.getNv_id());
        }

        if(c>10 || d>10){
            List<Integer> list = novelService.getPuchases(); //구매 내역 가지고 온다
            if(c>10){
                e = list.contains(a);
            }

            if(d>10){
                f = list.contains(b);
            }
        }

        model.addAttribute("a", a);
        model.addAttribute("b", b);
        model.addAttribute("c", c);
        model.addAttribute("d", d);
        model.addAttribute("e", e);
        model.addAttribute("f", f);

        return "ep/epDetail";
    }


    @GetMapping("epedit/{ep_id}")
    public String epedit(@PathVariable("ep_id") int ep_id, Model model){
        EpisodeVO ev = novelService.getEp(ep_id);
        model.addAttribute("episode", ev);
        return "ep/epEditForm";
    }

    @PostMapping("epedit")
    @ResponseBody
    @Transactional
    public Map<String, Boolean> editEp(@ModelAttribute("ev") EpisodeVO ev,
                                       @RequestParam(value = "file", required = false) MultipartFile file,
                                       @RequestParam("editorContent") String editorContent)
                                        throws IOException {
        Map<String, Boolean> map = new HashMap<>();
        ev.setEp_contents(editorContent);
        boolean edited = novelService.editEp(ev);
        map.put("edited", edited);
        return map;
    }

    @PostMapping("imgs")
    @ResponseBody
    public List<String> uploadEpisodeImgs(MultipartFile[] uploadFile) throws IOException {
        return novelService.uploadEpisodeImages(uploadFile);
    }

    @GetMapping("/display")
    @ResponseBody
    public ResponseEntity<byte[]> showImage(@RequestParam("fileName") String fileName) throws IOException {
        //@ResponseBody
        //ResponseEntity<byte[]>
        //String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8);
        //return "redirect:/img/boardimg/" + encodedFileName;
        return novelService.showImage(fileName);
    }

    @DeleteMapping("/deleteImg")
    @ResponseBody
    public ResponseEntity<String> deleteImage(@RequestParam("fileName") String fileName) throws IOException {
        return novelService.deleteImage(fileName);
    }

    @GetMapping("comments/{ep_id}")
    public String comments(@PathVariable("ep_id") int ep_id, Model model){
        CommentDTO cv = new CommentDTO();
        cv.setEpId(ep_id);

        List<CommentDTO> comments = novelService.getCommentsWithLikes(ep_id);

        int commentCount;
        if(comments == null) {
            commentCount = 0;
        } else commentCount = comments.size();
        model.addAttribute("commentCount", commentCount);
        model.addAttribute("comments", comments);
        model.addAttribute("comment", cv);

        return "comments/comments";
    }

    @PostMapping("comment")
    @ResponseBody
    public Map<String, Object> addComment(@ModelAttribute("comment") CommentDTO cv, Model model){
        int co_id = novelService.addComment(cv);
        Map<String, Object> map = new HashMap<>();
        map.put("co_id", co_id);
        map.put("added", true);
        return map;
    }

    @GetMapping("reply/{comment_id}")
    public String commentReply(@PathVariable("comment_id") int comment_id, Model model){
        CommentDTO parent_comment = novelService.getComment(comment_id);

        List<CommentDTO> replyList = novelService.getReplyWithLikes(comment_id);
        int replyCount;
        if(replyList == null) {
            replyCount = 0;
        } else replyCount = replyList.size();
        model.addAttribute("replyCount", replyCount);
        model.addAttribute("replyList", replyList);
        model.addAttribute("comment", parent_comment);

        return "comments/commentReply";
    }

    @PostMapping("addReply")
    @ResponseBody
    public Map<String, Object> addReply(@ModelAttribute("comment") CommentDTO cv, Model model){
        cv.setParentCommentId(cv.getCommentId());
        int re_id = novelService.addComment(cv);
        Map<String, Object> map = new HashMap<>();
        map.put("re_id", re_id);
        map.put("added", true);
        return map;
    }

    @PostMapping("like")
    @ResponseBody
    public Map<String, Object> likeComment(@RequestParam int comment_id,
                                           @RequestParam boolean liked) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = novelService.updateLikeStatus(comment_id, liked);
            response.put("success", success);
            response.put("liked", !liked);
        } catch (Exception e) {
            log.error("Exception occurred: {}", e.getMessage(), e);
            response.put("success", false);
        }
        return response;
    }

    @PostMapping("likeEp")
    @ResponseBody
    public Map<String, Object> likeEp(@RequestParam int ep_id,
                                           @RequestParam boolean liked) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = novelService.updateEpLikeStatus(ep_id, liked);
            response.put("success", success);
            response.put("liked", !liked);
        } catch (Exception e) {
            log.error("Exception occurred: {}", e.getMessage(), e);
            response.put("success", false);
        }
        return response;
    }

    @DeleteMapping("/delComment")
    public ResponseEntity<?> deleteComment(@RequestParam int commentId) {
        try {
            boolean deleted = novelService.delComment(commentId);
            if (deleted) {
                return ResponseEntity.ok(Map.of("deleted", true));
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(Map.of("deleted", false));
            }
        } catch (Exception e) {
            log.error("Exception occurred: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("subscribeNovel")
    @ResponseBody
    public Map<String, Object> subscribeNovel(@RequestParam int nv_id,
                                      @RequestParam boolean subscribed) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = novelService.updateNovelSubscribeStatus(nv_id, subscribed);
            response.put("success", success);
            response.put("subscribed", !subscribed);
        } catch (Exception e) {
            log.error("Exception occurred: {}", e.getMessage(), e);
            response.put("success", false);
        }
        return response;
    }

    @GetMapping("sortEpisodes")
    public ResponseEntity<Map<String, Object>> sortEpisodes(@RequestParam String sortType, @RequestParam int nv_id) {
        List<EpisodeVO> eplist;

        if ("latest".equals(sortType)) {
            eplist = novelService.getEpListSortedByLatest(nv_id); // 최신순 정렬 메소드
        } else {
            eplist = novelService.getEpListSortedByFirst(nv_id); // 1화부터 정렬 메소드
        }

        Map<String, Object> response = new HashMap<>();
        response.put("eplist", eplist);
        return ResponseEntity.ok(response);
    }

    // 카테고리별 신작 또는 최신 소설을 가져오는 엔드포인트
    @GetMapping("/category")
    @ResponseBody
    public List<NovelVO> getNovelsByCategory(@RequestParam String category, @RequestParam(required = false,value = "isNew") Boolean isNew, @RequestParam(required = false,value = "Best") Boolean Best) {
        if (Best != null && Best) {
            return novelService.getNovelsByCategoryBest(category);
        }
        return novelService.getNovelsByCategory(category, isNew != null && isNew);
    }
    @GetMapping("/setting")
    public String EpisodeSetting(){
        return "ep/setting";
    }

    @PostMapping("/saveRating")
    @ResponseBody
    public Map<String, Object> saveRating(@RequestParam int nv_id, @RequestParam float rating, @RequestParam int ev_id) {
        Map<String, Object> response = new HashMap<>();
        int a = novelService.saveRating(nv_id,ev_id,rating);
        response.put("success", a>0);
        return response;
    }

    @GetMapping("/order")
    public String order(@RequestParam(required = false) Integer sub_category_uid, Model model) {
        if (sub_category_uid != null) {
            model.addAttribute("category", sub_category_uid);
        }
        return "novel/novelOrder";
    }

    @GetMapping("/result")
    public String result(@Param("n") int n, Model model) {
        List<NovelVO> list = novelService.getResult(n);
        model.addAttribute("list", list);
        log.info("n은 {}",n);
        model.addAttribute("n",n);
        return "novel/end";
    }

    @GetMapping("/finishbook")
    @ResponseBody
    public Map<String, Object> finishbookOrder(@RequestParam("orderby") String orderby) {
        Map<String, Object> response = new HashMap<>();
        response.put("novels", novelService.finishbookOrder(orderby));
        return response;
    }

    @GetMapping("/endlist")
    @ResponseBody
    public Map<String, Object> endbookOrder() {
        Map<String, Object> response = new HashMap<>();
        response.put("novels", novelService.endbookRedate());
        return response;
    }

    @GetMapping("/redatelist")
    @ResponseBody
    public Map<String, Object> redatebookOrder() {
        Map<String, Object> response = new HashMap<>();
        response.put("novels", novelService.redatebooklist());
        return response;
    }


    @GetMapping("/bestbook")
    @ResponseBody
    public Map<String, Object> bestbookOrder(@Param("orderby") String orderby,@RequestParam(value = "store", required = false) String store) {
        Map<String, Object> response = new HashMap<>();
        if(store == null || store.equals("")) {
            response.put("novels", novelService.bestbookOrder(orderby));
        }else{
            response.put("novels", novelService.endbestbookOrder(orderby));
        }
        log.info("응답:{}",response);
        return response;
    }

    @GetMapping("/search")
    public String search() {
        return "novel/novelSearch";
    }

    @PostMapping("/search")
    @ResponseBody
    public  Map<String, Object> search(@RequestParam String search) {
        List<NovelVO> list = novelService.search(search);
        Map<String, Object> response = new HashMap<>();
        //int total = novelService.searchTC(search);
        int title = novelService.searchTC(search);
        int name = novelService.searchNC(search);
        int tag = novelService.searchTAGC(search);
        int desc = novelService.searchDC(search);
        int total = novelService.searchTOC(search);

        response.put("list", list);
        response.put("size", title);
        response.put("name", name);
        response.put("tag", tag);
        response.put("total", total);
        response.put("desc", desc);
        return response;
    }

    @PostMapping("/searchY")
    @ResponseBody
    public  Map<String, Object> searchY(@RequestParam("search") String search,@RequestParam("n") int n) {
        List<NovelVO> list = novelService.searchY(search,n);
        Map<String, Object> response = new HashMap<>();

        response.put("list", list);
        return response;
    }

    @GetMapping("/poplus")
    @ResponseBody
    public List<Map<String, Object>> poplus() {
        List<Map<String, Object>> toppopulus = novelService.getPoplusKeyword();
        return toppopulus;
    }

    @PostMapping("/searchFilter")
    @ResponseBody
    public Map<String, Object> searchFilter(@RequestBody Map<String, Object> requestData) {
        String minChapter = (String) requestData.get("minChapter"); //total,숫자
        String maxChapter = (String) requestData.get("maxChapter"); //total,숫자
        String interval = (String) requestData.get("interval");
        String orderby = (String) requestData.get("orderby");
        String search = (String) requestData.get("g_search");
        // exception을 리스트로 받아서 처리
        List<String> keywords;
        Object exceptionData = requestData.get("exception");
        if (exceptionData instanceof List) {
            keywords = (List<String>) exceptionData;
        } else if (exceptionData instanceof String) {
            // 예외적으로 String 타입으로 전달된 경우 ,로 분리하여 리스트로 변환
            keywords = Arrays.asList(((String) exceptionData).split(","));
        } else {
            keywords = new ArrayList<>(); // null 또는 예외적인 경우 빈 리스트로 초기화
        }

        Map<String, Object> end = (Map<String, Object>) requestData.get("end");

        List<String> genIds  = (List<String>) requestData.get("genIds");
        List<String> exIds  = (List<String>) requestData.get("exIds");

        List<NovelVO> list = novelService.searchFilter(minChapter,maxChapter,interval,orderby,search,genIds,keywords,end,exIds);

        Map<String, Object> response = new HashMap<>();

        int title = novelService.searchFTC(minChapter,maxChapter,interval,search,genIds,keywords,end,exIds);
        int name = novelService.searchFNC(minChapter,maxChapter,interval,search,genIds,keywords,end,exIds);
        int tag = novelService.searchFTAGC(minChapter,maxChapter,interval,search,genIds,keywords,end,exIds);
        int desc = novelService.searchFDC(minChapter,maxChapter,interval,search,genIds,keywords,end,exIds);
        int total = novelService.searchFTOC(minChapter,maxChapter,interval,search,genIds,keywords,end,exIds);
        log.info("title {},name {},tag{},desc {},total{}",title,name,tag,desc,total);
        response.put("list", list);
        response.put("size", title);
        response.put("name", name);
        response.put("tag", tag);
        response.put("total", total);
        response.put("desc", desc);

        return response;
    }

    @PostMapping("/searchFilterY")
    @ResponseBody
    public Map<String, Object> searchFilterY(@RequestBody Map<String, Object> requestData) {
        String minChapter = (String) requestData.get("minChapter"); //total,숫자
        String maxChapter = (String) requestData.get("maxChapter"); //total,숫자
        String interval = (String) requestData.get("interval");
        String orderby = (String) requestData.get("orderby");
        String search = (String) requestData.get("g_search");

        List<String> keywords;
        Object exceptionData = requestData.get("exception");
        if (exceptionData instanceof List) {
            keywords = (List<String>) exceptionData;
        } else if (exceptionData instanceof String) {
            // 예외적으로 String 타입으로 전달된 경우 ,로 분리하여 리스트로 변환
            keywords = Arrays.asList(((String) exceptionData).split(","));
        } else {
            keywords = new ArrayList<>(); // null 또는 예외적인 경우 빈 리스트로 초기화
        }

        Map<String, Object> end = (Map<String, Object>) requestData.get("end");
        List<String> genIds  = (List<String>) requestData.get("genIds");
        String n = (String) requestData.get("n");
        List<String> exIds  = (List<String>) requestData.get("exIds");
        List<NovelVO> list = novelService.searchFilterY(minChapter,maxChapter,interval,orderby,search,genIds,n,keywords,end,exIds);
        Map<String, Object> response = new HashMap<>();
        response.put("list", list);
        return response;
    }

    //에피소드 업로드시 1화일 경우 ai 평점과 리뷰 써주기
    @GetMapping("/saveOrGo/{ep_id}/{nv_id}")
    public String save(@PathVariable int ep_id, @PathVariable int nv_id) {
        int n = novelService.SaveAI(ep_id, nv_id);

        return "redirect:/novel/episode/" + ep_id;  // 수정된 부분
    }

    @PostMapping("/anotherNovels")
    @ResponseBody
    public List<NovelVO> anotherNovels(@RequestParam String nickname, @RequestParam int nvid) {

        return novelService.anotherNovels(nickname,nvid);
    }

    @PostMapping("/getNovels")
    public String getNovels(@RequestBody Map<String, List<Integer>> request,Model model){
        List<Integer> novelNumbers = request.get("novelIds");
        List<NovelVO> list = novelService.getNovels(novelNumbers);
        model.addAttribute("list", list);
        return "novel/novelContainer";
    }

    @GetMapping("/getNovelPreview")
    public String getNovelPreview(@RequestParam int nvId, Model model) {
        NovelVO nv = novelService.getNovel(nvId);
        model.addAttribute("nv", nv);
        return "novel/novelSummary";
    }

    @PostMapping("/insertPuchases")
    @ResponseBody
    public Map<String, Object> insertPuchases(@RequestParam int epid) {
        Map<String, Object> response = new HashMap<>();
        novelService.insertPuchases(epid);
        response.put("e", true);
        return response;
    }

    @GetMapping("/puchasedList")
    @ResponseBody
    public List<Puchased> getpuchasedList(){
        return novelService.getpuchasedList();
    }

    @GetMapping("/myCommentList")
    @ResponseBody
    public List<CommentDTO> getmyCommentList() {
        return novelService.getmyCommentList();
    }


}
