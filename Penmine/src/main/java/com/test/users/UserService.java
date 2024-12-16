package com.test.users;

import com.test.chat.ChatRoomRepository;
import com.test.index.IndexService;
import com.test.message.MessageDto;
import com.test.novel.CommentDTO;
import com.test.novel.CommentVO;
import com.test.novel.NovelService;
import com.test.novel.NovelVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class UserService {

    @Autowired
    private UserDAO userDAO;
    @Autowired
    private SaveRepository saveRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;
    @Autowired
    private NovelService novelService;

    @Autowired
    private IndexService indexService;


    @Transactional
    public void registerUser(UserVO userVO) {
        // 비밀번호 암호화
        String encodedPassword = passwordEncoder.encode(userVO.getPassword());
        userVO.setPassword(encodedPassword);
        // 사용자 정보 저장
        userDAO.insertUser(userVO);

        // 기본 권한 설정
        userDAO.insertAuthority(userVO.getUserid(), "ROLE_USER");

        //그룹 id 저장
        int no = getUserno(userVO.getNickname());
        userDAO.insertGroup(no,userVO.getBirth(),userVO.getGender(),userVO.getGenres());
    }



    public int getUserno(String nickname) {
        return userDAO.getUserno(nickname);
    }

    public List<NovelVO> getSubscribedNovels(int profileUserno) {
        int userno = novelService.getUserno();
        return userDAO.getSubscribedNovels(userno, profileUserno);
    }



    public List<CommentDTO> getCommentsByUser(int profileUserno) {
        int userno = novelService.getUserno();
        return userDAO.getCommentsByUser(userno, profileUserno);
    }

    public List<NovelVO> getNovelsByAuthor(int profileUserno) {
        int userno = novelService.getUserno();
        return userDAO.getNovelsByAuthor(userno, profileUserno);
    }

    public Integer scanNameAndEmail(String username, String email) {
        return userDAO.scanNameAndEmail(username,email);
    }

    public UserVO getUserByNameAndEmail(String username, String email) {
        return userDAO.getUserByNameAndEmail(username,email);
    }

    public Map<String, Integer> scanID(String userid) {
        Map<String, Integer> map = new HashMap<String, Integer>();
        Integer m = userDAO.scanID(userid);
        map.put("id",m);
        return map;
    }

    public Map<String, Integer> updatepwdByID(String newpwd, String savedUserId) {
        Map<String, Integer> map = new HashMap<String, Integer>();
        String encodedPwd = passwordEncoder.encode(newpwd);
        Integer m = userDAO.updatepwdByID(encodedPwd,savedUserId);
        map.put("ok",m);
        return map;
    }

    public String getNicknameByNo(int userno) {
        return userDAO.getNicknameByNo(userno);
    }

    public int savepoint(int ep_id, int nv_id, String text) {
        Optional<Savescript> existingScript = saveRepository.findByNvIdAndUserNoAndEpIdAndText(nv_id, novelService.getUserno(),ep_id,text);

        Savescript savescript;
        if (existingScript.isPresent()) {
            // 기존 데이터 업데이트
            savescript = existingScript.get();
           // savescript.setEpId(ep_id);
            savescript.setText(text);
        } else {
            // 새 데이터 삽입
            savescript = new Savescript();
            savescript.setEpId(ep_id);
            savescript.setNvId(nv_id);
            savescript.setText(text);
            savescript.setUserNo(novelService.getUserno());
        }

        // 저장 (업데이트 또는 삽입)
        saveRepository.save(savescript);
        return 1; // 성공적으로 수행된 경우 반환
    }

    public List<Map<String, Object>> getBookMark(int nvid) {
        int userNo = novelService.getUserno(); // 사용자 ID를 가져옵니다
        List<Savescript> list = saveRepository.findByNvIdAndUserNoOrderByEpIdAsc(nvid, userNo); // 정렬된 결과 반환log
        log.info("리스트{}",list);
        List<Map<Integer, Integer>> eplist = novelService.getCountEp(list);
        log.info("eplist 내용: {}", eplist);

        if (eplist != null && !eplist.isEmpty()) {
            // `eplist`를 `Map` 형태로 변환하여 `nv_id`를 키로 사용
            Map<Integer, Integer> epMap = eplist.stream()
                    .filter(map -> map.get("EP_ID") != null && map.get("POSITION") != null) // 대문자 사용
                    .collect(Collectors.toMap(
                            map -> {
                                Object nvIdObj = map.get("EP_ID");
                                if (nvIdObj instanceof BigDecimal) {
                                    return ((BigDecimal) nvIdObj).intValue(); // BigDecimal일 경우
                                } else if (nvIdObj instanceof Integer) {
                                    return (Integer) nvIdObj; // Integer일 경우
                                }
                                return null; // 둘 다 아닐 경우
                            },
                            map -> {
                                Object epIdObj = map.get("POSITION");
                                if (epIdObj instanceof BigDecimal) {
                                    return ((BigDecimal) epIdObj).intValue(); // BigDecimal일 경우
                                } else if (epIdObj instanceof Integer) {
                                    return (Integer) epIdObj; // Integer일 경우
                                }
                                return null; // 둘 다 아닐 경우
                            }
                    ));


            List<Map<String, Object>> novelWithEpList = new ArrayList<>();

            for (Savescript save : list) {
                Map<String, Object> map = new HashMap<>();
                map.put("scid", save.getScid());
                Integer rn = epMap.get(save.getEpId());
                map.put("epId", save.getEpId());
                map.put("nv_id", save.getNvId());
                map.put("see", save.getSee());
                map.put("text", save.getText());
                map.put("count",rn);
                novelWithEpList.add(map);
            }
            return novelWithEpList; // 정렬된 결과 반환
        }else{
            return null;
        }
    }


    public void deleteBookMark(int scid) {
        saveRepository.deleteById(Long.valueOf(scid));
    }

    public List<Map<Integer, Integer>> getSubNovelsList(List<NovelVO> subNovels) {
        return indexService.subNovelEP(subNovels);
    }

    public void updateAdult() {
        int no = novelService.getUserno();
        userDAO.updateAdult(no);
    }


}
