# AIVLE BOOKS (Backend)

> **KT 에이블스쿨 10기 5차 미니프로젝트 (AI트랙 03반 10조)**  
> **프로젝트 기간:** 2026.12.04 ~ 2026.12.09 (미니프로젝트 4 프론트엔드에 이은 백엔드 구축)  
> Spring Boot, Spring Data JPA, Spring Security 기반의 도서 관리(CRUD), 좋아요(Likes), AI 생성 프롬프트 관리 RESTful API 서버

---

## 1. 프로젝트 개요

**AIVLE BOOKS Backend**는 미니프로젝트 4에서 개발된 React 프론트엔드의 Mock 서버(`json-server`)를 대체하여 확장성을 갖춘 **Spring Boot REST API 백엔드 서버**입니다.

- **도서 관리(Books):** 장르별 도서 목록 조회, 상세 조회, 신규 도서 등록, 도서 정보 수정, 도서 삭제
- **사용자 인증 및 인가(Security):** Spring Security 기반 세션 인증(`JSESSIONID`), BCrypt 비밀번호 암호화, 회원가입 및 로그인/로그아웃
- **좋아요 관리(Likes):** 회원별 관심 도서 등록·취소, 사용자별 좋아요 목록 조회
- **AI 프롬프트 보관(Prompts):** AI 표지 생성 시 사용자가 직접 입력한 커스텀 프롬프트를 회원별로 영구 저장 및 조회
- **견고한 데이터 유효성 및 예외 처리:** `@Valid`, `@NotBlank` 검증, `@RestControllerAdvice` 전역 예외 처리

---

## 2. 팀원 및 역할 분담 (R&R)

### 미니프로젝트 5 백엔드 및 통합 R&R

| 이름 | 팀 내 역할 | 백엔드 및 프로젝트 담당 업무 |
| :--- | :--- | :--- |
| **양준원** | 조장 | 1. 예외 처리 아키텍처 수립 (`GlobalExceptionHandler`, `BookNotFoundException` 등), <br/> 2. Full-stack 연동 케이스별 QA |
| **서승준** | 발표자 / PM | 1. 프로젝트 관리 및 API 정의서 설계, <br/> 2. AI / 프론트 연동 <br/> 3. UI 추가 사전 테스트|
| **남도현** | PPT 제작 | 1. ERD 설계, <br/> 2. Spring Security 기반 회원가입/로그인 인증(`User`, `UserService`, `WebSecurityConfig`), <br/> 3. 좋아요(`Likes`) 엔티티 및 API 구현 |
| **남건우** | 검토 담당자 | 1. `BookController` CUD API 구현 및 검토, <br/> 2. `Prompt` 엔티티·리포지토리·컨트롤러 구현, 커스텀 프롬프트 API 연동 |
| **이은수** | 서기 | 1. `BookService` 로직 구현, <br/> 2. 도서 엔티티 `@Lob` Base64 텍스트 컬럼 튜닝, <br/> 3. 전체 회의록 및 README 정리 |

---

## 3. 기술 스택 (Tech Stack)

| 구분 | 기술 / 라이브러리 | 버전 | 용도 및 설명 |
| :--- | :--- | :--- | :--- |
| **Language** | `Java` | 17 | 현대적 문법과 표준 JVM 환경 |
| **Framework** | `Spring Boot` | 4.2.0 | 백엔드 애플리케이션 프레임워크 |
| **Security** | `Spring Security` | - | 세션 기반 인증, BCrypt 암호화, CORS 설정 |
| **Database** | `H2 Database` (In-Memory) | - | 빠른 개발 및 테스트를 위한 인메모리 RDBMS |
| **ORM / Data** | `Spring Data JPA (Hibernate)` | - | 객체-관계 매핑, 자동 DDL 생성, `@Lob` 대용량 데이터 관리 |
| **Validation** | `Spring Boot Starter Validation` | - | `@Valid`, `@NotBlank` 기반 입력값 유효성 검증 |
| **Build Tool** | `Gradle` | - | 의존성 관리 및 프로젝트 빌드 |
| **Utilities** | `Lombok` | - | 보일러플레이트 코드 감소 (`@Getter`, `@Setter`, `@RequiredArgsConstructor` 등) |

---

## 📂 4. 프로젝트 구조

