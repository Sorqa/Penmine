package com.test.taste;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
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

    //private final VectorStore vectorStore;

    private final EmbeddingModel embeddingModel;

    private String vectorStorePath = "src/main/resources/static/tmp/vectorstore.json";

    @Value("classpath:/rag-prompt-template.st")
    private Resource ragPromptTemplate;

    /* Constructor Injection : 생성자를 통해서 스프링의 빈들을 주입한다 */
    public TasteController(ChatClient aiClient,EmbeddingModel embeddingModel) {
        this.aiClient = aiClient;
        this.embeddingModel = embeddingModel;
        //this.vectorStore = vectorStore;
    }

    @GetMapping("")
    public String taste() throws IOException {
        /*
        String uploadDir = System.getProperty("user.dir") + "/uploads";
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs(); // 디렉토리 생성
            System.out.println("Upload directory created at: " + uploadDir);
        }

        String vectorStorePath = uploadDir + "/vectorstore.json";
*/
        String absolutePath = new File("").getAbsolutePath() + "/" + vectorStorePath;

        File vectorStoreFile = new File(absolutePath);
        String relativePath = "src/main/resources/static/tmp/";
        String absolutePath2 = new File("").getAbsolutePath() + "/" + relativePath;

        File directory = new File(absolutePath2);
        if (!directory.exists()) {
            directory.mkdirs();  // 디렉터리 생성
        }

        if (vectorStoreFile.exists()) { // load existing vector store if exists
            log.info("벡터 주소: {}", vectorStoreFile.getAbsolutePath());
            log.info("vector 저장소 있음");
            return "taste/tastegpt";
        } else { //
            vectorStoreFile.mkdirs();
            return "redirect:taste/make";
        }
    }

    @GetMapping("/make")
    @Transactional
    public String make() throws IOException {
        tasteService.make_pdf();
        tasteService.make_vectorstore(embeddingModel);
        return "taste/tastegpt";
    }
