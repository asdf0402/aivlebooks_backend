# KT AIVLE School 10기 5차 미니프로젝트 - 도서 및 좋아요 API

## 1. 프로젝트 개요

도서 관리 서비스의 백엔드에서 도서 등록, 조회, 검색, 수정, 삭제와 사용자별 좋아요 기능을 제공하는 REST API를 설계한다.

### 개발 범위

- BOOKS: 도서 CRUD, 검색, 카테고리 필터링, 정렬, 페이지네이션
- LIKES: 좋아요 등록 및 취소, 내 좋아요 여부 확인, 내 좋아요 도서 목록 조회

## 2. ERD 및 테이블 정의

```mermaid
erDiagram
    USERS ||--o{ BOOKS : registers
    USERS ||--o{ LIKES : likes
    BOOKS ||--o{ LIKES : receives
    USERS {
        uuid id PK
    }
    BOOKS {
        uuid id PK
        uuid user_id FK
        string title
        string author
        string category
        text content
        string cover_image_url
        int view_count
        int like_count
        datetime created_at
        datetime updated_at
    }
    LIKES {
        uuid id PK
        uuid user_id FK
        uuid book_id FK
        datetime created_at
    }
```

### 2.1. BOOKS

| 컬럼명 | 자료형 | Key | 설명 |
| --- | --- | --- | --- |
| id | uuid | PK | 도서 고유 ID |
| user_id | uuid | FK | 등록자 ID (`USERS.id`) |
| title | string | | 도서 제목 |
| author | string | | 저자 |
| category | string | | 카테고리 |
| content | text | | 도서 본문 |
| cover_image_url | string | | 표지 이미지 URL |
| view_count | int | | 조회수 |
| like_count | int | | 좋아요 수 |
| created_at | datetime | | 등록 일시 |
| updated_at | datetime | | 수정 일시 |

### 2.2. LIKES

| 컬럼명 | 자료형 | Key | 설명 |
| --- | --- | --- | --- |
| id | uuid | PK | 좋아요 고유 ID |
| user_id | uuid | FK | 사용자 ID (`USERS.id`) |
| book_id | uuid | FK | 도서 ID (`BOOKS.id`) |
| created_at | datetime | | 좋아요 등록 일시 |

`(user_id, book_id)` 복합 UNIQUE 제약은 API 정의서의 제안 사항이다. 적용 시 한 사용자가 동일 도서에 중복 좋아요를 등록하지 못하도록 보장한다.

## 3. API 정의서

- Base Path: `/api/v1`
- Content-Type: `application/json` (JSON 요청 본문이 있는 경우)
- UUID는 JSON 문자열, 날짜는 ISO 8601 UTC, 정수는 JSON number로 전달한다.
- JSON 필드명은 `snake_case`를 사용한다.
- 인증이 필요한 요청은 `Authorization: Bearer <access_token>` 헤더를 사용한다.
- 도서 목록 및 상세 조회는 공개 API이며, 도서 등록/수정/삭제 및 좋아요 API는 인증이 필요하다.

### 3.1. API 목록

| 구분 | 서비스(메뉴) | API 이름 | Method | REST API | 인증 | 성공 | 오류 |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Book | Books | 도서 목록 및 검색 | `GET` | `/api/v1/books` | 불필요 | 200 | 400 |
| Book | Books | 도서 상세 조회 | `GET` | `/api/v1/books/{book_id}` | 불필요 | 200 | 404 |
| Book | Books | 도서 등록 | `POST` | `/api/v1/books` | 필요 | 201 | 400, 401 |
| Book | Books | 도서 수정 | `PATCH` | `/api/v1/books/{book_id}` | 필요 | 200 | 400, 401, 404 |
| Book | Books | 도서 삭제 | `DELETE` | `/api/v1/books/{book_id}` | 필요 | 200 | 401, 404 |
| Book | Likes | 좋아요 등록 | `PUT` | `/api/v1/books/{book_id}/like` | 필요 | 200 | 401, 404 |
| Book | Likes | 좋아요 취소 | `DELETE` | `/api/v1/books/{book_id}/like` | 필요 | 200 | 401, 404 |
| Book | Likes | 내 좋아요 여부 | `GET` | `/api/v1/books/{book_id}/like` | 필요 | 200 | 401, 404 |
| MyPage | Likes | 내 좋아요 목록 | `GET` | `/api/v1/users/me/likes` | 필요 | 200 | 400, 401 |