```text
aivlebooks_backend/
├── build.gradle                        # Gradle 빌드 스크립트 및 의존성 설정
├── settings.gradle
├── README.md                           # 백엔드 프로젝트 설명서 (본 문서)
└── src/
    ├── main/
    │   ├── java/me/book/aivlebooks/
    │   │   ├── AivlebooksApplication.java  # Spring Boot 애플리케이션 메인 진입점
    │   │   ├── config/
    │   │   │   ├── WebConfig.java          # Spring MVC 설정 (정적 리소스 등)
    │   │   │   └── WebSecurityConfig.java  # Spring Security, CORS, 인증/인가 필터체인
    │   │   ├── controller/
    │   │   │   ├── BookController.java     # 도서 관련 REST API (/books)
    │   │   │   ├── LikesApiController.java # 좋아요 관련 REST API (/likes_list)
    │   │   │   ├── PromptController.java   # 프롬프트 저장/조회 REST API (/prompts)
    │   │   │   └── UserApiController.java   # 회원가입 및 내 정보 조회 (/signup, /me)
    │   │   ├── domain/                     # JPA 엔티티 클래스
    │   │   │   ├── Book.java               # 도서 엔티티
    │   │   │   ├── Likes.java              # 좋아요 엔티티
    │   │   │   ├── Prompt.java             # 커스텀 프롬프트 엔티티
    │   │   │   └── User.java               # 사용자 계정 엔티티 (UserDetails 구현)
    │   │   ├── dto/
    │   │   │   └── AddUserRequest.java     # 회원가입 요청 DTO (유효성 검사 포함)
    │   │   ├── exception/                  # 예외 처리 모듈
    │   │   │   ├── BookNotFoundException.java       # 도서 미존재 예외 (404)
    │   │   │   ├── DuplicateUsernameException.java # 아이디 중복 예외 (409)
    │   │   │   └── GlobalExceptionHandler.java     # 전역 예외 처리기 (@RestControllerAdvice)
    │   │   ├── repository/                 # Spring Data JPA Repository
    │   │   │   ├── BookRepository.java
    │   │   │   ├── LikesRepository.java
    │   │   │   ├── PromptRepository.java
    │   │   │   └── UserRepository.java
    │   │   └── service/                    
    │   │       ├── BookService.java
    │   │       ├── LikesService.java
    │   │       ├── PromptService.java
    │   │       ├── UserService.java
    │   │       └── UserDetailService.java  # Spring Security 사용자 인증 서비스
    │   └── resources/
    │       └── application.yml             # H2 DB, JPA, 포트 설정
    └── test/
        └── java/me/book/aivlebooks/        # 단위 및 슬라이스 테스트
```

---

## 5. ERD 및 데이터베이스 설계

인메모리 H2 데이터베이스(`jdbc:h2:mem:bookdb`)를 활용하며, JPA `ddl-auto: create`를 통해 부팅 시 자동 생성됩니다.

```mermaid
erDiagram
    USERS ||--o{ LIKES : "누름"
    BOOKS ||--o{ LIKES : "받음"
    USERS ||--o{ PROMPTS : "저장"

    USERS {
        uuid id PK "UUID 고유 식별자"
        string username UK "사용자 아이디 (고유값)"
        string password "BCrypt 암호화된 비밀번호"
        datetime created_at "가입 일시"
        datetime updated_at "수정 일시"
    }

    BOOKS {
        bigint id PK "자동 증가 ID"
        string title "도서 제목 (@NotBlank)"
        string author "저자 (@NotBlank)"
        string category "도서 장르 (@NotBlank)"
        text content "도서 본문/줄거리 (@Lob TEXT)"
        text cover_image_url "표지 이미지 Base64 URL (@Lob TEXT)"
        datetime created_at "등록 일시"
        datetime updated_at "수정 일시"
    }

    LIKES {
        uuid id PK "UUID 고유 식별자"
        string user_id "사용자 아이디"
        bigint book_id "도서 고유 ID"
        datetime created_at "등록 일시"
    }

    PROMPTS {
        bigint id PK "자동 증가 ID"
        string title "프롬프트 제목 (선택)"
        string content "프롬프트 내용 (최대 1000자, @NotBlank)"
        string user_id "사용자 아이디"
    }
```

### 엔티티 설계 주요 기술 포인트
- **대용량 Base64 이미지 처리 (`@Lob` & `columnDefinition = "TEXT"`):**  
  AI 표지 이미지는 2~3MB 수준의 Base64 Data URL 문자열로 전달되므로, 기본 `VARCHAR(255)` 한계를 극복하기 위해 `Book` 엔티티의 `coverImageUrl`과 `content` 컬럼을 `@Lob` 및 `TEXT` 타입으로 매핑했습니다.
- **아이디 식별 체계 최적화:**  
  URL 파라미터 및 포스트맨 테스트 용이성을 고려하여 `Book`과 `Prompt`는 `Long (IDENTITY)`을 채택하고, `User`와 `Likes`는 분산 식별에 유리한 `UUID`를 적용했습니다.

---

## 6. REST API 명세서

- **Base URL:** `http://localhost:8080`
- **통신 프로토콜:** HTTP/JSON, 세션 쿠키 인증(`credentials: include`)
- **CORS 설정:** `http://localhost:5173` 허용, `AllowCredentials = true`

### 1) 회원 인증 API (Spring Security)

