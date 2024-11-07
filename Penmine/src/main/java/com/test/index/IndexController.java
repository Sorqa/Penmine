package com.test.index;

import com.test.novel.NovelService;
import com.test.novel.NovelVO;
import com.test.users.UserDAO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import org.springframework.security.core.GrantedAuthority;

import java.math.BigDecimal;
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

            //List<Integer> recommendlist = indexService.viewRecommend(no);
            //List<NovelVO> novelRecommendlist = indexService.getNovelListByid(recommendlist,no);
            //log.info("novelRecommendlist: {}", novelRecommendlist);
            //model.addAttribute("novelRecommendlist", novelRecommendlist);

        }

        List<NovelVO> list = indexService.top5Views();
        model.addAttribute("list", list);
        log.info(list.toString());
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

    @GetMapping("/viewtest")
    @ResponseBody
    public void viewRequestNovels(){
        indexService.viewRecommend(1);
    }



}
