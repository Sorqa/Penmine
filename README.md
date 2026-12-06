# Penmine : AI를 활용한 웹소설 연재 사이트

# 
penmine은 'pen'과 'mine'을 합친 말로 펜으로 직접 내 작품을 만든다는 뜻입니다.
penmine에서는 작가와 독자 상관없이 글을 쓸 수 있으며 작가와 독자간의 쪽지, 소설 올리기, 상세 검색, AI 챗봇 등의 다양한 기능이 존재합니다.

<img width="1238" height="656" alt="Image" src="https://github.com/user-attachments/assets/1597d90a-47d1-4d26-b1d1-e50375bc4961" />

## 🛠️ 기술 스택 (Tech Stack)

### Backend & Web
- **Language & Framework:** Java, Spring Boot, Spring Security, JPA, MyBatis*
- **Database & Cache:** OracleDB, Redis
- **Frontend:** Thymeleaf, jQuery 
- **Build Tool:** Maven   

### AI & LLM Integration 
- **Production AI:** Spring AI, ChatGPT API 
- **Experimentation :** Jupyter Notebook

### DevOps & Infra
- **Containerization & Deployment:** Docker, AWS

<img width="139" height="24" alt="ssh" src="https://github.com/user-attachments/assets/7e7e1494-ec03-4786-a92c-d91917a3739d" />
Spring Security를 활용한 인증·인가 기능과 비밀번호 암호화를 구현하여 사용자 정보 보호 및 서비스 보안을 강화했습니다.
전체 프로젝트는 웹 서버, DB 서버, AI 서버로 분리하여 구성하고 AWS 환경에 배포한 후 도메인 연결을 통해 서비스 운영 환경을 구축했습니다. 
또한 서버 간 안전한 접근을 위해 SSH 인증을 적용하고, HTTPS 통신을 설정하여 데이터 전송 과정에서의 보안성을 높였습니다.
##주요 기능
- 평점 & 피드백 AI
<img width="782" height="151" alt="Rating   Feedback" src="https://github.com/user-attachments/assets/b0800677-dae9-48fb-ad7c-bad1860c3c4e" /> 
<img width="132" height="23" alt="rating" src="https://github.com/user-attachments/assets/4453b3df-4988-4f20-9cec-686e1355daff" />
작가가 작품을 올리면 첫 화에는 무조건 AI가 평점과 리뷰 겸 피드백을 줍니다. 평점은 글자수, 생동감, 말과 행동등을 기준으로 내립니다.
한 화를 읽고 리뷰를 짧게 하고 조언을 한 줄 댓글에 달아줍니다.

- chat AI
<img width="282" height="370" alt="chat" src="https://github.com/user-attachments/assets/e03619be-5318-4f21-b9e3-e7964270ea8e" />
<img width="357" height="261" alt="chat2" src="https://github.com/user-attachments/assets/6fbbe962-806b-4cd1-8dfd-b1438faec0ca" />
  펜마인 이용에 궁금한 점을 물어보면 ai가 답해줍니다. 이때 사이트 이용 문서를 pdf로 만들어서 redis 올려 vector로 저장합니다.
  이용자가 질문을 하면 답변을 redis에서 찾아 llm 모델로 chatgpt를 사용합니다.
  
- 취향 추천 AI
<img width="381" height="363" alt="tast survey" src="https://github.com/user-attachments/assets/911159f6-5f14-445f-a46b-d9b58345851f" />
<img width="289" height="327" alt="tast result" src="https://github.com/user-attachments/assets/f4af12fa-41a3-46ca-9b25-db0a5220ce83" />
취향대로 선택을 하면 AI가 취향에 맞는 작품을 추천 합니다. db에 저장된 작품들을 vecotr로 저장하고 spring ai가 검사를 해서 간추린 다음 제일 유사한 작품 3가지를 보여줍니다.
 
 - 소설 올리기
 <img width="967" height="459" alt="스크린샷 2026-11-20 233731" src="https://github.com/user-attachments/assets/6f72a8dc-4188-4f3e-85d4-667ecf25b641" />
   제목, 장르, 키워드 등을 입력하고 에피소드를 업로드 합니다. 이때 소제목을 입력해야하고 내용에 링크를 걸어 영상을 볼 수 있습니다.
   