모든 API에 HTTP 500 서버 내부 오류가 공통 적용된다. 아래 상세 명세는 첨부 엑셀의 요청 및 응답 예시를 기준으로 한다.

### 3.2. 공통 요청 및 응답 규칙

- `book_id`는 UUID 형식의 Path Variable이다.
- `page`는 1부터 시작하며 `size` 기본값은 20이다. 최대 100은 제안 사항이다.
- `q`는 제목, 저자, 본문, 카테고리 검색에 사용하는 통합 검색어(제안)이다.
- `sort`는 `latest`, `views`, `likes`를 사용한다. 세부 기본값과 동률 정렬 기준은 구현 시 확정한다.
- 도서 등록 요청에서 `user_id`, `view_count`, `like_count`, 생성/수정 일시는 클라이언트가 직접 지정하지 않는다.
- 응답의 성공 형식은 `status`, `message`, `data`이며 오류 형식은 `status`, `message`이다.

### 3.3. API 상세 명세

#### 3.3.1. 도서 목록 및 검색

`GET /api/v1/books`

**입력데이터**

```text
Query (선택):
q=검색어
category=소설
sort=latest | views | likes
page=1&size=20
```

**반환데이터 (HTTP 200)**

```json
{
    "status": "success",
    "message": "도서 목록 및 검색 성공",
    "data": {
        "items": [
            {
                "id": "550e8400-e29b-41d4-a716-446655440001",
                "user_id": "550e8400-e29b-41d4-a716-446655440000",
                "title": "도서 제목",
                "author": "저자",
                "category": "소설",
                "cover_image_url": "https://example.com/cover.jpg",
                "view_count": 0,
                "like_count": 0,
                "created_at": "2026-12-04T02:00:00Z",
                "updated_at": "2026-12-04T02:00:00Z"
            }
        ],
        "page": 1,
        "size": 20,
        "total": 1
    }
}
```

**오류데이터**

| HTTP 상태코드 | message |
| --- | --- |
| 400 | 잘못된 입력값입니다. |

#### 3.3.2. 도서 상세 조회

`GET /api/v1/books/{book_id}`

**입력데이터**

```text
Path: book_id (UUID)
```

**반환데이터 (HTTP 200)**

```json
{
    "status": "success",
    "message": "도서 상세 조회 성공",
    "data": {
        "id": "550e8400-e29b-41d4-a716-446655440001",
        "user_id": "550e8400-e29b-41d4-a716-446655440000",
        "title": "도서 제목",
        "author": "저자",
        "category": "소설",
        "content": "본문",
        "cover_image_url": "https://example.com/cover.jpg",
        "view_count": 0,
        "like_count": 0,
        "created_at": "2026-12-04T02:00:00Z",
        "updated_at": "2026-12-04T02:00:00Z"
    }
}
```

**오류데이터**

| HTTP 상태코드 | message |
| --- | --- |
| 404 | 도서를 찾을 수 없습니다. |

#### 3.3.3. 도서 등록

`POST /api/v1/books`

**입력데이터**

```text
Header: Authorization: Bearer <access_token>
Body:
```

```json
{
    "title": "도서 제목",
    "author": "저자",
    "category": "소설",
    "content": "본문",
    "cover_image_url": "https://example.com/cover.jpg"
}
```

**반환데이터 (HTTP 201)**