| Method | Endpoint | 설명 | 인증 필요 | 요청 본문 / 파라미터 | 응답 상태 |
| :--- | :--- | :--- | :---: | :--- | :--- |
| `POST` | `/signup` | 신규 회원가입 | X | `{ "username": "id", "password": "pw" }` | `201 Created` / `400` / `409` |
| `POST` | `/login` | 로그인 (세션 발급) | X | `form-urlencoded` (`username`, `password`) | `200 OK` (쿠키 발급) / `400` / `401` |
| `POST` | `/logout` | 로그아웃 (세션 무효화) | X | - | `200 OK` |
| `GET` | `/me` | 현재 세션 사용자 확인 | O | - | `200 OK` (`{ "username": "id" }`) / `401` |

### 2) 도서 관리 API (`/books`)

| Method | Endpoint | 설명 | 인증 필요 | 요청 본문 / 파라미터 | 응답 상태 |
| :--- | :--- | :--- | :---: | :--- | :--- |
| `GET` | `/books` | 전체 도서 목록 조회 | X | - | `200 OK` (Book 목록) |
| `GET` | `/books/{id}` | 도서 상세 정보 조회 | X | Path Variable: `id` (Long) | `200 OK` (Book 객체) / `404` |
| `POST` | `/books` | 신규 도서 등록 | O | `{ "title", "author", "category", "content", "coverImageUrl" }` | `201 Created` (생성된 Book) / `400` |
| `PATCH` | `/books/{id}` | 도서 정보 또는 표지 수정 | O | 수정할 필드 JSON | `200 OK` (수정된 Book) / `404` |
| `DELETE`| `/books/{id}` | 도서 삭제 | O | Path Variable: `id` (Long) | `204 No Content` / `404` |

### 3) 좋아요 API (`/likes_list`)

| Method | Endpoint | 설명 | 인증 필요 | 요청 본문 / 파라미터 | 응답 상태 |
| :--- | :--- | :--- | :---: | :--- | :--- |
| `GET` | `/likes_list/{userId}` | 유저의 좋아요 목록 조회 | O | Path Variable: `userId` (String) | `200 OK` (Likes 배열) |
| `POST` | `/likes_list/{userId}/{bookId}` | 도서 좋아요 등록 | O | Path: `userId`, `bookId` | `200 OK` (생성된 Likes) |
| `DELETE`| `/likes_list/{userId}/{bookId}` | 도서 좋아요 취소 | O | Path: `userId`, `bookId` | `204 No Content` |

### 4) 커스텀 프롬프트 API (`/prompts`)

| Method | Endpoint | 설명 | 인증 필요 | 요청 본문 / 파라미터 | 응답 상태 |
| :--- | :--- | :--- | :---: | :--- | :--- |
| `GET` | `/prompts` | 내 프롬프트 목록 조회 | O | `@AuthenticationPrincipal` 기반 자동 조회 | `200 OK` (Prompt 배열) |
| `POST` | `/prompts` | 커스텀 프롬프트 저장 | O | `{ "title": "제목", "content": "프롬프트 내용" }` | `201 Created` / `400` |
| `PATCH` | `/prompts/{id}` | 프롬프트 수정 | O | 수정할 필드 JSON | `200 OK` / `404` |
| `DELETE`| `/prompts/{id}` | 프롬프트 삭제 | O | Path Variable: `id` (Long) | `204 No Content` |

---

## 7. 예외 처리 및 보안 아키텍처

### 1) 전역 예외 처리 (`@RestControllerAdvice`)
- **`BookNotFoundException` (404 Not Found):** 존재하지 않는 도서 ID 접근 시 명확한 에러 JSON 반환
- **`MethodArgumentNotValidException` (400 Bad Request):** `@Valid` 검증 실패 시 오류가 발생한 필드명과 에러 메시지를 `Map<String, String>` 구조로 프론트엔드에 전달
- **`DuplicateUsernameException` (409 Conflict):** 회원가입 시 이미 등록된 아이디에 대한 충돌 예외 처리

### 2) Spring Security 세션 보안 및 인증
- 세션 기반 인증 필터를 적용하여 도서 조회(GET)는 누구나 접근 가능하되, CUD 및 좋아요, 프롬프트 작업은 반드시 인증을 거치도록 보호합니다.
- 인증되지 않은 비인가 접근 시 `401 Unauthorized` (`"로그인이 필요한 서비스입니다."`), 접근 권한 미달 시 `403 Forbidden` JSON 메시지를 규격화하여 응답합니다.
- CSRF 비활성화 및 React 개발 서버(`http://localhost:5173`)와의 Credentials 허용 CORS 정책을 완비했습니다.

---

## 8. 서버 실행 방법

### ① 사전 요구 사항
- `JDK 17` 이상 설치
- Gradle (Gradle Wrapper 포함)

### ② 프로젝트 빌드 및 실행

**Windows 환경:**
```powershell
cd aivlebooks_backend
.\gradlew.bat bootRun
```

**macOS / Linux 환경:**
```bash
cd aivlebooks_backend
./gradlew bootRun
```

서버가 정상적으로 구동되면 포트 `8080`에서 서비스가 시작됩니다.

### ③ H2 Database 웹 콘솔 접속
- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:bookdb`
- User Name: `sa`
- Password: `1234`
