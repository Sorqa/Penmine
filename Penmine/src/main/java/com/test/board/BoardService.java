package com.test.board;


import com.test.users.UserVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
@Slf4j
@Service
//@Repository
public class BoardService {

    @Autowired
    private BoardDAO bdao;

    public int getUserno() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null) {
            Object principal = authentication.getPrincipal();

            if (principal instanceof UserDetails) {
                UserDetails userDetails = (UserDetails) principal;
                String username = userDetails.getUsername();

                // Fetch userno from the database using username
                return bdao.getUserno(username);
            }else if (principal instanceof OAuth2User) {
                OAuth2User oAuth2User = (OAuth2User) principal;

                // Retrieve user attributes
                Map<String, Object> attributes = oAuth2User.getAttributes();
                String email = null;

                // Kakao email extraction
                if (attributes.containsKey("kakao_account")) {
                    Map<String, Object> kakaoAccount = (Map<String, Object>) attributes.get("kakao_account");
                    email = (String) kakaoAccount.get("email");

                    // Naver email extraction
                } else if (attributes.containsKey("response")) {
                    Map<String, Object> naverResponse = (Map<String, Object>) attributes.get("response");
                    email = (String) naverResponse.get("email");

                    // Google email extraction
                } else if (attributes.containsKey("email")) {
                    email = (String) attributes.get("email");
                }

                // Log the extracted email
                log.info("이메일: " + email);

                // Return user number by email
                if (email != null) {
                    return bdao.getUsernoByEmail(email);
                }
            }

        }
        // No authenticated user or userno found
        return -1;
    }

    public int addPost(Post p) {
        System.out.println(p);
        p.setUserno(getUserno());
        int key = bdao.addPost(p);
        return key;
    }

    public Post getPostById(int postId) {
        Post post = bdao.getPost(postId);
        return post;
    }

    public List<Post> getList(Board board) {
        List<Post> list =bdao.getList(board);
        return list;
    }

    public int deleteBoardImg(String deleteList) {
        // deleteList는 삭제할 이미지 ID의 콤마로 구분된 문자열
        // 예를 들어 "1,2,3" 형태로 되어있다고 가정
        String[] imgIds = deleteList.split(",");

        // 배열을 리스트로 변환하고, 정수형 리스트로 변환
        List<Integer> imgIdList = Arrays.stream(imgIds)
                .map(Integer::parseInt)
                .collect(Collectors.toList());

        // 해당 이미지 ID들을 삭제하는 쿼리 호출
        return bdao.deleteBoardImages(imgIdList);


    }
    public int updatePost(Post post) {
        int key = bdao.updatePost(post);
        return key;
    }

    public Map<String, Boolean> deletePost(int postid) {
        Map<String, Boolean> map = new HashMap<>();
        int rows = bdao.deletePost(postid);
        map.put("deleted", rows>0);
        return map;
    }

    public void inputViews(int postId) {
        bdao.inputViews(postId);
    }

    public List<Post> getSearchByF(String opt, String keyword) {
        keyword = "%" + keyword + "%";
        switch(opt) {
            case "title":
                List<Post> list = bdao.freelistByTitle(keyword);
                return list;
            case "ticont":
                List<Post> list2 = bdao.freelistByTitleANDCont(keyword);
                return list2;
            case "content":
                List<Post> list3 = bdao.freelistByCont(keyword);
                return list3;
            default:
                List<Post> list4 = null;
                log.info("내용,제목 아닌 제3");
                return list4;

        }
    }

    public List<Post> getSearchByR(String opt, String keyword) {
        keyword = "%" + keyword + "%";
        switch(opt) {
            case "title":
                log.info("제목옴");
                List<Post> list = bdao.replylistByTitle(keyword);
                return list;
            case "ticont":
                log.info("내용과제목옴");
                List<Post> list2 = bdao.replylistByTitleANDCont(keyword);
                return list2;
            case "content":
                log.info("내용옴");
                List<Post> list3 = bdao.replylistByCont(keyword);
                return list3;
            default:
                List<Post> list4 = null;
                log.info("내용,제목 아닌 제3");
                return list4;

        }

    }

    public int deltecomment(int commentId) {
        return bdao.deletecommentByCommentId(commentId);
    }

    public List<Post> getBestList() {
        return bdao.getBestList();
    }

    public List<Post> getSearchByB(String opt, String keyword) {
        keyword = "%" + keyword + "%";
        switch(opt) {
            case "title":
                List<Post> list = bdao.BestByTitle(keyword);
                return list;
            case "ticont":
                List<Post> list2 = bdao.BestByTitleANDCont(keyword);
                return list2;
            case "content":

                List<Post> list3 = bdao.BestByCont(keyword);
                return list3;
            default:
                List<Post> list4 = null;
                log.info("내용,제목 아닌 제3");
                return list4;

        }

    }


    public UserVO getUserByno() {
        int no = getUserno();
        if(no != -1){
            return bdao.getUserByno(no);
        }
        return null;
    }
}
