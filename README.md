# 부글 (Boogle)

**나의 이야기를, 다른 이들과 함께.**

부글은 책을 등록하고 AI로 책의 내용에 어울리는 수채화 표지를 생성하며, 다른 독자와 도서 평가 및 이야기를 나누는 독서 커뮤니티 서비스입니다.

KT AIVLE School 10기 AI 트랙 · 수도권 3반 9조 · 4차(Frontend) / 5차(Backend) 미니프로젝트

[GitHub 저장소](https://github.com/rhtmdgus/Boogle) | [API 설계서 초안(Notion)](https://app.notion.com/p/API-42fef4b1e8fe806aa582d28da742ef92?source=copy_link)

> 구현 기준: 2026-12-08, main `ca0bb13`. Notion 초안과 실제 구현이 다른 경우 현재 코드 기준으로 작성했습니다.

## 1. 프로젝트 발전 과정

| 구분 | 4차 미니프로젝트 | 5차 미니프로젝트 |
|---|---|---|
| 목표 | AI 표지 생성 도서관리 화면 | 회원 기반 독서 커뮤니티 및 REST API 구축 |
| Frontend | React, Vite | 기존 화면 확장 및 Spring API 연동 |
| Backend | JSON Server, Node.js 미들웨어 | Spring Boot, Spring Data JPA |
| 데이터 | db.json | H2 File 기반 관계형 DB |
| 인증 | 없음 | 일반 로그인, Google OAuth2, 세션 |
| 평가 | 도서 집계값 직접 수정 | 회원별 좋아요·별점·리뷰 관리 |
| AI | Node.js에서 OpenAI 호출 | Spring RestClient에서 OpenAI 호출 |

## 2. 주요 기능

| 화면 | 기능 |
|---|---|
| 공통 | 영상 인트로, 헤더, 햄버거 메뉴, 이용 안내, Footer, 확인 모달, 알림, NotFound 화면, 동적 탭 제목 |
| 홈 | 제목·저자 검색, 인기 도서, 최신 도서, 구분·장르 필터, 더 보기 |
| 도서 상세 | 표지, 내용, 평균 별점, 좋아요 즉시 반영 및 실패 시 롤백, 리뷰, 상세 URL 및 링크 공유, 작성자 및 관리자 수정·삭제 |
| 도서 등록·수정 | 입력 검증, AI 표지 후보 2장 생성 및 선택, 변경 항목 저장 |
| 회원 | 아이디 중복 확인, 회원가입, 일반 로그인, Google 로그인, 로그아웃 |
| 마이페이지 | 프로필·가입일, 내 도서, 닉네임·비밀번호 변경, 회원 탈퇴 |
| 북적북적 | 게시판 목록, 인기 게시글, 검색, 게시글 CRUD, 좋아요·취소, 댓글 CRUD, 링크 공유, URL 기반 검색·페이지 관리 |
| 관리자 | 게시판 추가·수정·숨김 API, 공지 작성, 타 회원 콘텐츠 관리 API |

댓글 CRUD는 API와 화면 모두 구현되었습니다. 마이페이지는 등록한 책만 화면 연동되어 있으며 좋아요한 책·내 별점·내 리뷰는 조회 API 구현 완료, 화면 연동 예정입니다. 내 글·내 댓글 조회는 후속 작업입니다. 관리자 API 구현과 관리자 화면 연동은 구분합니다.

## 3. 기술 스택

| 영역 | 기술 |
|---|---|
| Frontend | React 19.3.1, Vite 8.3.8, JavaScript, CSS |
| Backend | Java 17, Spring Boot 4.2.0, Spring MVC, Spring Data JPA, Hibernate, Lombok, Bean Validation |
| Authentication | Spring Security, Google OAuth2, HttpSession, BCrypt |
| Database | H2, File mode, JPA |
| AI | OpenAI Images API, Spring RestClient |
| Build / Collaboration | Gradle Wrapper, npm, Git, GitHub Pull Request, Notion |

## 4. 시스템 아키텍처

```mermaid
flowchart LR
    U[사용자] --> F[React / Vite :5173]
    F -->|REST API / JSESSIONID| B[Spring Boot :8080]
    B -->|JPA / Hibernate| D[(H2 File DB)]
    B -->|RestClient| A[OpenAI Images API]
    B <-->|OAuth2| G[Google]
```

```mermaid
flowchart LR
    C[Controller] --> S[Service]
    S --> R[Repository]
    R --> E[Entity / H2]
    C -. 요청 및 응답 .-> DTO[DTO]
    C -. 예외 .-> H[GlobalExceptionHandler]
```

개발 환경에서는 Vite 프록시가 API 요청을 8080 포트로 전달합니다. 기존 JSON Server 및 별도 3000 포트 표지 생성 서버는 사용하지 않습니다.

## 5. 실행 방법

### 준비 환경

- JDK 17
- Node.js 20.19 이상 또는 22.12 이상 (Vite 8 요구 사항에 맞는 버전)
- Git, npm
- Google OAuth2 Web application Client ID / Secret
- OpenAI API Key (표지 생성 기능 사용 시)

### 저장소 다운로드

```bash
git clone https://github.com/rhtmdgus/Boogle.git
cd Boogle
```

### 백엔드 환경변수 설정

`backend/.env` 파일을 생성합니다. 아래 값은 예시이며 실제 발급받은 값으로 교체합니다.

```dotenv
GOOGLE_CLIENT_ID=your-google-client-id
GOOGLE_CLIENT_SECRET=your-google-client-secret
ADMIN_EMAILS=
OPENAI_API_KEY=your-openai-api-key
DEMO_DATA=true
```

- Spring은 실행 작업 디렉터리의 `.env`를 읽습니다. 아래처럼 `backend`에서 실행하는 것을 기준으로 합니다. IntelliJ의 Working directory가 저장소 루트라면 루트의 `.env`를 읽으므로 설정을 확인하세요.
- Google Cloud Console의 승인된 리디렉션 URI에 `http://localhost:8080/login/oauth2/code/google`을 등록합니다.
- `ADMIN_EMAILS`는 관리자 Google 이메일 목록(쉼표 구분)입니다.
- `DEMO_DATA=false`는 샘플 도서 초기화를 비활성화합니다. 기존 체험 계정 초기화까지 차단하는 설정은 아닙니다.
- API 키를 `VITE_` 환경변수나 프론트엔드 코드에 넣지 않습니다. `.env`와 DB 파일은 커밋하지 않습니다.
- 기존 `frontend/.env.example`은 이전 구조의 잔여 파일이며 현재 표지 생성 키는 백엔드에서 관리합니다.

### 백엔드 실행 (터미널 1)

저장소 루트에서:

```powershell
cd backend
.\gradlew.bat bootRun
```

macOS/Linux에서는 `./gradlew bootRun`을 사용합니다. IntelliJ에서는 backend Gradle 프로젝트를 연결한 뒤 `BoogleApplication`을 실행해도 됩니다.

### 프론트엔드 실행 (터미널 2)

저장소 루트에서:

```bash
cd frontend
npm install
npm run dev
```

브라우저에서 [http://localhost:5173](http://localhost:5173)을 엽니다. 백엔드는 `http://localhost:8080`에서 동작합니다. `npm run server`는 더 이상 필요하지 않습니다.

### H2 데이터베이스

| 항목 | 값 |
|---|---|
| JDBC URL | `jdbc:h2:file:./data/boogle;AUTO_SERVER=TRUE` |
| Driver | `org.h2.Driver` |
| User | `sa` |
| Password | 공란 |
| Hibernate | `ddl-auto: update` |

DB 파일은 실행 작업 디렉터리 기준 `data/boogle.mv.db`에 저장되며 재시작 후에도 유지됩니다. H2 Console이 활성화된 환경에서는 `http://localhost:8080/h2-console`에서 동일한 JDBC URL로 접속합니다. 팀원별 로컬 DB 파일은 자동으로 공유되지 않습니다.

기본 게시판은 `data.sql`로 초기화하며 중복 생성을 방지합니다. 샘플 도서 초기화는 도서가 비어 있을 때 샘플 도서 15권, 가상 독자 50명 및 평가 데이터를 생성합니다. 모든 도서를 삭제하면 재시작 시 샘플 데이터가 다시 생성될 수 있습니다.

## 6. 데이터베이스 설계

현재 구현된 Entity는 9개입니다. 아래 ERD는 실제 구현 관계를 중심으로 표현한 논리 ERD입니다.

```mermaid
erDiagram
    MEMBERS ||--o{ BOOKS : registers
    MEMBERS ||--o{ BOOK_LIKES : likes
    BOOKS ||--o{ BOOK_LIKES : receives
    MEMBERS ||--o{ BOOK_RATING : rates
    BOOKS ||--o{ BOOK_RATING : receives
    MEMBERS ||--o{ BOOK_REVIEWS : writes
    BOOKS ||--o{ BOOK_REVIEWS : receives
    BOARDS ||--o{ BOARD_POSTS : contains
    MEMBERS ||--o{ BOARD_POSTS : writes
    BOOKS o|--o{ BOARD_POSTS : references
    MEMBERS ||--o{ BOARD_POSTS_LIKES : likes
    BOARD_POSTS ||--o{ BOARD_POSTS_LIKES : receives
    MEMBERS ||--o{ BOARD_POSTS_COMMENTS : writes
    BOARD_POSTS ||--o{ BOARD_POSTS_COMMENTS : receives
```

| Entity | 주요 데이터 |
|---|---|
| Member | id, loginId, email, password, username, role, provider, providerId, createdAt |
| Book | id, title, author, contents, category, genre, image, likeCount, rating, ratingCount, member, timestamps |
| BookLike | id, book, member, createdAt |
| BookRating | id, book, member, rating, createdAt |
| BookReview | id, book, member, contents, timestamps |
| Board | id, code, name, description, bookRequired, sortOrder, active |
| Post | id, member, board, book, notice, title, contents, category, imageUrl, likeCount, commentCount, timestamps |
| PostLike | id, post, member, createdAt |
| PostComment | id, post, member, content (DB: contents), createdAt, updatedAt |

- 도서 표지는 BLOB으로 저장합니다. 도서·게시글 조회 응답에는 이미지 URL만 포함하고, 별도 GET /books/{id}/cover 요청으로 PNG 바이너리를 반환합니다.
- 게시글 삭제 시 관련 댓글은 외래키 CASCADE 설정으로 함께 삭제됩니다. 댓글 수정 시 updatedAt을 기록합니다.
- 좋아요와 별점은 회원별 기록을 관리하며 중복을 제한합니다.
- 도서 삭제 시 관련 좋아요·별점·리뷰를 삭제하고 연결 게시글의 도서 참조는 NULL로 처리하도록 설계했습니다.
- 회원 탈퇴 시 로그인 ID, 이메일, 비밀번호, 외부 인증 ID를 제거하고 `provider=DELETED`, 닉네임 `떠난 글벗`으로 변경합니다. 기존 활동과 PK는 유지합니다. 이후 인증 요청에서 탈퇴 회원을 차단합니다.
- `review`는 평균 별점, `reviewCount`는 별점 참여 인원입니다. 텍스트 리뷰 개수와 다릅니다.

## 7. REST API 명세

기존 Notion 설계 36개 중 36개(100%)가 구현되었으며, 신규 회원 관련 API 7개와 표지 조회 API 1개를 포함하면 현재 애플리케이션 API는 총 44개입니다. HTTP 메서드와 경로의 조합을 기준으로 집계했습니다. Google OAuth2 시작 및 콜백 경로는 별도로 계산합니다. 이는 코드상 경로 구현 수이며 전체 기능 테스트 통과 수가 아닙니다.

- 기본 URL: `http://localhost:8080`
- 인증: `JSESSIONID` 세션 쿠키
- 요청/응답: JSON (표지 조회는 image/png, 204 응답은 본문 없음)
- 날짜: LocalDateTime 기반 ISO 형식
- 목록 전체 개수: 페이지 조회의 `X-Total-Count` 헤더
- 권한: 공개 조회 / 로그인 회원 / 작성자 또는 관리자 / 관리자

| ID | 기능 | Method | Endpoint | 권한 | 성공 | 상태 |
|---|---|---|---|---|---|---|
| AUTH-01 | 회원가입 | POST | `/auth/signup` | 비로그인 | 201 | 구현 |
| AUTH-02 | 로그인 | POST | `/auth/login` | 비로그인 | 200 | 구현 |
| AUTH-03 | 로그아웃 | POST | `/auth/logout` | 로그인 | 204 | 구현 |
| AUTH-04 | 내 정보 | GET | `/auth/me` | 로그인 | 200 | 구현 |
| BOOK-01 | 최신 도서 목록 | GET | `/books` | 모두 | 200 | 구현 |
| BOOK-02 | 도서 상세 | GET | `/books/{id}` | 모두 | 200 | 구현 |
| BOOK-03 | 도서 등록 | POST | `/books` | USER | 201 | 구현 |
| BOOK-04 | 도서 부분 수정, AI 표지 저장 | PATCH | `/books/{id}` | 본인, ADMIN | 200 | 구현 |
| BOOK-05 | 도서 삭제 | DELETE | `/books/{id}` | 본인, ADMIN | 204 | 구현 |
| BOOK-06 | 인기 도서 목록 | GET | `/books/popular` | 모두 | 200 | 구현 |
| BOOK-07 | 도서 검색 | GET | `/books/search` | 모두 | 200 | 구현 |
| BOOK-08 | 내 도서 목록 | GET | `/books/mine` | 로그인 | 200 | 구현 |
| BOOK-09 | 도서 표지 조회 | GET | `/books/{id}/cover` | 모두 | 200 | 구현 |
| LIKE-01 | 도서 좋아요 | POST | `/books/{id}/likes` | USER | 200 | 구현 |
| LIKE-02 | 도서 좋아요 취소 | DELETE | `/books/{id}/likes` | USER | 200 | 구현 |
| RATING-01 | 별점 주기, 바꾸기 | PUT | `/books/{id}/rating` | USER | 200 | 구현 |
| RATING-02 | 별점 취소 | DELETE | `/books/{id}/rating` | USER | 200 | 구현 |
| REVIEW-01 | 리뷰 목록 | GET | `/books/{id}/reviews` | 모두 | 200 | 구현 |
| REVIEW-02 | 리뷰 작성 | POST | `/books/{id}/reviews` | USER | 201 | 구현 |
| REVIEW-03 | 리뷰 수정 | PATCH | `/reviews/{id}` | 본인, ADMIN | 200 | 구현 |
| REVIEW-04 | 리뷰 삭제 | DELETE | `/reviews/{id}` | 본인, ADMIN | 204 | 구현 |
| BOARD-01 | 게시판 목록 | GET | `/boards` | 모두 | 200 | 구현 |
| BOARD-02 | 게시판 추가 | POST | `/boards` | ADMIN | 201 | 구현 |
| BOARD-03 | 게시판 수정, 숨김 | PATCH | `/boards/{id}` | ADMIN | 200 | 구현 |
| POST-01 | 게시글 목록 | GET | `/posts` | 모두 | 200 | 구현 |
| POST-02 | 인기 게시글 | GET | `/posts/popular` | 모두 | 200 | 구현 |
| POST-03 | 게시글 상세 | GET | `/posts/{id}` | 모두 | 200 | 구현 |
| POST-04 | 게시글 작성 | POST | `/posts` | USER, 공지는 ADMIN | 201 | 구현 |
| POST-05 | 게시글 수정 | PATCH | `/posts/{id}` | 본인, ADMIN | 200 | 구현 |
| POST-06 | 게시글 삭제 | DELETE | `/posts/{id}` | 본인, ADMIN | 204 | 구현 |
| POST-07 | 게시글 좋아요 | POST | `/posts/{id}/likes` | USER | 200 | 구현 |
| POST-08 | 게시글 좋아요 취소 | DELETE | `/posts/{id}/likes` | USER | 200 | 구현 |
| CMT-01 | 댓글 목록 | GET | `/posts/{id}/comments` | 모두 | 200 | 구현 |
| CMT-02 | 댓글 작성 | POST | `/posts/{id}/comments` | USER | 201 | 구현 |
| CMT-03 | 댓글 수정 | PATCH | `/comments/{id}` | 본인, ADMIN | 200 | 구현 |
| CMT-04 | 댓글 삭제 | DELETE | `/comments/{id}` | 본인, ADMIN | 204 | 구현 |
| COVER-01 | 표지 후보 2장 생성 | POST | `/api/covers` | 로그인 | 200 | 구현 |
| AUTH-05 | 아이디 중복 확인 | GET | `/auth/check-login-id` | 공개 | 200 | 구현 |
| MEMBER-01 | 닉네임 변경 | PATCH | `/members/me/nickname` | 로그인 | 200 | 구현 |
| MEMBER-02 | 비밀번호 변경 | PATCH | `/members/me/password` | 로그인 | 204 | 구현 |
| MEMBER-03 | 회원 탈퇴 | DELETE | `/members/me` | 로그인 | 204 | 구현 |
| MEMBER-04 | 좋아요한 도서 | GET | `/members/me/liked-books` | 로그인 | 200 | 구현 |
| MEMBER-05 | 별점을 남긴 도서 | GET | `/members/me/ratings` | 로그인 | 200 | 구현 |
| MEMBER-06 | 작성한 도서 리뷰 | GET | `/members/me/reviews` | 로그인 | 200 | 구현 |

신규 API ID(AUTH-05, MEMBER-01~06, BOOK-09)는 문서 정리를 위한 제안입니다.

### 주요 요청 및 응답

**회원가입 — POST /auth/signup**

```json
{"loginId":"reader01","password":"example-password","username":"글벗"}
```

일반 로그인은 `loginId`, `password`를 사용합니다. 회원 응답은 `id`, `loginId`, `email`, `username`, `role`, `provider`, `createdAt`을 포함하며 비밀번호는 반환하지 않습니다. Google 로그인 시작 경로는 `/oauth2/authorization/google`입니다.

**도서 목록 및 검색**

| 요청 예시 | 설명 |
|---|---|
| `GET /books?page=1&size=5` | 최신 도서 |
| `GET /books?category=소설&genre=SF` | 구분·장르 필터 |
| `GET /books/popular?size=10` | 인기 도서 |
| `GET /books/search?title=서점` | 제목 검색 |
| `GET /books/search?author=홍길동` | 저자 검색 |
| `GET /books/mine` | 내 도서 |

페이지는 1부터 시작하고 도서 목록 크기는 최대 100입니다. 인기 도서는 좋아요가 1개 이상인 도서만 포함하며 좋아요 수, 평균 별점, 최신순을 기준으로 정렬합니다.

**도서 등록 — POST /books**

```json
{
  "title": "별빛 아래의 서점",
  "author": "홍길동",
  "contents": "작은 서점에서 만난 사람들의 이야기를 담은 책입니다.",
  "category": "",
  "genre": "",
  "coverImageUrl": ""
}
```

제목 최대 50자, 저자 최대 20자, 내용 10~2000자, 구분·장르 최대 20자입니다. 표지는 선택 사항입니다. 수정은 PATCH로 변경 항목을 전달합니다. 등록·표지 변경 요청의 coverImageUrl은 PNG Data URL이며, 조회 응답은 `/books/1/cover?v=해시값` 형식입니다. 표지를 변경하지 않을 때는 해당 필드를 생략합니다.

**표지 조회 — GET /books/{id}/cover**

PNG 바이너리 응답, 표지가 없거나 도서가 없으면 404. Cache-Control은 public, max-age=31536000, immutable을 적용합니다. 이미지 변경 시 해시 기반 URL이 바뀌어 새 표지를 요청합니다.

**도서 별점 — PUT /books/{id}/rating**

```json
{"rating":5}
```

1~5 정수 별점을 등록하거나 변경하며 평균 별점과 참여 인원을 재계산합니다. 리뷰는 `content` 필드로 최대 500자를 작성합니다.

**게시글 목록 및 좋아요**

- `GET /posts?board=FREE&page=1&size=10`
- `GET /posts?board=FREE&searchType=title&keyword=서점`
- 게시판 코드: `FREE`, `RECOMMEND`, `REPORT`. 도서 추천과 독후감은 도서 선택이 필요합니다.
- 게시글 제목 최대 200자, 내용 최대 5000자. 공지는 관리자만 작성할 수 있습니다.
- 상세 응답은 `liked`에 로그인 회원의 실제 좋아요 상태를 반환합니다. 목록 응답의 `liked`는 현재 개인 상태를 조회하지 않습니다. 인기 게시글은 활성 게시판의 공지가 아닌 글 중 좋아요와 댓글 수 합계가 1 이상인 글만 포함하며, 합계 내림차순 및 최신순으로 정렬합니다.
- 좋아요 취소 기록이 없어도 게시글 DELETE likes는 200을 반환합니다. 도서 좋아요 취소는 기록이 없으면 404를 반환하는 정책입니다.

```json
{"postId":1,"likeCount":12,"liked":false}
```

**게시글 댓글**

- 조회는 공개이며 작성은 로그인 필수입니다. 비활성 게시판의 조회·작성은 관리자 외에는 제한합니다.
- 작성·수정 요청: `{"content":"댓글 내용"}` (공백 제외 필수, 최대 500자).
- 수정·삭제는 작성자 또는 관리자만 가능합니다. 목록은 작성 시간 및 ID 오름차순입니다.
- 응답: id, postId, memberId, memberName, content, createdAt, updatedAt.
- 작성·삭제 시 게시글 잠금과 집계 쿼리로 댓글 수를 갱신합니다. 삭제는 204를 반환합니다.

**내 도서 활동 조회**

`GET /members/me/liked-books?page=1`, `/members/me/ratings?page=1`, `/members/me/reviews?page=1`은 로그인 회원의 활동을 최신순으로 조회합니다. 페이지당 10개이며 `X-Total-Count`를 반환합니다. 좋아요·별점 목록은 BookResponse, 리뷰 목록은 id, bookId, bookTitle, content, createdAt, updatedAt을 반환합니다. 현재 마이페이지 화면에는 아직 연동되지 않았습니다.

**회원 정보 변경**

| API | 요청 필드 |
|---|---|
| PATCH /members/me/nickname | username |
| PATCH /members/me/password | currentPassword, newPassword |
| DELETE /members/me | confirm (일반 회원 비밀번호, Google 회원 닉네임) |

### 공통 오류 응답

```json
{"message":"로그인이 필요합니다."}
```

| 상태 코드 | 의미 |
|---|---|
| 400 | 입력값 또는 요청 형식 오류 |
| 401 | 로그인 필요 또는 인증 실패 |
| 403 | 권한 부족 |
| 404 | 대상 없음 |
| 405 | 지원하지 않는 HTTP 메서드 |
| 409 | 중복 또는 데이터 충돌 |
| 415 | 지원하지 않는 미디어 유형 |
| 500 | 서버 내부 오류 |
| 502 | 외부 이미지 생성 API 오류 |
| 503 | 이미지 생성 API 키 미설정 등 서비스 이용 불가 |

## 8. AI 표지 생성

```mermaid
sequenceDiagram
    actor U as 사용자
    participant F as React
    participant B as Spring Boot
    participant A as OpenAI
    participant D as H2
    U->>F: 제목·저자·내용 입력
    F->>B: POST /api/covers
    B->>B: 로그인 및 입력 검증, 프롬프트 구성
    B->>A: Images API 호출
    A-->>B: Base64 이미지 후보 2장
    B-->>F: images 배열 (Data URL)
    U->>F: 표지 1장 선택
    F->>B: POST /books 또는 PATCH /books/id
    B->>D: 선택 표지 BLOB 저장
    F->>B: GET /books/id
    B-->>F: 표지 조회 URL 포함 JSON
    F->>B: GET /books/id/cover
    B-->>F: PNG 이미지 및 캐시 헤더
```

| 항목 | 설정 |
|---|---|
| model | gpt-image-2 |
| n | 2 |
| size | 1024x1536 |
| quality | low |
| output_format | png |
| 그림체 | 수채화 기본, 구분·장르별 분위기 조정 |

`CoverPromptBuilder`가 프롬프트를 구성하고 `CoverService`가 RestClient로 호출합니다. `POST /api/covers`는 로그인 회원만 사용할 수 있으며 성공 응답은 `{"images":["data:image/png;base64,...","data:image/png;base64,..."]}` 형태입니다. 생성 요청마다 비용이 발생할 수 있습니다.

## 9. 주요 화면 (4차 프로젝트 캡처)

아래 이미지는 기존 저장소의 4차 프로젝트 캡처입니다. 현재 회원 기능, 영상 인트로, 북적북적, 마이페이지 화면은 최신 캡처로 교체할 예정입니다.

### 홈

![홈](docs/screenshots/01_home.jpg)

### 검색 결과

![검색 결과](docs/screenshots/02_search.jpg)

### 햄버거 메뉴

![햄버거 메뉴](docs/screenshots/03_menu.jpg)

### 도서 등록

![도서 등록](docs/screenshots/04_register.png)

### 표지 생성 대기

![표지 생성 대기](docs/screenshots/05_waiting.jpg)

### 도서 상세

![도서 상세](docs/screenshots/06_detail.png)

### 완료 알림

![완료 알림](docs/screenshots/07_notice.jpg)

### 도서 수정

![도서 수정](docs/screenshots/08_edit.jpg)

### 삭제 확인

![삭제 확인](docs/screenshots/09_delete.jpg)

### 모바일

![모바일](docs/screenshots/10_mobile.jpg)

## 10. 폴더 구조

```text
Boogle/
├── README.md
├── README_v4.md (4차 문서 보존 예정)
├── docs/screenshots/
├── frontend/
│   ├── package.json
│   ├── vite.config.js
│   ├── public/
│   └── src/
│       ├── App.jsx
│       ├── App.css
│       ├── api.js
│       ├── authApi.js
│       ├── constants.js
│       └── components/
│           ├── layout/
│           ├── common/
│           └── pages/
└── backend/
    ├── build.gradle
    ├── gradlew.bat
    └── src/
        ├── main/
        │   ├── java/com/boogle/app/
        │   │   ├── BoogleApplication.java
        │   │   ├── config/
        │   │   ├── controller/
        │   │   ├── dto/
        │   │   ├── entity/
        │   │   ├── exception/
        │   │   ├── repository/
        │   │   └── service/
        │   └── resources/
        │       ├── application.yaml
        │       ├── data.sql
        │       └── demo/
        └── test/
```

## 11. 주요 설계 결정 및 개선

| 문제 | 적용한 설계 |
|---|---|
| 새로고침 후 평가 중복 가능 | 회원별 좋아요·별점 기록 및 유일성 제약 |
| 집계값 동시 수정 | 트랜잭션, 비관적 락, 집계 쿼리 |
| 서버 재시작 시 데이터 소실 | H2 File 모드 |
| 표지 생성 서버 분리 | Spring Boot로 AI 호출 통합 |
| API 키 노출 위험 | 백엔드 환경변수 관리 |
| 탈퇴 시 외래키 관계 손상 | 개인정보 제거 및 회원 PK 유지 |
| 탈퇴 회원의 다른 세션 접근 | 인증 시 DELETED 검사 및 세션 속성 제거 |
| 오류 응답 불일치 | 공통 예외 처리 및 프론트 오류 안내 |
| 목록 JSON에 대용량 Base64 포함 | 이미지 전용 API 및 PNG 바이너리 응답 (#33) |
| 표지 반복 다운로드 | 이미지 해시 기반 URL 및 365일 캐시 (#33) |
| 게시글 연관 데이터 추가 조회 | EntityGraph 적용 (#33) |
| 반응 없는 글의 인기 목록 노출 | 좋아요와 댓글 합계 1 이상 조건 (#31, #33) |
| 반응 없는 도서의 인기 목록 노출 | 좋아요 1개 이상 조건 (#36) |
| 좋아요 응답 대기 | 낙관적 UI 업데이트 및 실패 시 롤백 (#34) |
| 상세 화면 공유 및 탐색 상태 | 상세 URL, 링크 복사, NotFound, 탭 제목, 검색·페이지 URL 관리 (#34) |
| 내 도서 활동 조회 | 로그인 기반 조회 API 및 페이지네이션 (#36) |
| 댓글 권한 및 집계 | 작성자·관리자 권한 검증, 트랜잭션 및 비관적 락 (#37) |
| Footer CSS 구문 오류 | 닫는 중괄호 및 중복 스타일 정리 (#28) |
| 게시글 좋아요 화면 상태만 변경 | 서버 등록·취소 API 및 상세 liked 연동 (#32) |
| 반복 UI 코드 | LikeButton, ConfirmModal 등 공통 컴포넌트 재사용 |

## 12. 역할 분담

### 4차 — 기존 README 기준

| 이름 | 담당 |
|---|---|
| 정하람 | App, Header, HamburgerMenu, ServiceGuideModal, 통합 및 Merge |
| 김재기 | 검색, 필터, 도서 목록·카드, 홈, Footer, CSS |
| 고승현 | BookDetail, LikeButton, StarRating |
| 양경모 | BookForm, CoverPicker, 표지 생성 서버 및 OpenAI 연동 |

### 5차 — API 설계서 및 진행 역할 기준

| 이름 | 담당 |
|---|---|
| 고승현 | PM, API·ERD 설계 검토, PR 코드 리뷰 및 통합 관리 |
| 박영민 | 회원 인증 및 회원 관리, 마이페이지 |
| 양경모 | 도서 CRUD, 좋아요, 별점, 리뷰, AI 표지 생성 백엔드 |
| 김재기 | 게시판 및 게시글 CRUD, 백엔드 연동, DB 초기화 및 공통 오류 처리 |
| 정하람 | 게시글 좋아요, 댓글 CRUD, 게시글 상세 UI |

5차 역할은 설계서의 담당자와 확인된 작업을 중심으로 정리했으며 최종 기여 내역은 팀 확인 후 확정합니다.

## 13. 테스트 및 협업

```powershell
# backend 디렉터리
.\gradlew.bat test
```

```bash
# frontend 디렉터리
npm run build
```

AI 표지 생성 Controller, 프롬프트 구성, 외부 API 응답 처리 테스트는 #25에서 추가되었으나 #36에서 관련 테스트 파일 3개가 삭제되었습니다. 복구 여부는 후속 검토 대상입니다. #36 작성자는 오프라인 Gradle 빌드 성공을, #37 작성자는 백엔드 컴파일·댓글 API 동작 및 프론트 빌드 확인을 보고했습니다. 수정·삭제 추가 이후 전체 재검증 여부는 확인되지 않았습니다. PR #32 작성자는 프론트 빌드와 H2 인메모리 환경의 좋아요 등록·취소·반복 취소·수정 시간 유지 검증을 보고했습니다. 최신 main 전체에 대한 통합 테스트 완료를 의미하지는 않습니다.

협업은 기능 브랜치 → Pull Request → 코드 리뷰 → main 통합 방식으로 진행합니다.

### 협업 및 코드 리뷰 원칙

- 최초 API 설계서의 담당 기능을 기준으로 작업합니다.
- 다른 담당자의 기능이나 공통 파일 수정이 필요하면 변경 목적과 영향 범위를 담당자 및 PM에게 사전 공유합니다.
- PR 검토 시 담당 범위 외 수정, 열린 PR 간 중복 개발, 기존 기능 및 테스트 삭제 여부를 확인합니다.
- 최신 main을 반영하고 충돌 해결 시 양쪽의 필요한 기능을 보존합니다.
- 위 원칙은 팀 협업 기준이며 자동 CODEOWNERS 승인 정책이 적용되었다는 의미는 아닙니다.

## 14. 개발 이력 및 구현 현황

[전체 Pull Request 이력](https://github.com/rhtmdgus/Boogle/pulls?q=is%3Apr)

기준 커밋에서 PR #1~#38 중 34개가 병합되었습니다. #11, #16의 영상 인트로 작업은 #18에서 통합되었습니다. #35, #38의 마이페이지 작업은 병합 없이 종료되었습니다.

| PR | 반영 내용 |
|---|---|
| #1~4 | 게시판·게시글 기반, CORS 및 프론트 연동 |
| #5~9 | 도서 조회·BLOB 저장, Google 인증, 세션 조회·로그아웃, 도서 CRUD |
| #10, #12~15 | 로그인 UI, 도서 좋아요·별점·리뷰 및 목록 API 연동 |
| #17~22 | 일반 인증, 영상 인트로, 게시판 초기화, 회원가입, 공통 확인 모달 |
| #23~25 | 게시글 좋아요, 예외 처리, AI 표지 생성 Spring 이전 |
| #26~28 | H2 영구 저장, 샘플 데이터, Footer 및 게시글 상세 UI 개선 |
| #29~30 | 마이페이지, 회원 탈퇴 및 기존 세션 차단 |
| #31~33 | 인기 게시글 조건, 좋아요 취소 및 UI 연동, 표지 전송·조회 성능 개선 |
| #34 | 상세 URL, 공유, NotFound, 낙관적 좋아요, 탐색 상태 관리 |
| #36 | 내 도서 활동 조회 API, 인기 도서 기준 변경 |
| #37 | 댓글 CRUD API 및 화면 연동 |

### 남은 기능

| 마이페이지 활동 | 조회 API | 화면 연동 |
|---|---|---|
| 등록한 책 | 구현 | 구현 |
| 좋아요한 책 | 구현 | 예정 |
| 내 별점 | 구현 | 예정 |
| 내 리뷰 | 구현 | 예정 |
| 내 글 | 예정 | 예정 |
| 내 댓글 | 예정 | 예정 |

- 관리자 게시판 관리 화면: 생성·수정 API는 구현되어 있으나 전용 화면 연동은 확인되지 않습니다.

### 코드 품질 및 통합 검증

- AI 표지 생성 테스트 복구 검토 및 댓글 CRUD 권한·집계 테스트 추가
- 비활성 게시판의 좋아요 및 댓글 수정·삭제 접근 정책 보완
- 게시글 수정과 좋아요·댓글 집계 동시 요청 시 정합성 검증
- 댓글 조회 중 작성 및 화면 전환 시 비동기 응답 처리 개선
- 관리자 닉네임 정책, trim 이후 입력 검증, Google 탈퇴 재인증 검토

### 운영 배포 전 검토 사항

현재 서비스는 교육용 로컬 개발 환경을 기준으로 합니다. 아래는 완료된 기능의 재구현 목록이 아니라 운영 환경으로 확장할 때의 검토 사항입니다.

- 개발용 계정 및 비밀값 관리, CSRF 보호, 운영 CORS 및 OAuth 리디렉션 설정
- 이미지 BLOB 조회 및 해시 계산 비용, OpenAI 호출 제한, 운영 DB와 백업 정책
- 접근 권한 및 동시 요청에 대한 통합 테스트, 실제 개인정보 처리방침과 운영 주체 표기
- 최신 화면 캡처 및 전체 기능 검증

표지 API 분리로 JSON 전송량 감소와 캐시 활용이 가능해졌으나 DB BLOB 조회 자체를 제거한 것은 아닙니다. EntityGraph 적용의 실제 SQL 감소량 및 응답 시간은 별도 측정이 필요합니다.
