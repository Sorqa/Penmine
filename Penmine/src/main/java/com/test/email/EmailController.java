package com.test.email;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import jakarta.servlet.http.HttpSession;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Slf4j
@Controller
@RequestMapping("/mail")
public class EmailController
{
    @Autowired
    private EmailService svc;


    @GetMapping("/test/{email}/{username}")
    public void sendTestMail(HttpSession session,@PathVariable String email,@PathVariable String username) throws UnsupportedEncodingException {
        boolean isSent = svc.sendHTMLMessage(email);
        //boolean isSent = svc.sendAttachMail();

    }

    @GetMapping("/testpw/{email}/{username}")
    public void sendpwMail(HttpSession session,@PathVariable String email,@PathVariable String username) throws UnsupportedEncodingException {
        boolean isSent = svc.sendHTMLMessage(email);
        //boolean isSent = svc.sendAttachMail();

    }

    @GetMapping("/auth/{code}")  // 보낸 메일에서 이용자가 인증 링크를 클릭했을 때
    @ResponseBody
    public String index(@PathVariable("code")String returnCode, HttpSession session)
    {
        String authCode = (String)session.getAttribute("authCode");
        if(returnCode.equals(authCode)) {
            return "이메일 인증 성공";
        }
        log.info("인증코드 확인={}", returnCode);
        return "이메일 인증 실패";
    }
}