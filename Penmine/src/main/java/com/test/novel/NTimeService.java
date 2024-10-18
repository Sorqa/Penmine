package com.test.novel;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.nimbusds.oauth2.sdk.util.StringUtils.isNumeric;

@Slf4j
@Service
public class NTimeService {
    @Autowired
    private NovelDAO novelDAO;
    @Autowired
    private CacheManager cacheManager;

    private static final String NOVEL_CACHE_NAME = "novelCache";

    // IP와 에피소드 ID에 대한 마지막 조회 시간을 저장하는 맵
    private Map<String, LocalDateTime> viewRecords = new HashMap<>();

    // IP와 에피소드 ID를 조합하여 고유 키를 생성
    private String generateKey(String ip, int postId) {
        return ip + "_" + postId;
    }

    // 마지막 조회 시간을 반환
    public LocalDateTime getLastViewTime(String ip, int postId) {
        return viewRecords.get(generateKey(ip, postId));
    }

    // 조회 기록을 기록
    public void recordView(String ip, int postId) {
        viewRecords.put(generateKey(ip, postId), LocalDateTime.now());
    }

    // 조회 가능 여부 확인
    public boolean canView(String ip, int postId) {
        LocalDateTime lastViewTime = getLastViewTime(ip, postId);
        if (lastViewTime == null) {
            return true; // 기록이 없으면 조회 가능
        }
        // 서버 시간 기준으로 1시간이 지났는지 확인
        return lastViewTime.isBefore(LocalDateTime.now().minusHours(1));
    }

    // 조회 수 증가
    public boolean incrementViewCount(int postId, String ip) {
        if (canView(ip, postId)) {
            boolean success = novelDAO.incrementViewCount(postId);
            if (success) {
                recordView(ip, postId); // 조회 기록 업데이트
            }
            return success;
        }
        return false; // 조회 불가
    }

    // 5분마다 캐시에 카테고리별 신작과 인기 소설 업데이트
    @Scheduled(fixedRate = 300000) // 5분마다 실행
    public void updateNovelCache() {
        List<String> categories = novelDAO.getAllCategories();
        Cache cache = cacheManager.getCache(NOVEL_CACHE_NAME);

        for (String category : categories) {
            List<NovelVO> newNovels = novelDAO.getNewNovelsByCategory(category);
            List<NovelVO> currentNovels = novelDAO.getCurrentNovelsByCategory(category);
            cache.put("newNovels_" + category, newNovels);
            cache.put("currentNovels_" + category, currentNovels);
        }
    }

    // 매일자정 isDelete 업데이트
    @Scheduled(cron = "0 0 0 * * ?")
    public void updateIsDelete() {
        List<Map<String, BigDecimal>> deletesender = novelDAO.getAllDeleteSender();
        List<Map<String, BigDecimal>> deletereceiver = novelDAO.getAllDeleteReceiver();

        Map<Integer, Integer> senderMap = new HashMap<>();
        for (Map<String, BigDecimal> map : deletesender) {
            Integer msId = null;
            Integer deleteSender = null;

            for (Map.Entry<String, BigDecimal> entry : map.entrySet()) {
                if (entry.getKey().equals("MS_ID")) {
                    msId = entry.getValue().intValue();
                } else if (entry.getKey().equals("DELETESENDER")) {
                    deleteSender = entry.getValue().intValue();
                }
            }

            if (msId != null && deleteSender != null) {
                senderMap.put(msId, deleteSender);
            }
        }

        Map<Integer, Integer> receiverMap = new HashMap<>();
        for (Map<String, BigDecimal> map : deletereceiver) {
            Integer msIds = null;
            Integer deleteReceiver = null;

            for (Map.Entry<String, BigDecimal> entry : map.entrySet()) {
                if (entry.getKey().equals("MS_ID")) {
                    msIds = entry.getValue().intValue();
                } else if (entry.getKey().equals("DELETERECEIVER")) {
                    deleteReceiver = entry.getValue().intValue();
                }
            }

            if (msIds != null && deleteReceiver != null) {
                receiverMap.put(msIds, deleteReceiver);
            }
        }


        for (Map.Entry<Integer, Integer> senderEntry : senderMap.entrySet()) {
            Integer senderKey = senderEntry.getKey();
            Integer senderValue = senderEntry.getValue();

            Integer receiverValue = receiverMap.get(senderKey);

            if (receiverValue != null && senderValue == 0 && receiverValue == 0) {
                int i = novelDAO.updateIsDelete(senderKey); // senderKey를 사용하여 삭제
            }
        }
    }

    // 월단위로 쪽지 삭제
    @Scheduled(cron = "0 0 0 1 * ?")
    public void DeleteMsg() {
       List<Integer> isDeleteMsg = novelDAO.getAllIsDeleteMsg();
       novelDAO.delete();
       for(Integer i : isDeleteMsg){
            novelDAO.deleteDM(i);
       }
       log.info("삭제되었음");
    }

    // 매일자정
    @Scheduled(cron = "0 0 0 * * ?")
    public void updateNovelCacheBest() {
        List<String> categories = novelDAO.getAllCategories();
        Cache cache = cacheManager.getCache(NOVEL_CACHE_NAME);

        for (String category : categories) {
            List<NovelVO> bestNovels = novelDAO.getBestNovelsByCategory(category);
            cache.put("bestNovels_" + category, bestNovels);
        }
        log.info("왔을까");
    }
}
