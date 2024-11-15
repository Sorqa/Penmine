package com.test.taste;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Controller
@RequestMapping("/taste")
public class TasteController {

    @Autowired
    private TasteService tasteService;

    @GetMapping("")
    public String taste() {
        return "taste/tastegpt";
    }

    @GetMapping("/make")
    @ResponseBody
    public String make() {
        tasteService.make_pdf();
        return null;
    }

    @PostMapping("/Recommend")
    @ResponseBody
    public Map<String,Object> recommend(@RequestParam Map<String, String> params) {
        // 1. 전달받은 데이터 확인
        String genre = params.get("genre");
        String element = params.get("element");
        String mood = params.get("mood");
        String background = params.get("background");
        String subject = params.get("subject");
        log.info("장르{},요소{},분위기{},배경{},주제{}",genre,element,mood,background,subject);
        String request = "장르는 "+genre+" 중요하게 생각하는 요소는 "+element+" 분위기는 "+mood+" 배경은 "+background+" 선호하는 소재나 주제는 "+subject +" 입니다.";



        // 2. 추천 로직 구현
        // ... 추천 알고리즘에 따라 소설 목록 생성
        //List<Book> recommendedBooks = // 추천된 책 목록

        // 3. 결과 반환
        //return ResponseEntity.ok(new ObjectMapper().writeValueAsString(recommendedBooks));
        Map<String,Object> map = new HashMap<>();
        map.put("genre",genre);
        return map;
    }

}
