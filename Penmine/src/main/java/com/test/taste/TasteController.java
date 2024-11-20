package com.test.taste;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Controller
@RequestMapping("/taste")
public class TasteController {

    @Autowired
    private TasteService tasteService;

    private final ChatClient aiClient;

    private final VectorStore vectorStore;

    @Value("classpath:/rag-prompt-template.st")
    private Resource ragPromptTemplate;

    /* Constructor Injection : 생성자를 통해서 스프링의 빈들을 주입한다 */
    public TasteController(ChatClient aiClient, VectorStore vectorStore) {
        this.aiClient = aiClient;
        this.vectorStore = vectorStore;
    }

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

    private String preprocessQuestion(String question) {
        // 불필요한 문장 제거 및 키워드 추출
        return question.replace("중요하게 생각하는 요소는", "")
                .replace("분위기는", "")
                .replace("배경은", "")
                .replace("선호하는 소재나 주제는", "")
                .trim();
    }

    @PostMapping("/Answer")
    @ResponseBody
    public List<String> answer(@RequestBody Question question) {

        // 요청에서 question 데이터 추출 및 파싱
        String questionJson =  question.question();

        // JSON 문자열을 Map으로 변환
        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, String> questionCriteria;
        try {
            questionCriteria = objectMapper.readValue(questionJson, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            log.error("JSON 파싱 오류", e);
            return List.of("Invalid question format");
        }

        // 추출한 기준값으로 검색 쿼리 생성
        String genre = questionCriteria.getOrDefault("genre", "");
        String characterTrait = questionCriteria.getOrDefault("character_trait", "");
        String theme = questionCriteria.getOrDefault("theme", "");
        String tone = questionCriteria.getOrDefault("tone", "");



        /*
        // 검색 쿼리 구성
        String searchQuery = String.format(
                "genre: %s^3 (tags: %s OR tags: %s OR tags: %s) \" +\n" +
                        "                \"(description: %s OR description: %s OR description: %s) \" +\n" +
                        "                \"(content: %s OR content: %s OR content: %s)",
                genre, characterTrait, theme, tone, characterTrait, theme, tone, characterTrait, theme, tone
        );-*/
        String searchQuery = String.format(
                "genre : %s",
                genre
        );

// similaritySearch 실행
        List<Document> similarDocuments = vectorStore
                .similaritySearch(SearchRequest.query(searchQuery).withTopK(20));
        System.out.println(similarDocuments);
// 첫 번째 검색 결과의 ID를 추출
        List<String> documentContents = similarDocuments.stream()
                .map(Document::getContent)
                .toList();

        List<List<String>> ids =new ArrayList<>();
        for (String contents : documentContents) {
            List<String> idList = tasteService.findId(contents);
            ids.add(idList);
        }
        List<String> flatIdList = new ArrayList<>();
        for (List<String> idSubList : ids) {
            flatIdList.addAll(idSubList);
        }

        String idQuery = flatIdList.isEmpty() ? "NO_ID" : String.join(" OR ", flatIdList);
        System.out.println(idQuery);
// ID를 기반으로 검색 범위 제한
        String secondSearchQuery = String.format(
                "id: (%s)^5 AND genre: %s^3 AND %s,%s,%s",
                idQuery, genre, characterTrait, theme, tone

        );

// 두 번째 검색 실행
        List<Document> secondSimilarDocuments = vectorStore
                .similaritySearch(SearchRequest.query(secondSearchQuery).withTopK(6));


        /*
        // similaritySearch 실행
        List<Document> similarDocuments = vectorStore
                .similaritySearch(SearchRequest.query(searchQuery).withTopK(5));*/

        List<String> contentList = secondSimilarDocuments.stream()
                .map(Document::getContent)
                .toList();
        return contentList;
    }



    @PostMapping("/Recommend")
    @ResponseBody
    public Answer recommend(@RequestBody Question question) {
        //String processedQuestion = preprocessQuestion(question.question());

        List<Document> similarDocuments = vectorStore
                .similaritySearch(SearchRequest.query(question.question()).withTopK(4));

        List<String> contentList = similarDocuments.stream()
                .map(Document::getContent)
                .toList();

        System.out.println("전송할 문서들: " + contentList);

        try {
            ObjectMapper objectMapper = new ObjectMapper();
            String jsonPayload = objectMapper.writeValueAsString(
                    aiClient.prompt()
                            .user(userSpec -> userSpec
                                    .text(ragPromptTemplate)
                                    .param("input", question.question())
                                    .param("documents", String.join("\n", contentList)))
            );
            System.out.println("JSON Payload: " + jsonPayload);
        } catch (Exception e) {
            e.printStackTrace();
        }
        /*
        List<String> contentList = topDocuments.stream()
                .map(Document::getContent)
                .toList();
        System.out.println(contentList);
        //gpt에게 전송되는 내용 확인할 때 아래의 코드 사용

        try {
            ObjectMapper objectMapper = new ObjectMapper();
            String jsonPayload = objectMapper.writeValueAsString(
                aiClient.prompt()
                    .user(userSpec -> userSpec
                        .text(ragPromptTemplate)
                        .param("input", question.question())
                        .param("documents", String.join("\n", contentList)))
            );
            System.out.println("JSON Payload: " + jsonPayload);
        } catch (Exception e) {
            e.printStackTrace();
        }*/
		/*
		JSON Payload: {"userText":"You are a librarian, recommending to users about novels included in the document set.\r\nUse the information in the Documents section to provide answers to 1 correct novel's number. If unsure or if there is an answer\r\nNot found in the Docs section, just state that you don't know the answer.\r\n\r\nQUESTION:\r\n{input}\r\n\r\nDOCUMENTS:\r\n{documents}","systemText":"","chatOptions":{"streamUsage":false,"model":"gpt-4o-mini","temperature":0.7},"media":[],"functionNames":[],"functionCallbacks":[],"messages":[],"userParams":{"input":"주인공의 성격은 사랑스러운 중요하게 생각하는 요소는 캐릭터 분위기는 밝고 유쾌한 배경은 판타지 선호하는 소재나 주제는 사랑 입니다.","documents":"비교해서 눈에 띄게 매력적인 한 남자의 옆모습이 보인다. \n\n장르: 드라마 \n\n태그: 추리물\n\n소설 번호: 105 \n\n소설 제목: 사내 복지는 악령 퇴치부터 시작합니다 \n\n소설 소개: 호랑이띠 신입 사원 X 토끼띠 도련님 과장귀신 때려잡는 통쾌한 오피스 액션 퇴마물!\"이상한 \n\n일을 겪고 있는 사원들을 찾아서최대한 해결해 주시면 좋겠습니다.\" \n\n소설 내용: 아무 문제 없이 평탄히 흐르던 고정석의 인생이 이상한 길로 흐르기 시작한 것은 퇴근길 차안\n\n에서였다. \n\n장르: 드라마 \n\n태그: 악령, 액션, 퇴마\n\n소설 번호: 106 \n\n소설 제목: 서비스 음료, 나왔습니다 \n\n소설 소개: 하루아침에 기자에서 백수가 된 우미에게, 삼촌은 짧은 메시지를 남기고 하와이로 떠나버렸다\n\n. 문제는, 형사였던 아버지를 닮아 뼛속까지 현장체질인 우미에게 카페생활은 몹시 지루하다는 것. \n\n소설 내용: 드르르륵.오전 9시.세계 각지의 아름다운 풍경 사진들이 곳곳에 걸려 있는 조용한 카페에 적\n\n막을 깨는 핸드폰 진동음이 울려 퍼졌다.원목 테이블 위에서 하염없이 떨고 있는 휴대폰의 주인은 이 카\n\n페의 만녀 알바생 '도우미'.그녀는 지금 테이블 바로 앞 2인용 소파 위에 몸을 구긴채 잠들어 있었다.웨이\n\n브 진 긴 머리를 하나로 질끈 올려 묶었던 머리는 어느 새 힘없이 축 늘어져 모로 누워있는 그녀의 뺨을 반\n\n쯤 뒤덮고 있었다.겨우 한 시간 반이었다.40시간을 넘게 마와리를 돌며, 기삿거리를 찾아 보고한 뒤 기절\n\n한듯 잠이 든 시각.\n소설 제목: 경영은 됐고 돈만 쓰고 싶습니다 \n\n소설 소개: 빛나는 재능을 지닌 작가.갑자기 닥친 병으로 죽게 되었는데.그에게 찾아온 기상천외한 기회\n\n.내가 재벌 3세로 다시 태어났다고?게다가 의무는 없고 권리만 있는 차남으로! \n\n소설 내용: 서른다섯.결코 어리지 않은 나이.친구들은 하나둘 자리를 잡아 가는 이때....젠장,나는 고등학\n\n교 급식실에서 알바를 하고 있다.\"허억.허어억.\"더워서 그런가.매일 오르는 언덕이 유난히 가파르게 느껴\n\n졌다. \n\n장르: 현대판타지 \n\n태그: 경영/기업, 환생, 재벌\n\n소설 번호: 44 \n\n소설 제목: 괴담에 떨어져도 출근을 해야 하는구나 \n\n소설 소개: 소중한 연차까지 내고 갈 정도로 좋아하던 '어떤 현대판타지' 팝업 이벤트.그리고 그날, 그 현\n\n판 속으로 빙의당했다.무려 유명 대기업에 막 취직한 신입사원으로!집에 보내주세요, 제발.※특이사항 : \n\n장르가 괴담임. \n\n소설 내용: 달칵,달칵.클릭이 끝났다.외계인 상점이 장바구니에 담은 품폭들을 일목요연하게 보여주었다\n\n.내가 구매할 건..그렇다 나는 효과 뻥튀기 물약과 할인 품목을 구매했다.이유는 간단했다.'나머지를 못 \n\n씁니다.....'흡혈 무기? 듣기야 멋있다. 하지만 전제가 있다.귀신에게 칼 들고 달려들어야 한단 거지...'쫄\n\n보가 그런 멍청한 짓 하면 죽어...' \n\n장르: 현대판타지 \n\n태그: 회사원, 고인물, 착각, 미스테리\n\n소설 번호: 45 \n\n소설 제목: 국정원 요원 천재배우로 환생 \n\n소설 소개: 배우를 꿈꾸던 국정원 요원.\n삼류 무공서 하나 사서 익힌 비루한 삶을 살았지만, 그래도 무공을 사랑했다. 당연히 누구보다 열심히 무\n\n공을 익혔다.주변에선 그깟 삼류 무공 익혀서 어디 쓸 것이냐며,포기하고 주제에 맞게 살라고 하였지만 \n\n조금도 신경쓰지 않았다.애초에 어디에 쓰기 위해서 익히는 게 아니었다.무강은 그저 기억도 흐릿한 어린 \n\n시절, 우연히 보았던 이름 모를 고수가 보여주었던 무공을 따라 하고 싶었다.그 아름다움을, 그 강렬한 무\n\n공의 전율을 자신의 손과 몸으로 직접 펼쳐 보이고 싶었다. \n\n장르: 무협 \n\n태그: 퓨전, 남궁, 명문세가\n\n소설 번호: 60 \n\n소설 제목: 남궁세가 천재 외손자 \n\n소설 소개: 멸문지화라는 재앙.그 재앙 앞에서 열 살 하현은 어머니의 유언에 따라 외가인 남궁세가로 도\n\n망친다.그리고 그곳에서 펼쳐지는 그의 천재적인 재능. \n\n소설 내용: 어두운 밤. 두 모자가 손을 잡고 숲길을 뛰어가고 있었다.누군가 그 모습을 본다면 야밤에 무\n\n슨 산책이냐고 할 수도 있겠지만, 그들의 급박한 표정을 보고, 몰아치는 숨소리를 듣는다면 그 누구라도 \n\n그런 태평한 상황이 아니라는 것을 알 수 있을 정도였다.\"하악-하악- 하현아.다리를 움직여라. 조금만 더 \n\n가면 된다!:\"네...!어머니!\"사실 말이 좋아 뛰어가는 것이지, 실상은 앞서 달리는 여인이 그녀의 아들을 \n\n거의 끌고 가는 것이나 다름없었다.그녀가 펼치는 신법으로 보아 나름대로 상승의 무공을 익힌 듯 보였지\n꽃처럼 화려하고 고운, 그야말로 공주님 같은 차림새로, '그 \n\n애'는 내 앞에 있다.나는 벌떡 몸을 일으켰다.\"뭐야?\"\"쟤 왜 저래?\"사방에 경악한 신음이 울린다.저 애와 \n\n지금 나는 그림으로 그린 것처럼 대조적이다. \n\n장르: 로맨스판타지 \n\n태그: 회귀물, 복수물, 운명\n\n소설 번호: 100 \n\n소설 제목: 만 년 만에 귀환한 플레이어 \n\n소설 소개: 어느 날, 갑작스럽게 지옥으로 떨어졌다.가진 것은살고 싶다는 갈망과 포식의 권능뿐.일천의 \n\n지옥부터 구천의 지옥까지.수만, 수십만의 악마를 잡아먹었고. \n\n소설 내용: 구천지옥. 가장 강력한 악마들만이 모여있다는 아홉번째 지옥.끊임없이 타오르는 불길, 뒤틀\n\n린 대지와 핏빛으로 물든 하늘. 그 속에서 구천지옥의 악마들은 영원히 이어지는 싸움을 반복하고 있었다\n\n. 누가 최강인지 가리는 싸움이 아니었다. 그것은 이미 지난 만년동안의 전투로 정해져 있었으니까. 구천\n\n지옥의 중심, 황량한 대지에 이질적인 성 하나가 오롯이 존재했다.모든 악마들의 정점. 7개의 세력으로 \n\n나눠졌던 지옥을 통일시킨 마왕이 머물고 있는 장소.거대한 왕좌 \n\n장르: 판타지 \n\n태그: 하렘, 귀환, 차원이동\n\n소설 번호: 101 \n\n소설 제목: 루시드 드림 \n\n소설 소개: “우리가 어른이 될 수 있을까?”어른들이 잠든 세계, 멈추어 버린 오늘모두가 두려웠지만 아무\n\n도 뒷걸음질 치지 않았다 \n\n소설 내용: 정말 미쳐 버릴 것 같아. 엄마는 대체 어디다 정신을 두고 사는 거야? 오늘은 가스레인지에 냄\n\n비를 올려놓고 잠든 거 있지?"},"systemParams":{},"advisors":[{"name":"CallAroundAdvisor","order":2147483647},{"name":"StreamAroundAdvisor","order":2147483647},{"name":"CallAroundAdvisor","order":2147483647},{"name":"StreamAroundAdvisor","order":2147483647}],"advisorParams":{},"toolContext":{}}
		 */

        String answer = aiClient.prompt()
                .user(userSpec -> userSpec
                        .text(ragPromptTemplate)
                        .param("input", question.question())
                        .param("documents", String.join("\n", contentList)))
                .call()
                .content();

        return new Answer(answer);
    }

    //open pdf
    @GetMapping("/read")
    @ResponseBody
    public String read() throws IOException {
       return tasteService.readPdf();

    }

}
