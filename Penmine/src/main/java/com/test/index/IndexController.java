package com.test.index;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.test.novel.CommentDTO;
import com.test.novel.NovelService;
import com.test.novel.NovelVO;
import com.test.novel.Puchased;
import com.test.payment.PaymentVO;
import com.test.users.UserDAO;
import com.test.users.UserVO;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.core.GrantedAuthority;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Controller
@RequestMapping("/index")
public class IndexController {
    @Autowired
    IndexService indexService;
    @Autowired
    UserDAO userDAO;
    @Autowired
    NovelService novelService;


    @GetMapping("")
    public String home(Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        log.info("Authentication: {}", authentication);
        boolean isAnonymous = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_ANONYMOUS"));
        int no = 0;
        if (!isAnonymous) {
            Object principal = authentication.getPrincipal();

            if (principal instanceof UserDetails) {
                UserDetails userDetails = (UserDetails) principal;
                String username = userDetails.getUsername();

                // Fetch userno from the database using username
                no = indexService.getUserno(username);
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
                    no =indexService.getUsernoByEmail(email);
                }
            }
            log.info("no{}",no); //로그인 안해도 0
            model.addAttribute("no", no);
            //구독한 소설
            List<NovelVO> nlist = indexService.subNovel(no);
            List<Map<Integer, Integer>> eplist = indexService.subNovelEP(nlist);
            log.info("eplist 내용: {}", eplist);

            if(!(eplist == null)){
                // `eplist`를 `Map` 형태로 변환하여 `nv_id`를 키로 사용
                Map<Integer, Integer> epMap = eplist.stream()
                        .filter(map -> map.get("NV_ID") != null && map.get("EP_ID") != null) // 대문자 사용
                        .collect(Collectors.toMap(
                                map -> {
                                    Object nvIdObj = map.get("NV_ID");
                                    if (nvIdObj instanceof BigDecimal) {
                                        return ((BigDecimal) nvIdObj).intValue(); // BigDecimal일 경우
                                    } else if (nvIdObj instanceof Integer) {
                                        return (Integer) nvIdObj; // Integer일 경우
                                    }
                                    return null; // 둘 다 아닐 경우
                                },
                                map -> {
                                    Object epIdObj = map.get("EP_ID");
                                    if (epIdObj instanceof BigDecimal) {
                                        return ((BigDecimal) epIdObj).intValue(); // BigDecimal일 경우
                                    } else if (epIdObj instanceof Integer) {
                                        return (Integer) epIdObj; // Integer일 경우
                                    }
                                    return null; // 둘 다 아닐 경우
                                }
                        ));


                // `nlist`와 `ep_id` 값을 함께 저장하는 리스트 생성
                List<Map<String, Object>> novelWithEpList = new ArrayList<>();

                for (NovelVO novel : nlist) {
                    Map<String, Object> novelMap = new HashMap<>();
                    novelMap.put("nv_id", novel.getNv_id());
                    novelMap.put("nv_title", novel.getNv_title());
                    novelMap.put("cover_path", novel.getCover_path());
                    Integer epId = epMap.get(novel.getNv_id());
                    novelMap.put("ep_id", epId); // ep_id는 null일 수 있음

                    novelWithEpList.add(novelMap);
                }
                log.info("이피리스트{}", novelWithEpList);
                // model에 novelWithEpList 추가
                model.addAttribute("novelWithEpList", novelWithEpList);
            }
            //추천소설
            List<NovelVO> novelRecommendlist = indexService.getviewRecommend(no);
            log.info("novelRecommendlist: {}", novelRecommendlist);
            model.addAttribute("novelRecommendlist", novelRecommendlist);
            String nickname = indexService.getNicknameByno(no);
            model.addAttribute("nickname", nickname);


        }

