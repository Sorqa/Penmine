# ✒️ Penmine : AI를 활용한 웹소설 연재 플랫폼

> **누구나 작가가 되고, 누구나 독자가 되는 공간**
>
> AI 기술을 활용해 작품 창작과 탐색을 돕는 웹소설 연재 플랫폼입니다.

---

## 📌 프로젝트 소개

**Penmine**은 'Pen'과 'Mine'을 결합한 이름으로, 펜을 통해 자신만의 작품을 만들어 간다는 의미를 담고 있습니다.

작가와 독자의 구분 없이 누구나 자유롭게 작품을 작성하고 감상할 수 있으며, 작가와 독자 간의 소통부터 작품 검색, AI 기반 피드백 및 취향 추천까지 다양한 서비스를 제공합니다.

\<img width="100%" alt="Penmine 메인 화면" src="[https://github.com/user-attachments/assets/1597d90a-47d1-4d26-b1d1-e50375bc4961](https://github.com/user-attachments/assets/1597d90a-47d1-4d26-b1d1-e50375bc4961)" />

---

## 🛠️ 기술 스택 (Tech Stack)

| 구분                   | 기술                                      |
| :------------------- | :-------------------------------------- |
| **Language**         | Java                                    |
| **Backend**          | Spring Boot, Spring Security, Spring AI |
| **ORM / SQL**        | JPA, Hibernate, MyBatis                 |
| **Frontend**         | Thymeleaf, jQuery                       |
| **Database & Cache** | Oracle DB, Redis                        |
| **AI & LLM**         | ChatGPT API, Spring AI                  |
| **Experimentation**  | Jupyter Notebook                        |
| **Build Tool**       | Maven                                   |
| **DevOps & Infra**   | Docker, AWS                             |
| **Security**         | SSH, HTTPS, OAuth 2.0                   |

---

## 🔐 서버 구성 및 보안

전체 시스템을 웹 서버, DB 서버, AI 서버로 분리하여 구성하고 AWS 환경에 배포했습니다. 도메인 연결을 통해 외부에서도 서비스에 접근할 수 있도록 운영 환경을 구축했습니다.

- **인증 및 권한 관리:** Spring Security를 활용해 사용자 인증·인가 기능과 비밀번호 암호화를 구현하여 보안성을 강화했습니다.
- **서버 접근 제어:** SSH 인증을 적용하여 서버에 대한 무단 접근을 방지했습니다.
- **데이터 통신 보안:** HTTPS를 적용하여 클라이언트와 서버 간 안전한 데이터 전송 환경을 구축했습니다.
- **배포 환경:** Docker를 활용해 애플리케이션을 컨테이너화하고 AWS 환경에 배포했습니다.

---

## 🚀 주요 기능 (Main Features)

\<table>
\<tr>
\<td width="50%" valign="top">

### 01. 🤖 AI 평점 및 피드백

\<img width="100%" alt="AI 평점 및 피드백" src="[https://github.com/user-attachments/assets/b0800677-dae9-48fb-ad7c-bad1860c3c4e](https://github.com/user-attachments/assets/b0800677-dae9-48fb-ad7c-bad1860c3c4e)" />

작가가 첫 번째 에피소드를 등록하면 AI가 작품을 분석하여 평점과 피드백을 제공합니다.

글자 수, 문장 표현의 생동감, 등장인물의 대화와 행동 등을 기준으로 작품을 평가하며, 독자에게는 작품에 대한 간략한 리뷰와 조언을 제공합니다.

\</td>
\<td width="50%" valign="top">

### 02. 💬 AI 고객센터 챗봇

\<img width="100%" alt="AI 챗봇 화면 1" src="[https://github.com/user-attachments/assets/e03619be-5318-4f21-b9e3-e7964270ea8e](https://github.com/user-attachments/assets/e03619be-5318-4f21-b9e3-e7964270ea8e)" />

\<img width="100%" alt="AI 챗봇 화면 2" src="[https://github.com/user-attachments/assets/6fbbe962-806b-4cd1-8dfd-b1438faec0ca](https://github.com/user-attachments/assets/6fbbe962-806b-4cd1-8dfd-b1438faec0ca)" />

사이트 이용 방법이나 기능에 관한 질문을 입력하면 AI가 답변하는 챗봇입니다.

사이트 이용 안내 문서를 PDF로 구성하고 벡터 검색을 활용해 관련 내용을 찾은 뒤, ChatGPT API를 통해 자연스러운 답변을 생성합니다.

