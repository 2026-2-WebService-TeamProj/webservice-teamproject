# Team 08 — travelog (여행 후기 블로그)

여행 후기를 작성하고, 지역별로 다른 사람의 후기를 모아 보는 웹서비스입니다.

## URL

- Frontend (Vercel): https://travelog-team08.vercel.app
  - 13주차에는 Backend 연동 전이라 Mock 데이터로 동작합니다.
- Backend: 로컬 실행 후 Swagger UI(http://localhost:8080/swagger-ui.html)에서 테스트 (Render 배포는 15주차 예정)

## 폴더 구조

```
.
├── frontend/   # React + Vite (Conduit 오픈소스 기반, Vercel 배포)
├── backend/    # Spring Boot + JPA + MariaDB
├── docs/       # ERD, 시스템 구성도, REST API 명세
└── results/    # Swagger 테스트 및 화면 캡처
```

## 기술 스택

| 영역 | 기술 |
| --- | --- |
| Frontend | React 17, Vite, React Query, MirageJS(Mock) — [Conduit(RealWorld)](https://github.com/devopsbyte-internal/fe-conduit-react-vite-web) 기반 |
| Backend | Spring Boot 4, Spring Data JPA, Validation, springdoc-openapi(Swagger) |
| DB | MariaDB |

## Frontend 실행 방법

```bash
cd frontend
npm install
npm run dev
```

## Backend 실행 방법

1. MariaDB에 DB 생성

   ```sql
   CREATE DATABASE travel_blog CHARACTER SET utf8mb4;
   ```

2. DB 계정을 환경변수로 설정 (비밀번호는 저장소에 올리지 않습니다)

   ```bash
   export DB_USERNAME=root
   export DB_PASSWORD=비밀번호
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
| 진희원 | 후기 조회·수정·삭제 API, Article Entity·Repository, Spring Boot 초기 세팅, React 세팅·후기 상세 화면, Vercel 배포, ERD·구성도 |
| 류다은 | GitHub Organization, User API, 공통 예외 처리, 후기 작성·목록·검색 API, 홈 화면 |