/*
@Bean
SimpleVectorStore simpleVectorStore(EmbeddingModel embeddingModel) throws IOException {  // EmbeddingModel:문서의 벡터화
    //ClassPathResource resource = new ClassPathResource("static/");
    //String resource = "src/main/resources/static/";
    //String absolutePath = resource.getAbsolutePath();
    //.out.println("Absolute path: " + absolutePath);
    String uploadDir = System.getProperty("user.dir") + "/uploads";
    File dir = new File(uploadDir);
    if (!dir.exists()) {
        dir.mkdirs(); // 디렉토리 생성
        System.out.println("Upload directory created at: " + uploadDir);
    }

    //String relativePath = "src/main/resources/static";
    //String absolutePath = new File("").getAbsolutePath() + "/" + relativePath;
    //File directory = new File(absolutePath);
    System.out.println("Absolute path: " + uploadDir);
    // String absolutePath = "static/";
    String vectorStorePath = uploadDir + "/vectorstore.json";

    SimpleVectorStore simpleVectorStore = new SimpleVectorStore(embeddingModel);
    File vectorStoreFile = new File(vectorStorePath);

    if (vectorStoreFile.exists()) { // load existing vector store if exists
        simpleVectorStore.load(vectorStoreFile);
    } else { // otherwise load the documents and save the vector store
        String Dir = System.getProperty("user.dir") + "/src/main/resources/static";
        File dir2 = new File(Dir);
        if (!dir2.exists()) {
            // 디렉토리 생성
            System.out.println("없어요 스테틱 directory created at: " + Dir);
        }
        String pdpath = Dir + "/document/novels.pdf";
        TikaDocumentReader documentReader = new TikaDocumentReader(pdpath);
        List<Document> documents = documentReader.get();
        TextSplitter textSplitter = new TokenTextSplitter();
        List<Document> splitDocuments = textSplitter.apply(documents);
        simpleVectorStore.add(splitDocuments);     // 문서 벡터화
        simpleVectorStore.save(vectorStoreFile);   // 파일에 저장
    }
    return simpleVectorStore;
}*/

    @PostMapping("/Recommend")
    @ResponseBody
    public Answer recommend(@RequestBody Question question) throws IOException {
        /*
        String absolutePath = new File("").getAbsolutePath() + "/" + vectorStorePath;

        File vectorStoreFile = new File(absolutePath);

        SimpleVectorStore vectorStore = new SimpleVectorStore(embeddingModel);
        vectorStore.load(vectorStoreFile);
*/
// 클래스패스에서 파일을 읽는 방법
        Resource resource = new ClassPathResource("static/tmp/vectorstore.json");

        if (!resource.exists()) {
            throw new FileNotFoundException("Resource not found: " + vectorStorePath);
        }

// 파일을 사용할 코드
        SimpleVectorStore vectorStore = new SimpleVectorStore(embeddingModel);
        vectorStore.load(resource);


        // 요청에서 question 데이터 추출 및 파싱
        String questionJson =  question.question();

        // JSON 문자열을 Map으로 변환
        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, String> questionCriteria;
        try {
            questionCriteria = objectMapper.readValue(questionJson, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            log.error("JSON 파싱 오류", e);
            return new Answer("JSON 파싱 오류"+e);
        }

        // 추출한 기준값으로 검색 쿼리 생성
        String genre = questionCriteria.getOrDefault("genre", "");
        String characterTrait = questionCriteria.getOrDefault("character_trait", "");
        String theme = questionCriteria.getOrDefault("theme", "");
        String tone = questionCriteria.getOrDefault("tone", "");

        // 검색 쿼리 구성
        String searchQuery = String.format(
                "%s 인 장르",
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
                "id: (%s)^5 인것 중에서 genre: %s 그리고 %s,%s,%s 이 content,title,tags,description 에 포함된것",
                idQuery, genre, characterTrait, theme, tone
        );
//"id: (%s)^5 인것 중에서 %s 장르를 기반으로 하고, %s 주인공이 등장하며, %s 이야기가 중심입니다. 또한, 전체적인 분위기는 %s입니다.
// id: (%s)^5 인것 중에서 genre: %s^3 AND %s,%s,%s
        List<Document> secondSimilarDocuments = vectorStore
                .similaritySearch(SearchRequest.query(secondSearchQuery).withTopK(6));

        List<String> contentList = secondSimilarDocuments.stream()
                .map(Document::getContent)
                .toList();


        String aiSearchQuery = String.format(
                "%s 장르를 기반으로 하고, %s 주인공이 등장하며, %s 이야기가 중심입니다. 또한, 전체적인 분위기는 %s입니다.",
                genre, characterTrait, theme, tone
        );
        Question question1 = new Question(aiSearchQuery);
        try {
            ObjectMapper objectMapper2 = new ObjectMapper();
            String jsonPayload = objectMapper2.writeValueAsString(
                    aiClient.prompt()
                            .user(userSpec -> userSpec
                                    .text(ragPromptTemplate)
                                    .param("input", question1)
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
		JSON Payload: {"userText":"You are a librarian, recommending to users about novels included in the document set.\r\nUse the information in the Documents section to provide answers to 3 correct novel's id. If unsure or if there is an answer\r\nNot found in the Docs section, just state that you don't know the answer.\r\n\r\nQUESTION:\r\n{input}\r\n\r\nDOCUMENTS:\r\n{documents}","systemText":"","chatOptions":{"streamUsage":false,"model":"gpt-4o-mini","temperature":0.7},"media":[],"functionNames":[],"functionCallbacks":[],"messages":[],"userParams":{"input":{"question":"역사적 배경의 중세 장르를 기반으로 하고, 목표 지향적 노력 주인공이 등장하며, 새로운 시작과 재도전 이야기가 중심입니다. 또한, 전체적인 분위기는 가볍고 유쾌한 로맨스 코미디입니다."},"documents":"각 소설은 소설 번호,소설 제목, 소설 소개, 소설 내용, 장르, 태그로 이루어져 있습니다.\n\n{ \n\n\"id\": 1, \n\n\"title\": \"전지적 독자 시점지적 독자 시점\", \n\n\"description\": \"[오직 나만이, 이 세계의 결말을 알고 있다.]무려 3149편에 달하는 장편 판타지 소설, \n\n'멸망한 세계에서 살아남는 세 가지 방법'이 현실이 되어버렸다.그리고 그 작품을 완독한 이는 단 한 명뿐\n\n이었다.\", \n\n\"content\": \"그러다가 스마트폰 속으로 들어가겠어요이현준은 자신의 귀를 의심하며 이어폰을 뺐다그의 \n\n이름은 비형유상아,김독자,그리고...\", \n\n\"genre\": \"현대판타지\", \n\n\"tags\": [\"회귀\", \"아포칼립스\", \"구원튀\"] \n\n}\n\n{ \n\n\"id\": 2, \n\n\"title\": \"악녀는 두 번 산다\", \n\n\"description\": \"이미 기울어진 세력 판도를 뒤집고 도탄에 빠진 제국을 구할 계책은 없다.그러나 방법은 \n\n있다.모든 것이 잘못되기 이전으로 시간을 돌리는 것.피의 눈물과 함께 그녀는 자신의 몸을 바쳐 고대마\n\n법으로 시간을 돌린다.이번에는, 실패하지 않으리라.\", \n\n\"content\": \"\\\"이 천하의 악독하고 잔인한 년!\\\"필리스 백작 부인이 고래고래 고함을 지르며 울부짖었\n\n다.로산 후작 아르티제아는 양팔이 잡힌 채 질질 끌려가면서 그 소리를 들었다.\", \n\n\"genre\": \"로맨스판타지\", \n\n\"tags\": [\"로맨스 판타지\", \"회귀\", \"정치\"] \n\n}\n\n{ \n\n\"id\": 3, \n\n\"title\": \"공포 게임 속 민폐캐가 살아남는 방법\", \n\n\"description\": \"하필이면 공포게임의 민폐캐로 환생했다.내 목표는 하나.폐호텔에 사는 악마들을 피해 \n\n탈출 게이트를 찾아야 하는데…….“누, 누나…… 괴물이 나타났대요.\n그리고 누가 범인인지 수수께끼가 깊어져만 가는 가운데, 응접실에 놓여 \n\n있던 열 개의 병정 인형이 사람들의 죽음에 맞춰 하나씩 사라지기 시작한다.\", \n\n\"genre\": \"추리\", \n\n\"tags\": [\"아무도\", \"무인도\"] \n\n}\n\n{ \n\n\"id\": 66, \n\n\"title\": \"기린의 날개\", \n\n\"description\": \"어느 늦가을 밤, 도쿄 한복판에 있는 니혼바시 다리에서 중년 남자가 가슴을 칼에 찔린 \n\n채 경찰에게 발견된다. 사건 현장은 다리에서 한 블록 떨어진 지하도.\", \n\n\"content\": \"그 남자가 나혼바시 파출소 앞을 지나간 시각은 밤 9시가 되어 갈 무렵이었다. 방금 파출소\n\n에서 나와 주위를 둘러보던 순경이 남자의 뒷모습을 목격했다.일찍도 취했네.순경은 그렇게 생각했다. 남\n\n자의 걸음걸이가 불안했던 탓이다. 뒷모습이라 나이를 가늠하기는 힘들었지만 헤어스타일등으로 보아 오\n\n십 대 초반쯤이겠다고 짐작했다. 중키에 살이 적당히 찐 남자는 그래도 차림새가 반듯했고. 짙은 양복이 \n\n고급스러워 보이기까지 했다. 굳이 불러 세워서 주위를 줄 필요까지는 없겠군.순경은 그렇게 판단했다.남\n\n자는 몸을 좌우로 흔들며 다리를 향해 나아갔다. 남자 앞에 놓인 다리는 메이지 44년. 그러니까 1911년\n\n에 세워진 국가 중요 문화재. 니혼바시 다리다.이윽고 남자는 다리를 건너기 시작했다. 미쓰코시 백화점 \n\n니혼바시점 쪽으로 가려는 것으로 보였다.\", \n\n\"genre\": \"추리\", \n\n\"tags\": [\"살인\"] \n\n}\n\n{ \n\n\"id\": 67, \n\n\"title\": \"눈에 갇힌 외딴 산장에서\", \n\n\"description\": \"이른 봄, 산중에 있는 펜션에 일곱 명의 남녀가 모인다. 이들은 극단 ‘수호’에서 새로 공연\n\"genre\": \"로맨스\", \n\n\"tags\": [\"현대로맨스\", \"학원물\", \"외국인남/혼혈\", \"라이벌/앙숙\"] \n\n}\n\n{ \n\n\"id\": 78, \n\n\"title\": \"막장 비서\", \n\n\"description\": \"반드시 해내야 할 겁니다. 제이미디어에 계속 남고 싶다면.”모시던 보스가 잘리고, 새로\n\n운 대표 놈이 나타났다.자신을 엿 먹이는데, 최선을 다하는 그를 보며 다연은 생각했다.더 악착 같이 살아 \n\n남아야겠다고.\", \n\n\"content\": \"“반드시 해내야 할 겁니다. 제이미디어에 계속 남고 싶다면.”모시던 보스가 잘리고, 새로운 \n\n대표 놈이 나타났다.자신을 엿 먹이는데, 최선을 다하는 그를 보며 다연은 생각했다.더 악착 같이 살아 남\n\n아야겠다고.그런데 이 남자, 진짜 미치기라도 한 걸까.그녀가 사는 집을 멋대로 사버리더니, 퇴근도 없는 \n\n동거 생활을 제안한다.“왜, 왜 이러세요. 대표님….”눈꺼풀을 지그시 내린 승조가 느릿한 손길로 그녀의 \n\n아랫 입술을 문질렀다.그의 손가락 끝에서 뭉개지는 입술 위로 야릇한 감각이 번져갔다.“그 때 말하지 않\n\n았나? 몇 배로 돌려받을 거라고.”느른하게 말을 뱉고는 고개를 내려 그녀의 입술을 베어 물었다.앙증맞은 \n\n입술이 단숨에 빨려 들어간다.다연을 쫓아내려고 혈안이던 승조는 이제 그녀를 갖고 싶어 안달이 났다.과\n\n연 그들의 만남은 악연일까, 인연일까.\", \n\n\"genre\": \"로맨스\", \n\n\"tags\": [\"현대로맨스\", \"사내연애\", \"오피스물\", \"트라우마\"] \n\n}\n\n{ \n\n\"id\": 79, \n\n\"title\": \"검신급 공무원의 회귀\", \n\n\"description\": \"검신(劍神) 안수호.인류 최고의 검사 플레이어는 놀랍게도 대한헌터협회 소속 공무원 헌\n그런데 죽은 줄 알았던 청명이 개\n\n방의 어린 거지로 다시 태어난다.\", \n\n\"genre\": \"무협\", \n\n\"tags\": [\"환생\", \"검존\", \"매화\", \"무협\", \"천마\"] \n\n}\n\n{ \n\n\"id\": 9, \n\n\"title\": \"인소의 법칙\", \n\n\"description\": \"인터넷 소설 읽기가 취미였던 평범한 학생 함단이.학교에는 그 이름도 무시무시한 사대\n\n천왕이 나타났다!하루아침에 소설처럼 뒤바뀐 세계,그리고 함단이의 역할은 다름 아닌 여주인공 소꿉친\n\n구 1.\\\"난 그냥 평범하게 살고 싶은데, 다들 나한테 왜 이러는 거야!\\\"강렬한 개성의 사대천왕과 여주\n\n인공으로 인해 갈수록 꼬여가는 그녀의 일상,과연 그 결말은?\", \n\n\"content\": \"조금 진부하겠지만 일단 자기소개로 시작해 보고자 한다. 내 이름은 함단이, 나이는 열일곱 \n\n살이고 이제 고등학교 입학을 불과 열흘 앞두고 있다\", \n\n\"genre\": \"로맨스판타지\", \n\n\"tags\": [\"학원\", \"책빙의\", \"성장\", \"로판\"] \n\n}\n\n{ \n\n\"id\": 10, \n\n\"title\": \"나 혼자만 레벨업\", \n\n\"description\": \"재능 없는 만년 E급 헌터, 성진우.기이한 던전에서 죽음을 목전에 두지만위기는 언제나 \n\n기회와 함께 찾아오는 법![플레이어가 되실 자격을 획득하셨습니다.]\\\"플레이어? 내가 레벨업을 할 수 \n\n있다고?\\\"전 세계 헌터 중 유일무이, 전무후무시스템과 레벨업 능력을 각성한 진우.세상을 향해 자유를 \n\n선포한다!\", \n\n\"content\": \"[일일 퀘스트가 도착하였습니다.]젊은 여성의 명료한 목소리.절대 게임을 하는 것이 아니다. \n\n물론 꿈을 꾸는 것도 아니다.목소리는 분명 머릿속에서 울려 퍼졌다.\", \n\n\"genre\": \"현대판타지\", \n\n\"tags\": [\"현대 판타지\", \"액션\", \"헌터\"] \n\n}\n\n{\n역사에 길이길이 남을 슈퍼스타가 되리라!\", \n\n\"content\": \"그는 이름도 없는 엑스트역을 전전하다 죽었다.사고였는지 자살이었는지는 모른다.그건 아\n\n주 오래된 기억이기 때문이다.\", \n\n\"genre\": \"현대판타지\", \n\n\"tags\": [\"현대 판타지\", \"환생\", \"연예계\", \"배우\"] \n\n}\n\n{ \n\n\"id\": 14, \n\n\"title\": \"의원, 다시 살다\", \n\n\"description\": \"고아였지만 지독한 노력 끝에 외과 의사가 된 진천희. 그런 그가 봉사활동을 하러 간 곳\n\n에서 내전으로 총을 맞고 일어나보니 자신이 읽던 소설,지존천마 속 무림 세계로 빙의 했다. 강호제일신\n\n의가 되는 그의 일대기\", \n\n\"content\": \"몸이 으스러질 것 같았다.목이 바싹 탔다.온몽은 두드려 맞은 것처럼 쑤시고 힘이 하나도 없\n\n었다.\", \n\n\"genre\": \"무협\", \n\n\"tags\": [] \n\n}\n\n{ \n\n\"id\": 15, \n\n\"title\": \"악인들의 대사형\", \n\n\"description\": \"무림제일고수, 무림절대악인, 무림제일공포 혈풍사자.어느 날 갑자기 그들에게 생긴 여\n\n덟 살 사형 검우빈.“사형, 저희가 사랑하는 거 아시죠?”다섯 사제가 펼치는 유쾌한 무림 이야기.\", \n\n\"content\": \"__단오절까지 검봉산 정상에 있는 향로에 불을 붙여라. 늦으면 안 된다. 절대!탁! 탁!부싯돌 \n\n카드손에서 흐른 피가 부싯돌을 적셔서 불꽃이 제대로 튀지 않아다.\", \n\n\"genre\": \"무협\", \n\n\"tags\": [] \n\n}\n\n{ \n\n\"id\": 16, \n\n\"title\": \"악역 소녀는 사랑받기가 부끄러워요\", \n\n\"description\": \"여중인공'로렛타'를 괴롭히고 철저히 단죄당하는 악랄한 노예상인의 딸.\\\"멜로디\\\"\", \n\n\"content\": \"왜\", \n\n\"genre\": \"로맨스판타지\", \n\n\"tags\": [] \n\n}\n\n{ \n\n\"id\": 17, \n\n\"title\": \"검술명가 막내아들\", \n\n\"description\": \"진 룬칸델.\n\"tags\": [\"게임\", \"복수\"] \n\n}\n\n{ \n\n\"id\": 86, \n\n\"title\": \"룬의 아이들\", \n\n\"description\": \"소년이여, 반드시 살아남아라!삼촌에게 가문이 멸망당한 후소년 보리스에게 남은 것은 \n\n가문의 검 “윈터러” 뿐이었다.하지만 그 보물이 또 다른 위기의 원인이 될 줄이야.\", \n\n\"content\": \"겨울을 지내는 새여.그것도 아주 길고 긴.끝나지 않는 겨울이지도 모른다.\", \n\n\"genre\": \"판타지\", \n\n\"tags\": [\"정통\"] \n\n}\n\n{ \n\n\"id\": 87, \n\n\"title\": \"동천 만물수리점\", \n\n\"description\": \"'동천 만물수리점' 10년 후자라지 않는 해명과 달리 소년에서 청년이 된 수호.'동천 만물\n\n수리점'에서 아르바이트 겸 일을 시작한 지 어언 2년.\", \n\n\"content\": \"눈을 떴을 때, 어쩐지 기분이 좋았다. 오랫동안 골치 아팠던 문제가 사라진 느낌이었다.몸도 \n\n마음도 홀가분했다.밤새 잘 잔 모양이었다.아니 주위가 꽤 환한 것이 너무 오래 잤나 싶기도 했다. 유리로 \n\n만든 뭑가가 깨지는ㄴ 그 시끄러운 소리만 아이넜으면 더 잘잤을지도 몰랐다. 그러고 보니 뭐가 깨진 걸\n\n까. 바로 옆이었던 것 같은데.확인 하려고 모응 일으켰지만 양손과 양발에서 저항이 느꼈졌다.\", \n\n\"genre\": \"드라마\", \n\n\"tags\": [\"만물수리점\"] \n\n}\n\n{ \n\n\"id\": 88, \n\n\"title\": \"능력 있는 한의사가 다 고침\", \n\n\"description\": \"한국 최고의 대학병원 인턴 한의사 선이준.아버지의 유품인 안경을 쓰고 난 후.'설마, 지\n\n금 미래의 차트 내용을 보고 있는 건가……?'어느 날부터 눈에 보일 리 없는 것들이 보이기 시작했다.\", \n\n\"content\": \"\\\"으으...뭐야...?\\\"밖에서 들리는 요란한 소리에 실눈을 떴다.방안은 칠흑 같은 어둠에 잠\n\n겨 있다.나는 졸린 눈을 비비며 상체를 일으켰다."},"systemParams":{},"advisors":[{"name":"CallAroundAdvisor","order":2147483647},{"name":"StreamAroundAdvisor","order":2147483647},{"name":"CallAroundAdvisor","order":2147483647},{"name":"StreamAroundAdvisor","order":2147483647}],"advisorParams":{},"toolContext":{}}
		 */

        String answer = aiClient.prompt()
                .user(userSpec -> userSpec
                        .text(ragPromptTemplate)
                        .param("input", question1)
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