- 검색 필터
  <img width="1337" height="622" alt="search" src="https://github.com/user-attachments/assets/24809919-1a34-4c35-94db-8517ad48a814" />
  검색 필터로 이용자가 원하는 작품을 정확히 찾을 수 있습니다. 제목 일부, 장르, 에피소드 수, 제외 키워드, 페이지 수 등으로 검색 할 수 있습니다.
  또한 결과를 작가, 키워드, 작품 소개로 나누어서 볼 수 있습니다.  검색 기록은 브라우저 쿠키에 저장되어 사용자가 쉽게 확인하거나 삭제할 수도 있고 인기 검색어와 최근 검색어로 나누어 볼 수 있습니다.
   
- 아이디 / 비밀번호 찾기
  <img width="612" height="290" alt="email" src="https://github.com/user-attachments/assets/b3da9b5b-ae67-4140-a610-f2bb14a17b38" />
  아이디는 회원의 이메일이 맞는지 확인하고 이메일로 인증 번호를 보냅니다. 이용자가 홈페이지로 인증 번호를 입력하면 알려줍니다. 단 3분이 지날 시 입력 할 수 없습니다.
  비밀번호는 아이디를 확인한 뒤 이메일로 인증 번호를 보냅니다.
   
- 로그인 API
  <img width="281" height="208" alt="로그인API" src="https://github.com/user-attachments/assets/b690c306-37ce-4306-86a6-a638a6783ba0" />
  일반 회원가입 제외하고 카카오, 구글, 네이버로 로그인 할 수 있습니다. 이때 ouath2.0 방식을 따릅니다.
  
- 쪽지 보내기
  <img width="311" height="346" alt="letter" src="https://github.com/user-attachments/assets/a0ec65f3-997f-440a-9bd5-029540e06919" />
  작가에게 쪽지를 보낼 수 있습니다. 쪽지의 내용으로 제목과 보낼 내용, 이미지 파일을 보낼 수 있습니다. 받은 쪽지와 보낸 쪽지는 보관함에서 확인 할 수 있고 읽지 않았을 시 '1'이라고 뜹니다.
  받는 사람은 파일을 다운로드 할 수 있습니다. 
  
- 다양한 정렬
  <img width="561" height="104" alt="ARRAY" src="https://github.com/user-attachments/assets/c3fed8db-8621-4fe3-bc3e-100d291e93dd" />
  최신순, 추천순, 조회수순, 평점순 등으로 다양하게 정렬 할 수 있으며 따로 베스트 카테고리로 오늘 하루의 조회수, 평점, 추천, 댓글 수 등으로 베스트 작품들을 모아놓은 곳도 있습니다.
  
- 뷰어
  <img width="325" height="296" alt="VIEWER" src="https://github.com/user-attachments/assets/10ba87f6-3b8f-4f01-9a25-db412edc2103" />
  글꼴, 글자 크기, 배경 등을 변경할 수 있습니다.브라우저 쿠키에 저장되어 다음 화로 이동해도 뷰어 설정을 지니고 갑니다.
  
- 댓글과 대댓글
  <img width="333" height="383" alt="DAT1" src="https://github.com/user-attachments/assets/3c7a39e2-4184-4024-8284-c0e7e3fde84d" />
<img width="499" height="81" alt="DAT2" src="https://github.com/user-attachments/assets/e4dbf08d-19c7-44f8-8de9-98f21e9f986f" />
게시글에는 계단형 댓글, 소설에는 플랫형 댓글을 적용 했습니다. 


