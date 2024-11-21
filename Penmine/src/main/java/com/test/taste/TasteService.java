package com.test.taste;

import com.itextpdf.io.font.PdfEncodings;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.AreaBreak;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.property.AreaBreakType;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;


import static org.unbescape.json.JsonEscape.escapeJson;


@Slf4j
@Service
public class TasteService {

    @Autowired
    TasteDAO tasteDAO;
    private String pdfPath = "C:\\test\\novels.pdf";
    private String fontPath = "static/font/나눔고딕.ttf";

    public void make_pdf(){
        List<Taste> tastes = tasteDAO.getAllNovelsOneEPTag();
        String one = "각 소설은 소설 번호,소설 제목, 소설 소개, 소설 내용, 장르, 태그로 이루어져 있습니다.";
        for(Taste taste : tastes){
            String desc = noTag(taste.getNvDesc());
            taste.setNvDesc(desc);
            String contents = noTag(taste.getEpContents());
            taste.setEpContents(contents);
        }

// PDF 파일 생성
        try {
            // PDF 파일의 경로와 파일명 지정
            PdfWriter writer = new PdfWriter(new FileOutputStream(pdfPath));
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);

            PdfFont font = PdfFontFactory.createFont(fontPath, PdfEncodings.IDENTITY_H, true); // true는 임베딩을 의미합니다.

            // 첫 줄 추가
            document.add(new Paragraph(one).setFont(font));
            document.add(new Paragraph("\n")); // 한 줄 띄우기

            // 각 Taste 항목 추가
            for (Taste taste : tastes) {
                // 기본 태그 리스트를 확인 후 초기화
                List<String> nvtagName = taste.getNvtagName() != null ? taste.getNvtagName() : new ArrayList<>();
                taste.setNvtagName(nvtagName);

                // JSON 형식의 문자열 생성
                String json = String.format(
                        "{\n" +
                                "  \"id\": %d,\n" +
                                "  \"title\": \"%s\",\n" +
                                "  \"description\": \"%s\",\n" +
                                "  \"content\": \"%s\",\n" +
                                "  \"genre\": \"%s\",\n" +
                                "  \"tags\": [%s]\n" +
                                "}",
                        taste.getNvId(),
                        escapeJson(taste.getNvTitle()),       // JSON 문자열 이스케이프
                        escapeJson(taste.getNvDesc()),
                        escapeJson(taste.getEpContents()),
                        escapeJson(taste.getNvCtgName()),
                        nvtagName.stream()
                                .map(tag -> "\"" + escapeJson(tag) + "\"") // 태그 배열 생성
                                .collect(Collectors.joining(", "))
                );

                // JSON 데이터를 문서에 추가
                document.add(new Paragraph(json).setFont(font));
                document.add(new Paragraph("\n")); // 각 JSON 항목 뒤에 한 줄 띄우기
            }

            document.close(); // PDF 닫기
            log.info("PDF 파일이 생성되었습니다: {}", pdfPath);
        } catch (Exception e) {
            log.error("PDF 생성 중 오류 발생", e);
        }

    }

    private static String escapeJson(String input) {
        if (input == null) return "";
        return input.replace("\"", "\\\"") // 큰따옴표 이스케이프
                .replace("\n", "\\n") // 줄바꿈 이스케이프
                .replace("\r", "\\r"); // 캐리지 리턴 이스케이프
    }


    //html 태그 제거
    public String noTag(String str){
        return str.replaceAll("<[^>]*>", "");
    }


    public String readPdf() throws IOException {
        PDDocument document = PDDocument.load(new File(pdfPath));
        PDFTextStripper pdfStripper = new PDFTextStripper();
        String pdfContent = pdfStripper.getText(document);
        document.close();
       return pdfContent;
    }

    public List<String> findId(String contents) {
        List<String> idList = new ArrayList<>();
        Pattern pattern = Pattern.compile("\"id\": (\\d+)");
        Matcher matcher = pattern.matcher(contents);

        while (matcher.find()) {
            idList.add(matcher.group(1)); // 숫자를 리스트에 추가
        }

        return idList;

    }


}
