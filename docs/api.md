# REST API 명세

Base URL: `http://localhost:8080` · Swagger UI: `/swagger-ui.html`

## Endpoint

| Method | Endpoint | 설명 | Request | Response | Status |
| --- | --- | --- | --- | --- | --- |
| POST | `/api/users` | 회원 생성 | UserCreateRequest | UserResponse | 201 / 400 |
| POST | `/api/articles` | 후기 작성 | ArticleCreateRequest | ArticleResponse | 201 / 400 / 404 |
| GET | `/api/articles?region=&keyword=` | 목록·검색 (조건 없으면 전체, 최신순) | — | List<ArticleResponse> | 200 |
| GET | `/api/articles/{id}` | 후기 상세 | — | ArticleResponse | 200 / 404 |
| PUT | `/api/articles/{id}` | 후기 수정 | ArticleUpdateRequest | ArticleResponse | 200 / 400 / 404 |
| DELETE | `/api/articles/{id}` | 후기 삭제 | — | 없음 | 204 / 404 |

> `GET /api/users/{id}/articles`(사용자가 쓴 글)는 Query Method만 만들어 두었고 14주차에 구현 예정입니다.

## DTO

| DTO | 필드 | 검증 |
| --- | --- | --- |
| UserCreateRequest | email, nickname | email `@NotBlank @Email`, nickname `@NotBlank @Size(max=20)` |
| ArticleCreateRequest | title, body, region, userId, placeId | title·body·region은 UpdateRequest와 같음, userId `@NotNull @Positive`, placeId `@Size(max=30)` |
| ArticleUpdateRequest | title, body, region | 모두 `@NotBlank`, title `@Size(max=100)`, region `@Size(max=30)` |
| UserResponse | id, email, nickname, createdAt | |
| ArticleResponse | id, title, body, region, placeId, authorId, authorNickname, createdAt, updatedAt | |

## 오류 응답

모든 오류는 `ErrorResponse { status, message }` 형식으로 반환합니다.

| 상황 | Status |
| --- | --- |
| 입력값 검증 실패 | 400 |
| 없는 게시글·사용자 | 404 |
| 그 외 서버 오류 | 500 |
