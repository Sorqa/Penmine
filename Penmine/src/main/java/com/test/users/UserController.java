package com.test.users;

import com.test.message.MessageDto;
import com.test.novel.CommentDTO;
import com.test.novel.CommentVO;
import com.test.novel.NovelVO;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ResolvableType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Controller
@RequestMapping("")
public class UserController {
    @Autowired
    private UserService userService;
    @Autowired
    private UserDAO userDAO;
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;



    public UserController(ClientRegistrationRepository clientRegistrationRepository) {
        this.clientRegistrationRepository = clientRegistrationRepository;
    }


    // 루트 경로로 들어왔을 때 소설 메인 페이지로 리다이렉트
    @GetMapping("/")
    public String redirectToNovelMain() {
        return "redirect:/index"; // 소설 메인 페이지 경로로 리다이렉트
    }

    private static final String authorizationRequestBaseUri = "oauth2/authorization";
    Map<String, String> oauth2AuthenticationUrls = new HashMap<>();
    private final ClientRegistrationRepository clientRegistrationRepository;

    @GetMapping("/login")
    public String getLoginPage(Model model) throws Exception {

        Iterable<ClientRegistration> clientRegistrations = null;
        ResolvableType type = ResolvableType.forInstance(clientRegistrationRepository).as(Iterable.class);
        if(type != ResolvableType.NONE && ClientRegistration.class.isAssignableFrom(type.resolveGenerics()[0])) {
            clientRegistrations = (Iterable<ClientRegistration>) clientRegistrationRepository;
        }
        assert clientRegistrations != null;
        clientRegistrations.forEach(registration -> oauth2AuthenticationUrls.put(registration.getRegistrationId(),
                authorizationRequestBaseUri + "/" + registration.getRegistrationId()));
        model.addAttribute("urls", oauth2AuthenticationUrls);

        return "users/login";
    }

    @GetMapping("/login/{oauth2}")
    public String login(@PathVariable String oauth2, HttpServletResponse httpServletResponse) throws Exception {
        return "redirect:/oauth2/authorization/" + oauth2;
    }


    @GetMapping("/loginForm")
    public String loginForm(@RequestParam(value = "error", required = false) String error,
                            @RequestParam(value = "logout", required = false) String logout, Model model) {
        if (error != null && error.equals("T")) {
            model.addAttribute("error", "Invalid userid or password");
        } else if (logout != null && logout.equals("T")) {
            model.addAttribute("message", "You have logged out successfully");
        }
        return "users/loginForm";
    }

