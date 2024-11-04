package com.test.users;

import com.test.chat.ChatRoomRepository;
import com.test.novel.CommentDTO;
import com.test.novel.CommentVO;
import com.test.novel.NovelService;
import com.test.novel.NovelVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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

    public void registerUser(UserVO userVO) {
        // 비밀번호 암호화
        String encodedPassword = passwordEncoder.encode(userVO.getPassword());
        userVO.setPassword(encodedPassword);
        // 사용자 정보 저장
        userDAO.insertUser(userVO);

        // 기본 권한 설정
        userDAO.insertAuthority(userVO.getUserid(), "ROLE_USER");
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
        Optional<Savescript> existingScript = saveRepository.findByNvIdAndUserNo(nv_id, novelService.getUserno());

        Savescript savescript;
        if (existingScript.isPresent()) {
            // 기존 데이터 업데이트
            savescript = existingScript.get();
            savescript.setEpId(ep_id);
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
}
