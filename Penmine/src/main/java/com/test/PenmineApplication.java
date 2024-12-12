package com.test;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.io.IOException;
import java.util.List;

@EnableScheduling
@SpringBootApplication
public class PenmineApplication {

    public static void main(String[] args) {
        SpringApplication.run(PenmineApplication.class, args);
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    //Vector Store를 생성할 때 사용할 변수 선언
    //@Value("${app.vectorstore.path:/tmp/vectorstore.json}") //기본값이 주어졌으므로 application.properties에서 찾지 않음
   // private String vectorStorePath;

    //@Value("${app.resource}")    // 기본값이 주어지지 않았으므로 application.properties에서 찾아서 설정함
    //private Resource pdfResource;
    //private String pdfResource;


    @Bean
    ChatClient chatClient(ChatClient.Builder chatClientBuilder) {
        return chatClientBuilder.build();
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
}