        List<NovelVO> list = indexService.top5Views();
        model.addAttribute("list", list);
        List<NovelVO> viewList = indexService.top6Views();
        model.addAttribute("viewList", viewList);
        List<NovelVO> likeList = indexService.top6Likes();
        model.addAttribute("likeList", likeList);
        List<NovelVO> ratingList = indexService.top6Ratings();
        model.addAttribute("ratingList", ratingList);

        log.info("ratingList :{}",ratingList);
        return "index/index";
    }

    @GetMapping("/denied")
    public String denied(Model model) {
        return "index/denied";
    }

    @GetMapping("/bannerList")
    public String bannerList(Model model) {

        return "index/bannerList";
    }

    @GetMapping("/bannerForm")
    public String bannerupload(Model model) {
        List<NovelVO> list = indexService.top5Views();
        model.addAttribute("list", list);
        return "index/bannerForm";
    }

    @GetMapping("/viewtest/{n}")
    @ResponseBody
    public void viewRequestNovels(@PathVariable int n){
        List<Integer> recommendlist = indexService.viewRecommend(n);
        indexService.insert(n,recommendlist);
    }

    @GetMapping("/getfunctions")
    public String getfunctions(@RequestParam String nickname, @RequestParam int coin, Model model) {
        model.addAttribute("nickname", nickname);
        model.addAttribute("coin", coin);
        int no = indexService.getnoBynick(nickname);
        model.addAttribute("no", no);
        return "index/functions";
    }

    @PostMapping("/functionDetails")
    public Map<String,Object> gotoFunctionDetails(@RequestBody Map<String, Object> payload, Model model, HttpSession session) {
        // Access the 'data' key sent in the JSON body
        List<?> dataList = (List<?>) payload.get("data");
        String type = (String) payload.get("type");

        // Store data in the session
        session.setAttribute("dataList", dataList);
        session.setAttribute("type", type);
        log.info("sesstion: {}", session);
        // Redirect to the details page

        Map<String,Object> map = new HashMap<>();
        map.put("ok", true);
        return map;
    }


    @GetMapping("/functionDetailsPage")
    public String functionDetailsPage(Model model, HttpSession session) {

        List<?> dataList = (List<?>) session.getAttribute("dataList");
        String type = (String) session.getAttribute("type");
        log.info("type: {}", type);
        log.info("dataList: {}", dataList);

        model.addAttribute("dataList", dataList);
        model.addAttribute("type", type);

        if ("puchae".equals(type) || "comment".equals(type)) {
            List<Map<String, Integer>> maplist = indexService.machingtitleEpid(dataList);

            List<Map<String, Object>> combinedList = new ArrayList<>();

            for (int i = 0; i < dataList.size(); i++) {
                Object item = dataList.get(i);
                Map<String, Object> map = (Map<String, Object>) item;
                Map<String, Object> combinedMap = new HashMap<>(map);  // 원본 맵 복사

                if ("puchae".equals(type)) {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                    // formattedPuchases 추가
                    String puchases = (String) map.get("puchases");
                    String formattedDate = "N/A";
                    if (puchases != null) {
                        try {
                            LocalDateTime parsedDate = LocalDateTime.parse(puchases, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                            formattedDate = parsedDate.format(formatter);
                        } catch (Exception e) {
                            formattedDate = "Invalid Date Format";
                        }
                    }
                    combinedMap.put("formattedPuchases", formattedDate);
                }

                // maplist의 해당 항목을 추가
                if (i < maplist.size()) {
                    combinedMap.put("map", maplist.get(i));  // 각 항목에 maplist의 값을 추가
                }
                combinedList.add(combinedMap);  // 결합된 맵을 리스트에 추가
            }

           model.addAttribute("combinedList", combinedList);  // 결합된 리스트를 모델에 추가
        }
        log.info("dataList: {}", dataList);

        return "index/functionDetails";
    }

    @GetMapping("/removeall")
    @ResponseBody
    public String removeall(Model model) {
        indexService.removeall();
        return "지웠다.";
    }

}