```json
{
    "status": "success",
    "message": "도서 등록 성공",
    "data": {
        "id": "550e8400-e29b-41d4-a716-446655440001",
        "user_id": "550e8400-e29b-41d4-a716-446655440000",
        "title": "도서 제목",
        "author": "저자",
        "category": "소설",
        "content": "본문",
        "cover_image_url": "https://example.com/cover.jpg",
        "view_count": 0,
        "like_count": 0,
        "created_at": "2026-12-04T02:00:00Z",
        "updated_at": "2026-12-04T02:00:00Z"
    }
}
```

**오류데이터**

| HTTP 상태코드 | message |
| --- | --- |
| 400 | 잘못된 입력값입니다. |
| 401 | 인증이 필요하거나 토큰이 만료되었습니다. |

#### 3.3.4. 도서 수정

`PATCH /api/v1/books/{book_id}`

**입력데이터**

```text
Header: Authorization: Bearer <access_token>
Path: book_id (UUID)
Body (변경 필드):
```

```json
{
    "title": "수정 제목"
}
```

**반환데이터 (HTTP 200)**

```json
{
    "status": "success",
    "message": "도서 수정 성공",
    "data": {
        "id": "550e8400-e29b-41d4-a716-446655440001",
        "user_id": "550e8400-e29b-41d4-a716-446655440000",
        "title": "수정 제목",
        "author": "저자",
        "category": "소설",
        "content": "본문",
        "cover_image_url": "https://example.com/cover.jpg",
        "view_count": 0,
        "like_count": 0,
        "created_at": "2026-12-04T02:00:00Z",
        "updated_at": "2026-12-04T02:00:00Z"
    }
}
```

**오류데이터**

| HTTP 상태코드 | message |
| --- | --- |
| 400 | 잘못된 입력값입니다. |
| 401 | 인증이 필요하거나 토큰이 만료되었습니다. |
| 404 | 도서를 찾을 수 없습니다. |

#### 3.3.5. 도서 삭제

`DELETE /api/v1/books/{book_id}`

**입력데이터**

```text
Header: Authorization: Bearer <access_token>
Path: book_id (UUID)
```

**반환데이터 (HTTP 200)**

```json
{
    "status": "success",
    "message": "도서 삭제 성공",
    "data": null
}
```

**오류데이터**

| HTTP 상태코드 | message |
| --- | --- |
| 401 | 인증이 필요하거나 토큰이 만료되었습니다. |
| 404 | 도서를 찾을 수 없습니다. |

#### 3.3.6. 좋아요 등록

`PUT /api/v1/books/{book_id}/like`

**입력데이터**

```text
Header: Authorization: Bearer <access_token>
Path: book_id (UUID)
Body 없음
```

**반환데이터 (HTTP 200)**

```json
{
    "status": "success",
    "message": "좋아요 등록 성공",
    "data": {
        "book_id": "550e8400-e29b-41d4-a716-446655440001",
        "liked": true,
        "like_count": 1
    }
}
```

**오류데이터**

| HTTP 상태코드 | message |
| --- | --- |
| 401 | 인증이 필요하거나 토큰이 만료되었습니다. |
| 404 | 도서를 찾을 수 없습니다. |

#### 3.3.7. 좋아요 취소

`DELETE /api/v1/books/{book_id}/like`

**입력데이터**

```text
Header: Authorization: Bearer <access_token>
Path: book_id (UUID)
```

**반환데이터 (HTTP 200)**

```json
{
    "status": "success",
    "message": "좋아요 취소 성공",
    "data": {
        "book_id": "550e8400-e29b-41d4-a716-446655440001",
        "liked": false,
        "like_count": 0
    }
}
```

**오류데이터**

| HTTP 상태코드 | message |
| --- | --- |
| 401 | 인증이 필요하거나 토큰이 만료되었습니다. |
| 404 | 도서를 찾을 수 없습니다. |

#### 3.3.8. 내 좋아요 여부

`GET /api/v1/books/{book_id}/like`

**입력데이터**

```text
Header: Authorization: Bearer <access_token>
Path: book_id (UUID)
```