\</td>
\</tr>

\<tr>
\<td width="50%" valign="top">

### 03. 🎯 AI 취향 기반 작품 추천

\<img width="100%" alt="취향 설문" src="[https://github.com/user-attachments/assets/911159f6-5f14-445f-a46b-d9b58345851f](https://github.com/user-attachments/assets/911159f6-5f14-445f-a46b-d9b58345851f)" />

\<img width="100%" alt="취향 추천 결과" src="[https://github.com/user-attachments/assets/f4af12fa-41a3-46ca-9b25-db0a5220ce83](https://github.com/user-attachments/assets/f4af12fa-41a3-46ca-9b25-db0a5220ce83)" />

사용자가 선호하는 장르와 작품의 분위기 등을 선택하면 AI가 취향에 맞는 작품을 추천합니다.

DB에 저장된 작품 정보를 벡터화하고 Spring AI를 활용해 사용자 입력과 유사도가 높은 작품을 탐색한 뒤, 가장 적합한 작품 3개를 제공합니다.

\</td>
\<td width="50%" valign="top">

### 04. 📝 소설 등록 및 에피소드 작성

\<img width="100%" alt="소설 등록 화면" src="[https://github.com/user-attachments/assets/6f72a8dc-4188-4f3e-85d4-667ecf25b641](https://github.com/user-attachments/assets/6f72a8dc-4188-4f3e-85d4-667ecf25b641)" />

작품 제목, 장르, 키워드 및 작품 소개를 입력하여 자신만의 소설을 등록할 수 있습니다.

에피소드별 소제목과 본문을 작성할 수 있으며, 본문에 외부 영상 링크를 삽입하여 독자에게 다양한 콘텐츠를 제공합니다.

\</td>
\</tr>

\<tr>
\<td width="50%" valign="top">

### 05. 🔎 상세 검색 필터

\<img width="100%" alt="상세 검색 화면" src="[https://github.com/user-attachments/assets/24809919-1a34-4c35-94db-8517ad48a814](https://github.com/user-attachments/assets/24809919-1a34-4c35-94db-8517ad48a814)" />

다양한 검색 조건을 조합하여 원하는 작품을 정확하게 찾을 수 있습니다.

- 작품 제목 및 키워드
- 장르 및 제외 키워드
- 에피소드 수 및 페이지 수
- 작가, 키워드, 작품 소개별 검색 결과 분류

검색 기록은 브라우저 쿠키에 저장되며, 최근 검색어와 인기 검색어를 확인하고 개별 기록을 삭제할 수 있습니다.

\</td> \<td width="50%" valign="top">

### 06. 🔑 아이디 및 비밀번호 찾기

\<img width="100%" alt="이메일 인증 화면" src="[https://github.com/user-attachments/assets/b3da9b5b-ae67-4140-a610-f2bb14a17b38](https://github.com/user-attachments/assets/b3da9b5b-ae67-4140-a610-f2bb14a17b38)" />

이메일 인증을 통해 아이디와 비밀번호를 찾을 수 있는 기능입니다.

- **아이디 찾기:** 등록된 이메일 주소로 인증 번호를 발송하고, 사용자가 입력한 인증 번호를 확인합니다.
- **비밀번호 찾기:** 아이디를 확인한 후 이메일 인증을 진행하여 비밀번호 재설정 절차를 수행합니다.

인증 번호는 3분 동안만 유효하도록 제한하여 보안성을 높였습니다.

\</td> \</tr>

\<tr>
\<td width="50%" valign="top">

### 07. 🔐 소셜 로그인

\<img width="100%" alt="소셜 로그인" src="[https://github.com/user-attachments/assets/b690c306-37ce-4306-86a6-a638a6783ba0](https://github.com/user-attachments/assets/b690c306-37ce-4306-86a6-a638a6783ba0)" />

일반 회원가입 외에도 외부 계정을 이용한 간편 로그인을 지원합니다.

- 카카오 로그인
- 구글 로그인
- 네이버 로그인

OAuth 2.0 기반 인증 방식을 적용하여 사용자가 별도의 회원가입 절차 없이 서비스를 이용할 수 있도록 구현했습니다.

\</td>
\<td width="50%" valign="top">

### 08. ✉️ 쪽지 및 파일 전송

