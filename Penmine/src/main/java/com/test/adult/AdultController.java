package com.test.adult;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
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
            // 요청 본문을 HttpEntity로 감싸기
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON); // JSON 형식으로 설정


            Map<String, String> tokenRequest = new HashMap<>();
            tokenRequest.put("imp_key", apiKey);
            tokenRequest.put("imp_secret", apiSecret);
            log.info("토큰 요청 본문: {}", tokenRequest);

            ObjectMapper objectMapper = new ObjectMapper();
            String jsonBody = objectMapper.writeValueAsString(tokenRequest);


            HttpEntity<String> tokenEntity = new HttpEntity<>(jsonBody, headers);
            log.info("Token Entity: {}", tokenEntity);

            ResponseEntity<Map<String, Object>> tokenResponse = restTemplate.exchange(
                    tokenUrl,
            HttpMethod.POST,
                    tokenEntity,
                    new ParameterizedTypeReference<Map<String, Object>>() {}
            );

            log.info("IAMPORT 서버 응답: {}", tokenResponse);

            Map<String, Object> body = tokenResponse.getBody();
            String accessToken = null;


            if (body != null && body.get("response") != null) {
                Map<String, Object> response = (Map<String, Object>) body.get("response");
                accessToken = (String) response.get("access_token");
                log.info("Access Token: {}", accessToken);
            }


            if (accessToken != null) {

                // imp_uid로 인증 정보 조회
                HttpHeaders apiHeaders = new HttpHeaders();
                apiHeaders.set("Authorization", accessToken);

                HttpEntity<?> apiEntity = new HttpEntity<>(apiHeaders);

                String certificationUrl = "https://api.iamport.kr/certifications/" + impUid; // 실제 URL로 수정 필요
                ResponseEntity<String> certificationResponse = restTemplate.exchange(certificationUrl, HttpMethod.GET, apiEntity, String.class);

                String certificationsInfo = certificationResponse.getBody();
                log.info(certificationsInfo.toString());

                // 인증 정보 처리
                ObjectMapper objectMapper2 = new ObjectMapper();
                Map<String, Object> responseMap = objectMapper2.readValue(certificationsInfo, Map.class);

                // "response" 객체 추출
                Map<String, Object> response = (Map<String, Object>) responseMap.get("response");

                // "birthday" 값 추출
                String birthday = (String) response.get("birthday");
                log.info("Extracted Birthday: {}", birthday);

                // 연령 제한 로직
                if (new SimpleDateFormat("yyyy").format(new SimpleDateFormat("yyyyMMdd").parse(birthday)).compareTo("2005") <= 0) {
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
            log.error("예외 발생: {}", e.getMessage());
            return ResponseEntity.status(500).body("인증 오류 발생"); // 에러 응답
        }

    }
}
