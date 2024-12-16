package com.test.payment;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.test.novel.NovelService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class PortOneService {

    @Autowired
    private NovelService novelService;

    @Autowired
    private PortDAO portDAO;

    @Value("${REST_API_KEY}")
    private String API_KEY;
    @Value("${REST_API_SECRET}")
    private String API_SECRET;


    // 포트원 API 토큰 발급
    public String getPortOneToken() throws JsonProcessingException {
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, String> body = new HashMap<>();
        body.put("imp_key", API_KEY);
        body.put("imp_secret", API_SECRET);

        System.out.println("imp_key: " + API_KEY);

        ObjectMapper objectMapper = new ObjectMapper();
        String jsonBody = objectMapper.writeValueAsString(body);

        HttpEntity<String> entity = new HttpEntity<>(jsonBody, headers);
        ResponseEntity<Map> response = restTemplate.postForEntity("https://api.iamport.kr/users/getToken", entity, Map.class);
        log.info("response: {}", response);
        Map<String, Object> responseBody = response.getBody();
        String token = (String) ((Map) responseBody.get("response")).get("access_token");

        return token;
    }


    // 결제 취소 요청 메서드
    public ResponseEntity<Map> cancelPayment(String token, String merchantUid, int cancelAmount, String reason) throws JsonProcessingException {

        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token); // 발급받은 토큰을 헤더에 추가
        headers.setContentType(MediaType.APPLICATION_JSON);

        // 요청 데이터 구성
        Map<String, Object> body = new HashMap<>();
        body.put("merchant_uid", merchantUid); // 취소할 주문 번호
        body.put("cancel_request_amount", cancelAmount); // 취소할 금액
        body.put("reason", reason); // 취소 사유

        PaymentVO paymentVO = portDAO.getByMerchentUid(merchantUid);
        int amount = paymentVO.getAmount();
        int cancel = paymentVO.getCancelamount();
        // 환불 가능 금액(= 결제금액 - 환불 된 총 금액) 계산
        int cancelableAmount = amount - cancel;
        if (cancelableAmount <= 0) {
            // 이미 전액 환불된 경우
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "이미 전액환불된 주문입니다.");
            return ResponseEntity.status(400).body(errorResponse);
        }

        body.put("checksum", cancelableAmount);

        ObjectMapper objectMapper = new ObjectMapper();
        String jsonBody = objectMapper.writeValueAsString(body);
        HttpEntity<String> entity = new HttpEntity<>(jsonBody, headers);

        // 포트원 결제 취소 API 호출
        ResponseEntity<Map> response = restTemplate.postForEntity("https://api.iamport.kr/payments/cancel", entity, Map.class);
        log.info("response: {}", response);

        return response;
    }

    public int insertPay(String impUid, String merchantUid, Integer amount) {
        int p = portDAO.insertPay(impUid,merchantUid,amount,novelService.getUserno());
        return p;
    }

    public int updateRefund(String impuid, int amount) {
        return portDAO.updateRefund(impuid,amount);
    }

    public Boolean OkCoin() {
        int coin = portDAO.OkCoin(novelService.getUserno());
        if(coin >= 120) {
            portDAO.updateCancel(novelService.getUserno());
            return true;
        }else{
            return false;
        }
    }

    public int getCoin() {
        int coin = portDAO.getCoin(novelService.getUserno());
        return coin;
    }

    public List<PaymentVO> getcoinList() {
        return portDAO.getcoinList(novelService.getUserno());
    }
}
