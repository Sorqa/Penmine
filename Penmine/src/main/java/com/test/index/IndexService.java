package com.test.index;

import com.test.message.MessageService;
import com.test.novel.CommentDTO;
import com.test.novel.NovelService;
import com.test.novel.NovelVO;
import com.test.novel.Puchased;
import com.test.users.UserService;
import com.test.users.UserVO;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.angus.mail.imap.protocol.Item;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class IndexService {
    @Autowired
    IndexDAO indexDAO;

    @Autowired
    RecommendRepository recommendRepository;

    private final RestTemplate restTemplate;
    private final UserService userService;
    @Autowired
    private NovelService novelService;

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
        return indexDAO.subNovelEP(nlist,novelService.getUserno());
    }

    @Transactional
    public List<NovelVO> getviewRecommend(int no) {
        List<Integer> nvids = recommendRepository.findNvIdsByUserNo(no);
        if (nvids == null || nvids.isEmpty()) {
            int clusteid = indexDAO.getClusterId(no);
            List<Integer> list = sumviewRecommend(clusteid,no);
            nvids = list;
        }
        List<NovelVO> list = indexDAO.getNovelListByid(nvids,no);
        return list;
    }

    //나중에 확인할 것, 지우기도
    private List<Integer> sumviewRecommend(int clusteid,int no) {
        List<Integer> userlist = indexDAO.getUsernoListBygroupid(clusteid);
        List<Integer> list1 = new ArrayList<>();
        if(userlist != null) {
            for(int userno : userlist) {
                List<Integer> nvids = indexDAO.getViewNvlistByno(userno);
                if(nvids == null || nvids.isEmpty()) {

                }else{
                    list1.addAll(nvids);
                }
            }
        }

        if (!list1.isEmpty()) {
            log.info(list1.toString());
        }else{
            List<Integer> nvids = indexDAO.getRandomnvid();
            list1.addAll(nvids);
        }

        //List<Integer> list1 = viewRecommend(clusteid);
        //List<Integer> list2 = viewRecommend2(no);
        //list1.addAll(list2);
        //List<Integer> viewnvid = indexDAO.getViewNvlistByno(no);
        //log.info(viewnvid.toString());
        //list1.retainAll(viewnvid); //제대로 안지움
        //log.info(list1.toString());
        // 리스트의 최대 크기를 20으로 제한
        if (list1.size() > 20) {
            list1 = list1.subList(0, 20); // 첫 20개만 유지
        }

        // Recommend 객체 저장
        for (int nvid : list1) {
            Recommend recommend = new Recommend(); // Recommend 객체 생성
            recommend.setUserNo(no);
            recommend.setNvId(nvid);
            recommendRepository.save(recommend);          // 저장
        }

        return list1;
    }

    /*
    public List<Integer> viewRecommend(int clusteid) {
        String url = "http://15.156.6.109:8080/viewRecommend/" + clusteid;

        ResponseEntity<Map<String, List<Integer>>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<Map<String, List<Integer>>>() {}
        );

        List<Integer> recommendList = response.getBody().get("top20");
        System.out.println("Status Code: " + response.getStatusCodeValue());
        System.out.println("Response Body: " + response.getBody()); //Response Body: {Recommend=[16, 11, 15, 32, 13, 4, 12, 5, 2, 17]}
        log.info("Response Body:{} ",recommendList); //Response Body:{Recommend=[16, 11, 15, 32, 13, 4, 12, 5, 2, 17]}

        return recommendList;
    }*/
/*
    public List<Integer> viewRecommend2(int n) {
        String url = "http://220.67.113.231:8000/viewRecommend2/" + n;

        ResponseEntity<Map<String, List<Integer>>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<Map<String, List<Integer>>>() {}
        );

        List<Integer> recommendList = response.getBody().get("top20");
        System.out.println("Status Code: " + response.getStatusCodeValue());
        System.out.println("Response Body: " + response.getBody());
        log.info("Response Body:{} ",recommendList);

        return recommendList;
    }
*/
    public List<NovelVO> getNovelListByid(List<Integer> recommendlist, int no) {
        return indexDAO.getNovelListByid(recommendlist,no);
    }

    public void insert(int n,List<Integer> recommendlist) {
        indexDAO.insertRecommend(n,recommendlist);
    }

    public List<NovelVO> getNovelListByno(int no) {
        return indexDAO.getNovelListByno(no);
    }

    public String getNicknameByno(int no) {
        return indexDAO.getUserByno(no);
    }

    public int getnoBynick(String nickname) {
        return indexDAO.getnoBynick(nickname);
    }


    public List<Map<String, Integer>> machingtitleEpid(List<?> dataList) {
        List<Map<String, Integer>> mapList = new ArrayList<>();

        // dataList에서 각 항목을 반복하면서
        for (int i = 0; i < dataList.size(); i++) {
            // dataList 항목을 CommentDTO나 Puchased 타입으로 캐스팅
            Object item = dataList.get(i);

            Integer epId = null;

            // item이 CommentDTO일 경우
            if (item instanceof Map) {
                // item이 Map 타입인 경우
                Map<String, Object> map = (Map<String, Object>) item;
                epId = (Integer) map.get("epId");
            } else if (item instanceof CommentDTO) {
                // item이 CommentDTO 타입인 경우
                epId = ((CommentDTO) item).getEpId();
            } else if (item instanceof Puchased) {
                // item이 Puchased 타입인 경우
                epId = ((Puchased) item).getEpId();
            }

            // epId가 null이 아니라면, indexDAO를 호출
            if (epId != null) {
                log.info("epid {}", epId);
                // epId를 매개변수로 전달하여 매칭
                Map<String, Integer> map = indexDAO.machingtitleEpid(epId);
                mapList.add(map);
            }
            log.info("maplist: {}",mapList);
        }

        return mapList;
    }


    public void removeall() {
        recommendRepository.deleteAll();
    }

    public List<NovelVO> top6Views() {
        List<NovelVO> list = indexDAO.top6Views();
        return list;
    }

    public List<NovelVO> top6Likes() {
        List<NovelVO> list = indexDAO.top6Likes();
        return list;
    }

    public List<NovelVO> top6Ratings() {
        List<NovelVO> list = indexDAO.top6Ratings();
        return list;
    }
}