**반환데이터 (HTTP 200)**

```json
{
    "status": "success",
    "message": "내 좋아요 여부 성공",
    "data": {
        "book_id": "550e8400-e29b-41d4-a716-446655440001",
        "liked": true
    }
}
```

**오류데이터**

| HTTP 상태코드 | message |
| --- | --- |
| 401 | 인증이 필요하거나 토큰이 만료되었습니다. |
| 404 | 도서를 찾을 수 없습니다. |

#### 3.3.9. 내 좋아요 목록

`GET /api/v1/users/me/likes`

**입력데이터**

```text
Header: Authorization: Bearer <access_token>
Query: page=1&size=20
```

**반환데이터 (HTTP 200)**

```json
{
    "status": "success",
    "message": "내 좋아요 목록 성공",
    "data": {
        "items": [
            {
                "id": "550e8400-e29b-41d4-a716-446655440001",
                "user_id": "550e8400-e29b-41d4-a716-446655440000",
                "title": "도서 제목",
                "author": "저자",
                "category": "소설",
                "cover_image_url": "https://example.com/cover.jpg",
                "view_count": 0,
                "like_count": 0,
                "created_at": "2026-12-04T02:00:00Z",
                "updated_at": "2026-12-04T02:00:00Z"
            }
        ],
        "page": 1,
        "size": 20,
        "total": 1
    }
}
```

**오류데이터**

| HTTP 상태코드 | message |
| --- | --- |
| 400 | 잘못된 입력값입니다. |
| 401 | 인증이 필요하거나 토큰이 만료되었습니다. |

### 3.4. 공통 오류 응답 예시

```json
{
    "status": "error",
    "message": "도서를 찾을 수 없습니다."
}
```

| HTTP 상태코드 | 설명 |
| --- | --- |
| 400 | 잘못된 입력값 |
| 401 | 인증 누락 또는 토큰 만료 |
| 404 | 존재하지 않는 도서 |
| 500 | 서버 내부 오류 (공통) |

도서 수정 및 삭제는 등록자만 가능하다. 인증된 다른 사용자의 접근에 대한 HTTP 403 처리 방식은 엑셀에 명시되어 있지 않으므로 팀 협의 후 상세 명세에 반영한다.

## 4. 백엔드 아키텍처 및 소스 코드 골격

### 4.1. 요청 처리 흐름

```mermaid
flowchart LR
    Client[Frontend] --> Controller[Controller]
    Controller --> Service[Service]
    Service --> Repository[Repository]
    Repository --> DB[(Database)]
    Config[WebConfig / CORS] -.-> Controller
```

Controller는 HTTP 요청과 응답을 담당하고, Service는 비즈니스 로직 및 트랜잭션을 관리하며, Repository는 데이터베이스 접근을 담당한다.

### 4.2. BookRepository.java

**역할:** BOOKS 테이블의 데이터 접근 계층.

**파일 경로:** `src/main/java/me/book/aivlebooks/repository/BookRepository.java`

팀원이 작성한 `main` 브랜치의 Repository 골격이다. Spring Data JPA의 `JpaRepository<Book, UUID>`를 상속하여 기본 CRUD 및 정렬, 페이지네이션 기능을 제공한다.

```java
package me.book.aivlebooks.repository;

import me.book.aivlebooks.domain.Book;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface BookRepository extends JpaRepository<Book, UUID> {

}
```

| 기본 메서드 | 설명 |
| --- | --- |
| `findAll()` | 전체 도서 조회 |
| `findAll(Pageable pageable)` | 페이지네이션 및 정렬 적용 조회 |
| `findById(UUID id)` | 도서 ID로 단건 조회 |
| `save(Book book)` | 도서 등록 및 수정 |
| `deleteById(UUID id)` | 도서 ID로 삭제 |
| `existsById(UUID id)` | 도서 존재 여부 확인 |

별도의 검색어 및 카테고리 조건 조회 메서드는 아직 작성되지 않았다. 도서 목록 API 구현 시 추가할 예정이다.

