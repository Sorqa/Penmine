package com.test.novel;

import com.test.users.UserVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Mapper
public interface NovelMapper {
    // 소설 추가 메서드
    int addNovel(NovelVO nv);

    // 카테고리 추가 메서드
    int addNovelCategory(Map<String, Object> params);

    // 태그 추가 메서드
    int addNovelTag(@Param("nv_id") int nv_id, @Param("nvtag_id") int nvTagId);

    // 태그 ID 가져오기 또는 생성
    Integer getOrCreateTagId(@Param("tagName") String tagName);

    Integer getTagId(String tagName);

    Integer createTag(String tagName);

    Integer getLastInsertTagId();

    void insertTag(Map<String, Integer> tags);

    int getUsernoByEmail(String email);

    List<EpisodeVO> getEpListSortedByLatest(int nvId);

    List<EpisodeVO> getEpListSortedByFirst(int nvId);

    void addViewHistory(ViewHistoryVO viewHistory);

    List<NovelVO> getNewNovelsByCategory(String category);

    List<NovelVO> getCurrentNovelsByCategory(String category);

    List<String> getAllCategories();

    UserVO getUserByNo(int userno);

    List<Integer> getNvcIdBySubCategory(String subCategoryUID);

    NovelVO getNovelsBySubCategory(Integer nvId, int userno);

    int okRating(@Param("episode") EpisodeVO ev, @Param("userNo") int userno);

    int insertRatting(@Param("episode") EpisodeVO ev,@Param("userNo") int userno);

    int updateRatting(@Param("episode") EpisodeVO ev,@Param("userNo") int userno);

    List<NovelVO> getCateByRedate(@Param("subCategoryUID") String subCategoryUID,@Param("userno") int userno);

    List<NovelVO> getCateByViews(@Param("subCategoryUID") String subCategoryUID, @Param("userno") int userno);

    List<NovelVO> getCateByFavorite(@Param("subCategoryUID") String subCategoryUID, @Param("userno") int userno);

    List<NovelVO> getCateByRecom(@Param("subCategoryUID") String subCategoryUID, @Param("userno") int userno);

    List<NovelVO> getCateByRating(@Param("subCategoryUID") String subCategoryUID, @Param("userno") int userno);

    List<NovelVO> getOrderByRedate(int userno);

    List<NovelVO> getOrderByViews(int userno);

    List<NovelVO> getOrderByFavorite(int userno);

    List<NovelVO> getOrderByRecom(int userno);

    List<NovelVO> getOrderByRating(int userno);

    List<NovelVO> getEndNovelByEpend(int userno);

    List<Map<String, BigDecimal>> getAllDeleteSender();

    List<Map<String, BigDecimal>> getAllDeleteReceiver();

    int updateIsDelete(Integer key);

    List<Integer> getAllDeleteMsg();

    void DeleteMsg();

    void deleleteDM(Integer i);

    List<Integer> getYesterDay(String category);

    NovelVO getNovels(Integer id);

    List<NovelVO> getCateByName(@Param("subCategoryUID") String subCategoryUID, @Param("userno") int userno);

    List<NovelVO> getOrderByName(int userno);

    List<NovelVO> getLatestList(int userno);

    List<NovelVO> getBestList(int userno);

    List<NovelVO> getEndOrderByRedate(int userno);

    List<NovelVO> getEndOrderBySub(int userno);

    List<NovelVO> getEndOrderByViews(int userno);

    List<NovelVO> getEndOrderByRecom(int userno);

    List<NovelVO> getEndOrderByRating(int userno);

    List<NovelVO> getBestOrderByToday(int userno);

    List<NovelVO> getBestOrderByWeek(int userno);

    List<NovelVO> getBestOrderByMonth(int userno);

    List<NovelVO> searchTitile(@Param("search") String search,@Param("userno") int userno);

    int searchTC(@Param("search")String search);

    int searchNC(@Param("search")String search);

    int searchTAGC(@Param("search")String search);

    List<NovelVO> searchTotal(@Param("search") String search,@Param("userno") int userno);

    List<NovelVO> searchNickname(@Param("search") String search,@Param("userno") int userno);

    List<NovelVO> searchTag(@Param("search") String search,@Param("userno") int userno);

    int searchDC(String search);

    List<NovelVO> searchDesc(@Param("search") String search, @Param("userno") int userno);

    List<NovelVO> getEndBestOrderByToday(int userno);

    List<NovelVO> getEndBestOrderByWeek(int userno);

    List<NovelVO> getEndBestOrderByMonth(int userno);

    int searchTOC(String search);

    List<NovelVO> searchFilterByCondition(String minChapter, String maxChapter, String interval, String orderby, String search, int userno);

    List<NovelVO> CatesearchFilterByCondition(String minChapter, String maxChapter, String interval, String orderby, String search, int userno, List<String> genIds);


    int searchFTC(String minChapter, String maxChapter, String interval, String search);

    int CatesearchFTC(String minChapter, String maxChapter, String interval, String search, List<String> genIds);

    int searchFNC(String minChapter, String maxChapter, String interval, String search, int e);

    int CatesearchFNC(String minChapter, String maxChapter, String interval, String search, List<String> genIds, int e);

    int searchFTAGC(String minChapter, String maxChapter, String interval, String search, int e);

