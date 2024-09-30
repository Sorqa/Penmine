package com.test.adult;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class AdultService {
    private static final String API_KEY = "3238018606344780";
    private static final String API_SECRET = "Clbi7hJY4xORmjNUotj3FlXtFl77bWRBhp3k6cwoP8qyopgE4nVvzjUwk6S1SHwTGlm8qgoJjS7WDtV9";

    private final String IAMPORT_SECRET_KEY = "{IAMPORT_SECRET_KEY}";
    private final String IAMPORT_API_URL = "https://api.iamport.kr/payments/";

    public boolean checkCertification(String impUid) {
        String url = IAMPORT_API_URL + impUid;
        RestTemplate restTemplate = new RestTemplate();

        // Iamport API 호출
        try {
            String response = restTemplate.getForObject(url, String.class);
            // TODO: response에서 인증 결과를 확인하여 성인 여부 판단
            // 실제 Iamport API의 응답 형식에 따라 처리해야 함
            // 예시로 true 반환
            return true;
        } catch (Exception e) {
            // API 호출 실패 시 예외 처리
            e.printStackTrace();
            return false;
        }
    }
}