**Book 엔티티와 ERD의 차이:** 현재 `domain/Book.java`에는 `id`, `title`, `author`, `category`, `content`, `coverImageUrl`, `createdAt`, `updatedAt`이 정의되어 있다. ERD 및 API 명세에 포함된 `user_id`, `view_count`, `like_count`에 대응하는 엔티티 필드는 아직 없으므로 추후 연동이 필요하다. 날짜 필드는 현재 `LocalDateTime`이며 API 응답의 UTC 변환 방식도 구현 시 확정한다.

### 4.3. BookService.java (예정)

**역할:** 도서 관련 비즈니스 로직 처리.

- 도서 목록 및 상세 조회
- 도서 등록 시 인증된 사용자 ID 연결
- 도서 수정 및 삭제 시 등록자 권한 확인
- 존재하지 않는 도서 처리
- 좋아요 로직 통합 또는 별도 서비스 연동 (팀 협의)

```java
// TODO: BookService 소스 코드 골격 추가
```

### 4.4. BookController.java (예정)

**역할:** 도서 REST API의 요청 매핑 및 응답 반환.

- `/api/v1/books` 하위 도서 API 및 도서별 좋아요 API 매핑
- Path Variable, Query Parameter, Request Body 처리
- 공통 응답 및 HTTP 상태코드 반환
- `/api/v1/users/me/likes` 매핑은 공통 사용자 API 또는 별도 Controller와 협의

```java
// TODO: BookController 소스 코드 골격 추가
```

### 4.5. WebConfig.java (CORS)

**역할:** 프론트엔드와 백엔드 간 교차 출처 요청 허용.

**파일 경로:** `src/main/java/me/book/aivlebooks/config/WebConfig.java`

팀원이 작성한 CORS 설정을 기준으로 하며, 패키지 선언은 프로젝트 경로에 맞게 `me.book.aivlebooks.config`로 변경할 예정이다. 아래 코드는 해당 패키지 변경 예정 사항만 반영한 것이다.

```java
package me.book.aivlebooks.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {

        registry.addMapping("/**")
                .allowedOrigins("http://localhost:5173")
                .allowedMethods(
                        "GET",
                        "POST",
                        "PUT",
                        "PATCH",
                        "DELETE",
                        "OPTIONS"
                )
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
}
```

| 설정 | 값 | 설명 |
| --- | --- | --- |
| `addMapping` | `/**` | 전체 경로에 CORS 적용 |
| `allowedOrigins` | `http://localhost:5173` | 로컬 프론트엔드 Origin 허용 |
| `allowedMethods` | GET, POST, PUT, PATCH, DELETE, OPTIONS | 허용 HTTP Method |
| `allowedHeaders` | `*` | Authorization, Content-Type 등 모든 요청 헤더 허용 |
| `allowCredentials` | `true` | 자격 증명 포함 요청 허용 |
| `maxAge` | `3600` | Preflight 응답 캐시 시간(초) |

배포 환경에서는 실제 프론트엔드 Origin을 반영하고, Spring Security 사용 시 CORS 설정과 연동한다. 인증 방식에 따라 credentials 허용 필요성을 검토한다.

### 4.6. application.yml (예정)

**역할:** Spring Boot 애플리케이션 실행 환경 설정.

- 서버 포트
- 데이터베이스 연결 정보
- JPA 관련 설정 (사용 시)
- 프론트엔드 Origin 및 환경별 설정 (팀 협의)
- 민감한 설정값은 환경변수로 관리

```yaml
# TODO: 실제 application.yml 골격 추가
```

> 개발 상태: Repository와 CORS 설정은 2026-12-04 기준 GitHub `main`의 소스 코드를 참고했다. WebConfig의 패키지 변경은 예정 사항이며, API 상세 명세는 설계 기준이다. 전체 API의 구현 및 실행 테스트가 완료되었다는 의미는 아니다.
