package com.test.index;

import com.test.novel.NovelVO;
import com.test.users.UserDAO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
@Slf4j
@Controller
@RequestMapping("/index")
public class IndexController {
    @Autowired
    IndexService indexService;
    @Autowired
    UserDAO userDAO;

    @GetMapping("")
    public String home(Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            String userid = authentication.getName();
            log.info("유저아이디 {}", userid);
            String nickname = userDAO.getNickname(userid);
            log.info("닉네임 {}", nickname);
            model.addAttribute("nickname", nickname);
        } else {
            // 인증되지 않은 사용자를 위한 처리 (예: 기본 닉네임 설정)
            model.addAttribute("nickname", "Guest");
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
