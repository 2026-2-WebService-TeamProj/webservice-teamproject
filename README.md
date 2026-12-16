# Team 08 — travelog (여행 후기 블로그)

여행 후기를 **지역**과 **관광지(한국관광공사 TourAPI)** 정보에 연결해 기록하고, 지역·키워드로 검색하며, 마음에 드는 후기를 북마크로 모아 보는 웹서비스입니다.

## 배포 URL

| 구분 | URL |
| --- | --- |
| Frontend (Vercel) | https://travelog-team08.vercel.app |
| Backend API (Render) | https://travelog-team08-api.onrender.com |
| Swagger UI | https://travelog-team08-api.onrender.com/swagger-ui.html |

> Render 무료 플랜 특성상 오래 요청이 없으면 첫 응답에 1~2분이 걸릴 수 있습니다. (UptimeRobot으로 주기적으로 깨워 두고 있습니다.)

## 주요 기능

| 구분 | 기능 | 내용 |
| --- | --- | --- |
| MVP | 회원가입·로그인 | BCrypt 비밀번호 저장, Spring Security + JWT(24시간) 인증 |
| MVP | 후기 CRUD | 제목·본문·지역(+관광지) 작성/조회/수정/삭제, 작성자만 수정·삭제(401/403) |
| MVP | 검색 | 지역, 제목 키워드, 지역+키워드 검색 (JPA Query Method, 최신순) |
| MVP | 파일 업로드·다운로드 | 후기당 여러 장 이미지(jpg·png·gif·webp, 5MB), 원본 파일명(한글) 다운로드 |
| 확장 ① | TourAPI 연동 | 관광지 검색 → 후기에 연결 → 상세 화면에 관광지 정보 표시 |
| 확장 ② | 북마크 | 북마크 추가/해제·개수, 프로필의 "북마크한 글" 목록 |

## 시스템 구성

```
React (Vite, Conduit 기반) ── Vercel
        │  REST API (JSON, JWT Bearer)
        ▼
Spring Boot REST API (Docker) ── Render ──▶ 한국관광공사 TourAPI
        │  JPA
        ▼
MariaDB (학교 DB 서버)
```

- ERD: `users` 1:N `articles`, `articles` 1:N `article_images`, `users` N:M `articles` (`bookmarks` 연결 테이블)
- 설계 자료와 API 명세는 [`docs/`](docs/), Swagger 테스트 캡처는 [`results/`](results/)에 있습니다.

## 폴더 구조

```
.
├── frontend/   # React + Vite (Conduit 오픈소스 기반, Vercel 배포)
├── backend/    # Spring Boot + JPA + Spring Security + MariaDB (Docker, Render 배포)
├── docs/       # ERD, 시스템 구성도, REST API 명세
└── results/    # Swagger 테스트 및 화면 캡처
```

## 기술 스택

| 영역 | 기술 |
| --- | --- |
| Frontend | React 17, Vite, React Query, valtio, axios — RealWorld(Conduit) 기반 (MIT) |
| Backend | Spring Boot 4, Spring Data JPA, Validation, Spring Security(OAuth2 Resource Server, JWT), springdoc-openapi |
| DB | MariaDB 10.1 (학교 서버, `LegacyMariaDBDialect` 적용) |
| 외부 API | 한국관광공사 TourAPI 4.0 (공공데이터포털 KorService2) |
| 배포 | Vercel(Frontend), Render + Docker(Backend), UptimeRobot |

## 로컬 실행 방법

### Frontend

```bash
cd frontend
npm install
npm run dev
```

로컬 실행 시 `http://localhost:8080` 백엔드를 호출합니다. (`VITE_API_URL`로 변경 가능)

### Backend

1. MariaDB에 DB 생성

   ```sql
   CREATE DATABASE travel_blog CHARACTER SET utf8mb4;
   ```

2. 환경변수 설정 (비밀번호·키는 저장소에 올리지 않습니다)

   ```bash
   export DB_URL=jdbc:mariadb://localhost:3306/travel_blog
   export DB_USERNAME=root
   export DB_PASSWORD=비밀번호
   export JWT_SECRET=32자_이상의_임의_문자열
   export TOUR_API_SERVICE_KEY=공공데이터포털_서비스키
   ```

3. IntelliJ에서 `backend/` 폴더를 Gradle 프로젝트로 열고 `TravelApplication` 실행
4. Swagger UI: http://localhost:8080/swagger-ui.html

## 협업 규칙

- 브랜치: `main` (배포) ← `develop` (통합) ← `feature/*` (기능 개발)
- 각자 Organization 저장소를 Fork → `feature/*` 브랜치에서 작업 → Organization의 `develop`으로 PR → 상대방 리뷰 후 Merge
- 커밋 메시지: `type: 작업 내용` (feat, fix, docs, refactor, test, chore)

## 팀원

| 이름 | 담당 |
| --- | --- |
| 진희원 | 프로젝트 기획, Article Entity·Repository·DTO, 후기 조회·수정·삭제 API, 이미지 업로드·다운로드 API, 북마크 API·UI, React 세팅·후기 상세/편집 화면, Docker·Render·Vercel 배포, MariaDB 10.1 호환 수정, ERD·구성도 |
| 류다은 | GitHub Organization, User API·회원가입, 공통 예외 처리, 후기 작성·목록·검색 API, Spring Security + JWT 로그인, TourAPI 연동, 홈·로그인 화면, UI 개선 |
