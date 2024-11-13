package com.test.index;

import com.test.message.MessageService;
import com.test.novel.NovelVO;
import com.test.users.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class IndexService {
    @Autowired
    IndexDAO indexDAO;

    private final RestTemplate restTemplate;
    private final UserService userService;

    @Autowired
    @Lazy
    public IndexService(RestTemplate restTemplate, UserService userService) {
        this.restTemplate = restTemplate;
        this.userService = userService;
    }

    public List<NovelVO> top5Views() {
        List<NovelVO> list = indexDAO.top5Views();
        return list;
    }

    public String getNicknameByEmail(String email) {
        return indexDAO.getNicknameByEmail(email);
    }

    public int getUserno(String userid) {
        return indexDAO.getUserno(userid);
    }

    public int getUsernoByEmail(String email) {
        return indexDAO.getUsernoByEmail(email);
    }

    public int getNotRead(int no) {
        return indexDAO.getNotRead(no);
    }

    public List<NovelVO> subNovel(int no) {
        return indexDAO.subNovelList(no);
    }

    public List<Map<Integer, Integer>> subNovelEP(List<NovelVO> nlist) {
        return indexDAO.subNovelEP(nlist);
    }

    public List<Integer> viewRecommend(int n) {
        String url = "http://220.67.113.231:8000/viewRecommend/" + n;

        ResponseEntity<Map<String, List<Integer>>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<Map<String, List<Integer>>>() {}
        );

        List<Integer> recommendList = response.getBody().get("Recommend");
        System.out.println("Status Code: " + response.getStatusCodeValue());
        System.out.println("Response Body: " + response.getBody()); //Response Body: {Recommend=[16, 11, 15, 32, 13, 4, 12, 5, 2, 17]}
        log.info("Response Body:{} ",recommendList); //Response Body:{Recommend=[16, 11, 15, 32, 13, 4, 12, 5, 2, 17]}
        return recommendList;
    }

    public List<NovelVO> getNovelListByid(List<Integer> recommendlist, int no) {
        return indexDAO.getNovelListByid(recommendlist,no);
    }

    public void insert(int n,List<Integer> recommendlist) {
        indexDAO.insertRecommend(n,recommendlist);
    }

    public List<NovelVO> getNovelListByno(int no) {
        return indexDAO.getNovelListByno(no);
    }
}
