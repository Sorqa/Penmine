package com.test.adult;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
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

    private final String API_URL = "https://api.iamport.kr/certifications/";
    @Value("${REST_API_KEY}")
    private String apiKey;
    @Value("${REST_API_SECRET}")
    private String apiSecret;



    @GetMapping("/en")
    public String adult(){

        return "/adult";
    }

    @PostMapping("/certifications")
    public ResponseEntity<?> verifyCertification(@RequestBody Map<String, String> request) throws ParseException {
        String impUid = request.get("imp_uid");
        log.info("유아이디는{}", impUid);
        // API 키와 비밀을 환경 변수나 안전한 방법으로 관리해야 함
       // String apiKey = apiKey;
        log.info("API Key: {}", apiKey);
        log.info("API Secret: {}", apiSecret);
        //String apiSecret = System.getenv("${app.REST_API_SECRET}");

        RestTemplate restTemplate = new RestTemplate();

        try {
            // 인증 토큰 요청
            String tokenUrl = "https://api.iamport.kr/users/getToken";
            Map<String, String> tokenRequest = new HashMap<>();
            tokenRequest.put("imp_key", apiKey);
            tokenRequest.put("imp_secret", apiSecret);

            // 요청 본문을 HttpEntity로 감싸기
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON); // JSON 형식으로 설정
            log.info("토큰 요청 본문: {}", tokenRequest);

            HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(tokenRequest, headers);

            ResponseEntity<Map> tokenResponse = restTemplate.postForEntity(tokenUrl, requestEntity, Map.class);
            log.info("tokenResponse: {}", tokenResponse);
            if (tokenResponse.getStatusCode().is2xxSuccessful() && tokenResponse.getBody() != null) {
                String accessToken = (String) tokenResponse.getBody().get("access_token");

                // imp_uid로 인증 정보 조회
                HttpHeaders certHeaders = new HttpHeaders();
                certHeaders.setBearerAuth(accessToken);

                String certificationUrl = "https://api.iamport.kr/certifications/" + impUid; // 실제 URL로 수정 필요
                ResponseEntity<Map> certificationResponse = restTemplate.exchange(certificationUrl, HttpMethod.GET, new HttpEntity<>(certHeaders), Map.class);
                Map<String, Object> certificationsInfo = certificationResponse.getBody();
                log.info(certificationsInfo.toString());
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
            } else {
            log.error("인증 토큰 요청 실패: {}", tokenResponse.getBody());
            return ResponseEntity.status(400).body("인증 토큰 요청 실패");
        }

        } catch (Exception e) {
            log.error("인증 오류 발생: {}", e.getMessage());
            return ResponseEntity.status(500).body("인증 오류 발생"); // 에러 응답
        }

    }
}
