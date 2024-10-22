package com.test.adult;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.client.RestTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Controller
@RequestMapping("/adult")
public class AdultController {

    private final String API_URL = "https://api.portone.kr/certifications/";

    @GetMapping("/en")
    public String adult(){

        return "/adult";
    }

    @PostMapping("/certifications")
    public ResponseEntity<?> verifyCertification(@RequestBody Map<String, String> request) throws ParseException {
        String impUid = request.get("imp_uid");
        log.info("유아이디는{}", impUid);
        // API 키와 비밀을 환경 변수나 안전한 방법으로 관리해야 함
        String apiKey = System.getenv("REST_API_KEY");
        String apiSecret = System.getenv("REST_API_SECRET");

        RestTemplate restTemplate = new RestTemplate();

        // 인증 토큰 요청
        String tokenUrl = "https://api.portone.kr/getToken";
        Map<String, String> tokenRequest = new HashMap<>();
        tokenRequest.put("imp_key", apiKey);
        tokenRequest.put("imp_secret", apiSecret);

        ResponseEntity<Map> tokenResponse = restTemplate.postForEntity(tokenUrl, tokenRequest, Map.class);
        String accessToken = (String) tokenResponse.getBody().get("access_token");

        // imp_uid로 인증 정보 조회
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);

        ResponseEntity<Map> certificationResponse = restTemplate.exchange(API_URL + impUid, HttpMethod.GET, new HttpEntity<>(headers), Map.class);
        Map<String, Object> certificationsInfo = certificationResponse.getBody();

        // 인증 정보 처리
        String name = (String) certificationsInfo.get("name");
        String birth = (String) certificationsInfo.get("birth");

        // 연령 제한 로직
        if (new SimpleDateFormat("yyyy").format(new SimpleDateFormat("yyyyMMdd").parse(birth)).compareTo("2005") <= 0) {
            // 연령 만족
            return ResponseEntity.ok("인증 성공");
        } else {
            // 연령 미달
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("연령 미달");
        }
    }
}
