package com.test.adult;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@Controller
@RequestMapping("/adult")
public class AdultController {

    @Autowired
    private AdultService adultService;

    @GetMapping("form")
    public String showForm() {
        return "adult"; // 'src/main/resources/templates/adult.html' 파일을 반환
    }

    @PostMapping("verify")
    @ResponseBody
    public Map<String, Object> verifyCertification(@RequestBody Map<String, String> request) {
        String impUid = request.get("imp_uid");
        boolean isValid = adultService.checkCertification(impUid);
        return Map.of("valid", isValid);
    }
}