    @GetMapping("/loginSession")
    public String loginSession(HttpSession session, Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserDetails) {
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String username = userDetails.getUsername();

            UserVO user = userDAO.getUserByID(username);
            session.setAttribute("user", user);
        }
        return "redirect:/index";
    }
    @GetMapping("/join")
    public String joinForm(Model model) {
        model.addAttribute("userVO", new UserVO());
        return "users/joinForm";
    }

    @PostMapping("/join")
    @ResponseBody
    public Map<String, Object> join(@ModelAttribute("userVO") UserVO userVO, @RequestParam("allGenres") String allGenres) {
        List<Integer> genres = Arrays.stream(allGenres.split(","))
                .map(Integer::parseInt)
                .collect(Collectors.toList());
        userVO.setGenres(genres);
        log.info("ge:{}",genres);
        userService.registerUser(userVO);
        log.info("워야");
        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        return response;  // 가입 후 로그인 페이지로 리다이렉트redirect:
    }

    @GetMapping("/profile/{no}")
    public String profile(@PathVariable("no") int userno, Model model) {
        // 사용자 정보 조회
        String nickname = userService.getNicknameByNo(userno);
        model.addAttribute("nickname", nickname);
        // 구독한 소설 목록 조회
        List<NovelVO> subNovels = userService.getSubscribedNovels(userno);
        List<Map<Integer, Integer>> eplist = userService.getSubNovelsList(subNovels);
        log.info("eplist 내용: {}", eplist);

        if(!(eplist == null)) {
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
            List<Map<String, Object>> subscribedNovels = new ArrayList<>();

            for (NovelVO novel : subNovels) {
                Map<String, Object> novelMap = new HashMap<>();
                novelMap.put("nv_id", novel.getNv_id());
                novelMap.put("nv_title", novel.getNv_title());
                novelMap.put("cover_path", novel.getCover_path());
                novelMap.put("nickname", novel.getNickname());
                novelMap.put("subscribeCount", novel.getSubscribeCount());
                novelMap.put("likeCount", novel.getLikeCount());
                novelMap.put("commentCount", novel.getCommentCount());
                novelMap.put("totalViews", novel.getTotalViews());
                novelMap.put("isSubscribed",novel.getIsSubscribed());
                novelMap.put("totalRating", novel.getTotalRating());


                Integer epId = epMap.get(novel.getNv_id());
                novelMap.put("ep_id", epId); // ep_id는 null일 수 있음

                subscribedNovels.add(novelMap);
            }
            model.addAttribute("subscribedNovels", subscribedNovels);
        }

        // 작성한 댓글 목록 조회
        List<CommentDTO> userComments = userService.getCommentsByUser(userno);
        model.addAttribute("userComments", userComments);
        // 작성한 소설 목록 조회
        List<NovelVO> authoredNovels = userService.getNovelsByAuthor(userno);
        model.addAttribute("authoredNovels", authoredNovels);
        // 현재 인증된 사용자 username 가져오기
        String viewerUser = getAuthenticatedUsername();
        model.addAttribute("viewerUser", viewerUser);

        return "users/profile";
    }


    public String getAuthenticatedUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            return authentication.getName(); // username 반환
        }
        return null; // 인증되지 않은 경우 null 반환
    }


    @GetMapping("/findid")
    public String findid(Model model,@RequestParam(required = false) String email,@RequestParam(required = false) String username) {
        if(email != null && username != null) {
            model.addAttribute("email", email);
            model.addAttribute("username", username);

            UserVO user = userService.getUserByNameAndEmail(username, email);

            if (user != null) {
                model.addAttribute("user", user);
            }
        }
        model.addAttribute("user",null);
        return "users/findid";
    }

    @GetMapping("/findpwForm")
    public String findpwForm() {
        return "users/findpwForm";
    }

    @GetMapping("/findpw")
    public String findpw(Model model,@RequestParam(required = false) String email,@RequestParam(required = false) String username) {
        if(email != null && username != null) {
            model.addAttribute("email", email);
            model.addAttribute("username", username);
            UserVO user = userService.getUserByNameAndEmail(username, email);
            if (user != null) {
                model.addAttribute("user", user);
            }
        }
        model.addAttribute("user",null);
        return "users/findpw";
    }

    @PostMapping("/scanID")
    @ResponseBody
    public Map<String,Integer> scanID(@RequestBody Map<String, String> request) {
        String userid = request.get("userid");
        Map<String,Integer> map = userService.scanID(userid);
        return map;
    }

    @PostMapping("/scanNameAndEmail")
    @ResponseBody
    public Map<String, Integer> scanNameAndEmail(@RequestBody Map<String, String> requestData) {
        String username = requestData.get("username");
        String email = requestData.get("email");
        Map<String, Integer> response = new HashMap<>();
        Integer exist = userService.scanNameAndEmail(username,email);
        if(exist != null) {response.put("exist", exist);}
        else{response.put("exist", 0);}

        return response;
    }

    @PostMapping("/verifyAuthCode")
    @ResponseBody
    public Map<String,Object> verifyAuthCode(@RequestBody Map<String, String> request, HttpSession session,Model model) {
        String certificateNumber = request.get("certificate_number");
        String username = request.get("username");
        String email = request.get("email");
        String authCode = (String) session.getAttribute("authCode");

        boolean isValid = authCode != null && authCode.equals(certificateNumber);

        Map<String,Object> response = new HashMap<>();
        response.put("valid", isValid);

        if (isValid) {
            UserVO user = userService.getUserByNameAndEmail(username, email);

            if (user != null) {
                response.put("user", user);  // 유저 정보 응답에 추가
            }
        }
        return response;
    }

    @PostMapping("/updatepwdByID")
    @ResponseBody
    public Map<String,Integer> updatepwdByID(@RequestBody Map<String, String> request, HttpSession session,Model model) {
        String newpwd = request.get("newpwd");
        String savedUserId = request.get("savedUserId");
        Map<String,Integer> response = userService.updatepwdByID(newpwd,savedUserId);
        return response;
    }

    @PostMapping("/bookmark")
    @ResponseBody
    public Map<String,Object> bookmark(@RequestBody Map<String, Object> requestData) {
        String ev_id = (String) requestData.get("ev_id");
        String nv_id = (String) requestData.get("nv_id");
        String text = (String) requestData.get("text");
        log.info("ev_id는 {},nv_id는 {},makr{}",ev_id,nv_id,text);
        int i = userService.savepoint(Integer.parseInt(ev_id),Integer.parseInt(nv_id),text);
        Map<String,Object> response = new HashMap<>();
        response.put("result", i);

        return response;
    }

    @PostMapping("/getBookMark")
    @ResponseBody
    public List<Map<String, Object>> getBookMark(@RequestParam int nvid) {
        return userService.getBookMark(nvid);
    }

    @PostMapping("/deleteBookMark")
    @ResponseBody
    @Transactional
    public Map<String,Object> deleteBookMark(@RequestParam int scid) {
        Map<String,Object> response = new HashMap<>();
        userService.deleteBookMark(scid);
        response.put("success", 1);
        return response;
    }

    @GetMapping("/updateAdult")
    public String updateAdult(){
        userService.updateAdult();
        return "redirect:index";
    }


}
