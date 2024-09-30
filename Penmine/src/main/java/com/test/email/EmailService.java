package com.test.email;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.activation.DataHandler;
import jakarta.activation.FileDataSource;
import jakarta.mail.BodyPart;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Multipart;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class EmailService
{
    @Autowired
    private JavaMailSender sender;

    @Autowired
    private HttpSession session;

    public boolean sendSimpleText()
    {
        List<String> receivers = new ArrayList<>();
        receivers.add("grac4321@google.com");  //여기는 네이버였다 하지만 application에는 google

        String[] arrReceiver = (String[])receivers.toArray(new String[receivers.size()]);

        SimpleMailMessage simpleMailMessage = new SimpleMailMessage();

        simpleMailMessage.setTo(arrReceiver);
        simpleMailMessage.setSubject("Spring Boot Mail Test");
        simpleMailMessage.setText("스프링에서 메일 보내기 테스트");
        //SimpleMailMessage를 사용하여 html 을 전달하더라도 수신자의 화면에는 html이 해석되지 않음
        simpleMailMessage.setText("<a href='/mail/auth/"+ createRandomStr()+"'>인증</a>");

        sender.send(simpleMailMessage);

        return true;
    }

    private String createRandomStr()
    {
        UUID randomUUID = UUID.randomUUID();
        return randomUUID.toString().replaceAll("-", "");
    }

    public boolean sendMimeMessage()
    {
        MimeMessage mimeMessage = sender.createMimeMessage();

        try {
            InternetAddress[] addressTo = new InternetAddress[1];
            addressTo[0] = new InternetAddress("grac4321@gmail.com"); //여기는 구글이었다

            mimeMessage.setRecipients(Message.RecipientType.TO, addressTo);

            mimeMessage.setSubject("마임 메시지(Text) 테스트");

            mimeMessage.setContent("This is mimemessage", "text/plain;charset=utf-8");

            sender.send(mimeMessage);
            return true;
        } catch (MessagingException e) {
            log.error("에러={}", e);
        }

        return false;
    }

    //0~9 6자리 숫자
    private String generateRandomDigits() {
        StringBuilder digits = new StringBuilder(); // Use StringBuilder for efficiency
        for (int i = 0; i < 6; i++) {
            digits.append((int) (Math.random() * 10)); // Cast to int to avoid decimal
        }
        String result = digits.toString(); // Convert StringBuilder to String
        log.info("digits={}", result);
        return result;
    }



    public boolean sendHTMLMessage(String email)
    {
        MimeMessage mimeMessage = sender.createMimeMessage();

        try {
            InternetAddress[] addressTo = new InternetAddress[1];
            addressTo[0] = new InternetAddress(email); //여기도 구글

            mimeMessage.setRecipients(Message.RecipientType.TO, addressTo);

            mimeMessage.setSubject("요청하신 인증번호를 알려드립니다.");
            String randomDigits = generateRandomDigits();
            //String authCode = createRandomStr();
            session.setAttribute("authCode", randomDigits);     // 우리 server에서 내려간 게 아니라 session으로 보내면 찾기 어려움 -> application에서 저장하고 진행하면 됨


            // HTML 내용 구성
            StringBuilder emailContent = new StringBuilder();
            emailContent.append("<html>");
            emailContent.append("<body style='font-family: Arial, sans-serif; margin: 0; padding: 20px; background-color: #f7f7f7;'>");
            emailContent.append("<div style='max-width: 600px; margin: auto; background: white; padding: 20px; border-radius: 8px; box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);'>");
            emailContent.append("<div style='color: green; font-size: 24px; margin-bottom: 20px;'>요청하신 인증번호를 발송해 드립니다.</div>");
            emailContent.append("<div style='font-size: 16px; margin-bottom: 20px;'>");
            emailContent.append("아래의 인증번호를 인증창에 입력해 주세요.<br>");
            emailContent.append("인증번호: <span style='color: navy; font-weight: bold;'>").append(randomDigits).append("</span><br><br>");
            emailContent.append("서비스 이용에 감사드립니다.<br>");
            emailContent.append("더욱 편리한 서비스를 제공하기 위해 항상 최선을 다하겠습니다.");
            emailContent.append("</div>");
            emailContent.append("<div style='font-size: 12px; color: #777;'>본 메일은 발신전용입니다. 서비스 관련 문의는 고객센터에서 확인해 주세요.</div>");
            emailContent.append("</div>");
            emailContent.append("</body>");
            emailContent.append("</html>");



            mimeMessage.setContent(emailContent.toString(), "text/html;charset=utf-8");
//"<a href='http://localhost/mail/auth/"+authCode+"'>메일주소 인증</a>", "text/html;charset=utf-8"
            sender.send(mimeMessage);
            return true;
        } catch (MessagingException e) {
            log.error("에러={}", e);
        }

        return false;
    }

    public boolean sendAttachMail()
    {
        MimeMessage mimeMessage = sender.createMimeMessage();

        Multipart multipart = new MimeMultipart();

        try {
            InternetAddress[] addressTo = new InternetAddress[1];
            addressTo[0] = new InternetAddress("grac4321@gmail.com"); //여기도 구글

            mimeMessage.setRecipients(Message.RecipientType.TO, addressTo);

            mimeMessage.setSubject("마임 메시지(첨부파일) 테스트");

            // Fill the message
            BodyPart messageBodyPart = new MimeBodyPart();

            messageBodyPart.setContent("<a href='http://localhost/mail/auth/abc123'>메일주소 인증</a>", "text/html;charset=utf-8");

            multipart.addBodyPart(messageBodyPart);

            // Part two is attachment
            messageBodyPart = new MimeBodyPart();
            File file = new File("C:/test/첨부.txt");
            FileDataSource fds = new FileDataSource(file);
            messageBodyPart.setDataHandler(new DataHandler(fds));

            String fileName = fds.getName();
            messageBodyPart.setFileName(fileName);

            multipart.addBodyPart(messageBodyPart);

            // Put parts in message
            mimeMessage.setContent(multipart);

            sender.send(mimeMessage);

            return true;
        }catch(Exception ex) {
            log.error("에러={}", ex);
        }
        return false;
    }
}