    int CatesearchFTAGC(String minChapter, String maxChapter, String interval, String search, List<String> genIds, int e);

    int searchFDC(String minChapter, String maxChapter, String interval, String search, int e);

    int CatesearchFDC(String minChapter, String maxChapter, String interval, String search, List<String> genIds, int e);

    int searchFTOC(String minChapter, String maxChapter, String interval, String search, int e);

    int CatesearchFTOC(String minChapter, String maxChapter, String interval, String search, List<String> genIds, int e);


    List<NovelVO> searchTotalFilter(String minChapter, String maxChapter, String interval, String orderby, String search, int userno,Integer n, int e);

    List<NovelVO> getBasicNovelInfo(String minChapter, String maxChapter, String interval, String search, List<String> genIds, int userno, Integer n,int e);

    List<NovelVO> getNovelStatistics(List<NovelVO> novelList, String orderby, int userno);

    List<NovelVO> anotherNovels(@Param("nickname") String nickname,@Param("no") int no,@Param("nvid") int nvid);


    List<Map<Integer, Integer>> getCountEp(List<Integer> epIdList, List<Integer> nvIdList);

    int getBeforeEpid(int b, int nvId);

    int getNextEpid(int b, int nvId);

    int getMinEpid(int nvId);

    int getCountEpid(int b, int nvId);

    List<Integer> searchFilterNoEndException(@Param("minChapter")String minChapter, @Param("maxChapter")String maxChapter, @Param("interval")String interval,  @Param("search")String search, @Param("keywords")List<String> keywords, @Param("exIds")List<String> exIds);

    List<NovelVO> getNovelListBYNolistOrderBy(List<Integer> nvList, int userno, String orderby);

    List<Integer> searchFilterCateNoEndException(@Param("minChapter")String minChapter, @Param("maxChapter")String maxChapter, @Param("interval")String interval, @Param("search")String search, @Param("genIds")List<String> genIds,  @Param("keywords")List<String> keywords,@Param("exIds")List<String> exIds);

    List<Integer> searchFilterEndException(@Param("minChapter")String minChapter, @Param("maxChapter")String maxChapter, @Param("interval")String interval, @Param("search")String search, @Param("keywords")List<String> keywords, @Param("exIds")List<String> exIds);

    List<Integer> searchFilterCateEndException(@Param("minChapter")String minChapter, @Param("maxChapter")String maxChapter, @Param("interval")String interval, @Param("search")String search, @Param("genIds")List<String> genIds, @Param("keywords")List<String> keywords, @Param("exIds")List<String> exIds);

    List<NovelVO> searchFilterEnd(@Param("minChapter")String minChapter, @Param("maxChapter")String maxChapter,  @Param("interval")String interval,  @Param("orderby")String orderby, @Param("search")String search, @Param("userno")int userno);

    List<NovelVO> searchFilterCateEnd(@Param("minChapter")String minChapter, @Param("maxChapter")String maxChapter, @Param("interval")String interval, @Param("orderby")String orderby,  @Param("search")String search, @Param("userno")int userno, List<String> genIds);

    int searchFTCEnd(String minChapter, String maxChapter, String interval, String search);

    int CatesearchFTCEnd(String minChapter, String maxChapter, String interval, String search, List<String> genIds);

    int searchFTCNoEndException(String minChapter, String maxChapter, String interval, String search, List<String> keywords, List<String> exIds);

    int CatesearchFTCNoEndException(String minChapter, String maxChapter, String interval, String search, List<String> genIds, List<String> keywords, List<String> exIds);

    int searchFTCEndException(String minChapter, String maxChapter, String interval, String search, List<String> keywords, List<String> exIds);

    int CatesearchFTCEndException(String minChapter, String maxChapter, String interval, String search, List<String> genIds, List<String> keywords, List<String> exIds);

    int searchFNCException(String minChapter, String maxChapter, String interval, String search, int e, List<String> keywords, List<String> exIds);

    int CatesearchFNCException(String minChapter, String maxChapter, String interval, String search, List<String> genIds,int e,List<String> keywords, List<String> exIds);

    int searchFTAGCException(String minChapter, String maxChapter, String interval, String search, int e, List<String> keywords, List<String> exIds);

    int CatesearchFTAGCException(String minChapter, String maxChapter, String interval, String search, List<String> genIds, int e, List<String> keywords, List<String> exIds);

    int searchFDCException(String minChapter, String maxChapter, String interval, String search, int e, List<String> keywords, List<String> exIds);

    int CatesearchFDCException(String minChapter, String maxChapter, String interval, String search, List<String> genIds, int e, List<String> keywords, List<String> exIds);

    int searchFTOCException(String minChapter, String maxChapter, String interval, String search, int e, List<String> keywords, List<String> exIds);

    int CatesearchFTOCException(String minChapter, String maxChapter, String interval, String search, List<String> genIds, int e, List<String> keywords, List<String> exIds);

    List<NovelVO> searchTotalFilterException(String minChapter, String maxChapter, String interval, String orderby, String search, int userno, int nInt, int e, List<String> keywords, List<String> exIds);

    List<NovelVO> CatesearchTotalFilterException(String minChapter, String maxChapter, String interval, String search, List<String> genIds, int userno, int nInt, int e, List<String> keywords, List<String> exIds);


    List<NovelVO> getNovelsByids(List<Integer> novelNumbers);
}
