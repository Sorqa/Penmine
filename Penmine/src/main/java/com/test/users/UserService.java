package com.test.users;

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

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserService {

    @Autowired
    private UserDAO userDAO;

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
}