\<img width="100%" alt="쪽지 보내기" src="[https://github.com/user-attachments/assets/a0ec65f3-997f-440a-9bd5-029540e06919](https://github.com/user-attachments/assets/a0ec65f3-997f-440a-9bd5-029540e06919)" />

작가와 독자가 서로 소통할 수 있도록 쪽지 기능을 구현했습니다.

제목과 메시지 내용을 작성하고 이미지 파일을 첨부하여 전송할 수 있습니다.

받은 쪽지와 보낸 쪽지는 각각 보관함에서 확인할 수 있으며, 읽지 않은 쪽지는 별도의 표시로 구분합니다. 첨부 파일은 수신자가 다운로드할 수 있습니다.

\</td>
\</tr>

\<tr>
\<td width="50%" valign="top">

### 09. 📊 작품 정렬 및 베스트

\<img width="100%" alt="작품 정렬" src="[https://github.com/user-attachments/assets/c3fed8db-8621-4fe3-bc3e-100d291e93dd](https://github.com/user-attachments/assets/c3fed8db-8621-4fe3-bc3e-100d291e93dd)" />

다양한 정렬 조건을 제공하여 사용자가 원하는 방식으로 작품을 탐색할 수 있습니다.

- 최신순
- 추천순
- 조회수순
- 평점순

별도의 베스트 카테고리를 통해 일간 조회수, 평점, 추천 수, 댓글 수 등을 기준으로 인기 작품을 확인할 수 있습니다.

\</td> \<td width="50%" valign="top">

### 10. 📖 사용자 맞춤형 뷰어

\<img width="100%" alt="소설 뷰어" src="[https://github.com/user-attachments/assets/10ba87f6-3b8f-4f01-9a25-db412edc2103](https://github.com/user-attachments/assets/10ba87f6-3b8f-4f01-9a25-db412edc2103)" />

사용자가 편안하게 작품을 감상할 수 있도록 뷰어 설정 기능을 제공합니다.

- 글꼴 변경
- 글자 크기 조절
- 배경색 변경
- 줄 간격 및 글자색 변경

설정값은 브라우저 쿠키에 저장되며, 다음 에피소드로 이동하더라도 기존의 뷰어 환경을 유지합니다.

\</td> \</tr>

\<tr> \<td width="50%" valign="top">

### 11. 💭 댓글 및 대댓글

\<img width="100%" alt="댓글 화면" src="[https://github.com/user-attachments/assets/3c7a39e2-4184-4024-8284-c0e7e3fde84d](https://github.com/user-attachments/assets/3c7a39e2-4184-4024-8284-c0e7e3fde84d)" />

\<img width="100%" alt="대댓글 화면" src="[https://github.com/user-attachments/assets/e4dbf08d-19c7-44f8-8de9-98f21e9f986f](https://github.com/user-attachments/assets/e4dbf08d-19c7-44f8-8de9-98f21e9f986f)" />

게시판과 소설의 특성에 맞춰 서로 다른 댓글 구조를 적용했습니다.

- **게시판:** 계단형 댓글 구조를 적용하여 댓글과 대댓글의 계층 관계를 표현합니다.
- **소설:** 플랫형 댓글 구조를 적용하여 독자들이 에피소드에 대한 의견을 간결하게 나눌 수 있도록 구현했습니다.

\</td>
\<td width="50%" valign="top">

### 12. ⭐ 작품 평가 및 사용자 소통

작품을 감상한 독자가 별점과 추천 등을 통해 작품에 대한 의견을 남길 수 있도록 구성했습니다.

독자들의 참여를 통해 작가가 작품에 대한 반응을 확인하고, 다른 이용자들도 작품을 선택하는 데 참고할 수 있습니다.

\</td> \</tr> \</table>

---

## 💡 프로젝트를 통해 얻은 경험

- **Spring Security:** 인증 및 권한 관리, 비밀번호 암호화 구현
- **Spring AI:** 문서 기반 AI 챗봇 및 사용자 취향 기반 작품 추천 구현
- **데이터베이스:** JPA와 MyBatis를 활용한 데이터 처리 및 Oracle DB 연동
- **실시간 서비스:** 사용자 간 소통을 위한 메시지 기능 구현
- **AWS & Docker:** 서버 환경 분리 및 컨테이너 기반 배포 경험
- **문제 해결:** 프론트엔드와 백엔드 간 데이터 연동 및 서비스 운영 중 발생하는 오류 해결

