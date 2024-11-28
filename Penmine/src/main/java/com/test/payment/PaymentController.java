package com.test.payment;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.siot.IamportRestClient.IamportClient;
import com.siot.IamportRestClient.exception.IamportResponseException;
import com.siot.IamportRestClient.response.IamportResponse;
import com.siot.IamportRestClient.response.Payment;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Controller
@RequestMapping("/pp")
public class PaymentController {
    @Autowired
    PortOneService portOneService;

    private final IamportClient iamportClient;


    @Autowired
    public PaymentController(@Value("${REST_API_KEY}") String restApiKey,
                             @Value("${REST_API_SECRET}") String restApiSecret) {
        this.iamportClient = new IamportClient(restApiKey, restApiSecret);
    }

    @ResponseBody
    @RequestMapping("/verify/{imp_uid}")
    public IamportResponse<Payment> paymentByImpUid(@PathVariable("imp_uid") String imp_uid)
            throws IamportResponseException, IOException {
        log.info("콘듵로러");
        // 결제 검증
        return iamportClient.paymentByImpUid(imp_uid);

        /*
        imp_uid (아임포트 결제 고유 ID) ,merchant_uid (가맹점 주문 고유 ID)
        imp_uid: 아임포트가 결제 시 자동으로 생성하는 결제 고유 ID. 아임포트의 결제 데이터를 조회할 때 사용.
        merchant_uid: 가맹점이 주문을 구분하기 위해 직접 생성하는 주문 고유 ID. 가맹점 내부적으로 주문 관리에 사용.
        */
    }

    @PostMapping("/insertPay")
    @ResponseBody
    public Map<String, Object> insertPay(@RequestParam String imp_uid, @RequestParam String merchant_uid, @RequestParam Integer amount) {
        Map<String, Object> result = new HashMap<>();
        int p = portOneService.insertPay(imp_uid,merchant_uid,amount);
        if(p > 0) {
            result.put("success", true);
        }else{
            result.put("success", false);
        }
        return result;
    }


    @PostMapping("/cancel")
    public ResponseEntity<Map<String, Object>> cancelPayment(@RequestBody Map<String, Object> cancelRequest) throws JsonProcessingException {
        // 클라이언트에서 넘어온 데이터
        String merchantUid = (String) cancelRequest.get("merchant_uid");
        int cancelAmount = (int) cancelRequest.get("cancel_request_amount");
        String reason = (String) cancelRequest.get("reason");

        // 포트원 토큰 발급
        String token = portOneService.getPortOneToken();

        // 결제 취소 요청
        ResponseEntity<Map> responseEntity = portOneService.cancelPayment(token, merchantUid, cancelAmount, reason);
        Map<String, Object> cancelResponse = responseEntity.getBody();

        log.info("취소요청 응답 {}", cancelResponse);
        // 응답 결과 반환
        return ResponseEntity.ok(cancelResponse);

    }

    @PostMapping("/refundPay")
    @ResponseBody
    public Map<String, Object> refundPayment(@RequestParam("imp_uid") String impuid,
                                             @RequestParam("amount") int amount)  {

        Map<String, Object> result = new HashMap<>();
        int re = portOneService.updateRefund(impuid,amount);
        if(re > 0) {
            result.put("success", true);
        }else{
           result.put("success", false);
        }
        return result;
    }

    @GetMapping("/payment")
    public String payment() {
        return "/pay";
    }

    @GetMapping("/OkCoin")
    @ResponseBody
    public Map<String, Object> OkCoin()  {
        Map<String, Object> result = new HashMap<>();
        boolean coin = portOneService.OkCoin();
        result.put("success", coin);
        return result;
    }

    @GetMapping("/getCoin")
    @ResponseBody
    public int getCoin() {
        return portOneService.getCoin();
    }

    //내역 확인
    @GetMapping("/coinList")
    @ResponseBody
    public List<PaymentVO> getCoinList() {
        return portOneService.getcoinList();
    }



}