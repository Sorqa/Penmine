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

import java.util.List;
import java.util.Map;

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
        int no = 0;

        if (authentication != null) {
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
            model.addAttribute("no", no);
            //int mes = indexService.getNotRead(no);
            /*if (mes > 0) {
                model.addAttribute("mes", mes);
            }*/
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




}
