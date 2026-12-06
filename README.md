# 달려라 맛차! (Matcha)

푸드트럭 사업자와 이용자를 연결하는 홍보·예약 및 지역 행사 정보 제공 웹서비스입니다.

## 프로젝트 개요

- 개발 기간: 2024.07 ~ 2024.09
- 개발 인원: 3명 (팀 짜조)
- 교육기관: 우리인재개발원
- 담당: 이보라 — 서기, 행사·자유게시판, 이미지 관리, 메인 페이지 및 외부 API 연동

본 저장소는 교육과정에서 개발한 팀 프로젝트의 기존 소스코드를 포트폴리오 목적으로 이전한 것입니다. 팀 전체의 구현을 포함하며 아래 개인 담당 업무와 구분합니다. 기존 Git 이력은 이전하지 않았으며 인증 정보 및 일부 개인정보성 예시를 제거했습니다.

## 기술 환경

| 영역 | 기술 |
|---|---|
| Backend | Java 17, Spring Boot 3.3.2, Spring Data JPA, QueryDSL 5.0.0 |
| 인증 | Spring Security, OAuth2 |
| Database | MariaDB |
| Frontend | Thymeleaf, HTML, CSS, JavaScript, jQuery, Ajax, Bootstrap |
| 외부 연동 | 공공데이터 API, Kakao Maps, Geolocation, SMTP |
| Build / 협업 | Gradle 8.8, Git/GitHub, Notion |

## 팀 전체 주요 기능

- 푸드트럭 홍보 게시판 및 예약 요청 관리
- 지역 행사 게시판, 자유게시판 및 댓글
- 회원 관리, 로그인 및 소셜 로그인
- 이미지 업로드 및 썸네일 관리
- 푸드트럭 허가구역 지도 및 메인 페이지 게시글 목록

## 개인 담당 업무

### 행사·자유게시판

- Controller, Service, Repository, Entity, DTO 계층별 구현
- 게시글 CRUD, 카테고리, 조회수, QueryDSL 동적 검색 및 페이징
- 작성자 및 권한에 따른 화면 제어, 관리자 공지 작성 제한
- 팀원이 구현한 댓글 기능을 자유게시판에 연동하고 권한 및 입력값 검증 개선
- 이미지 등록·수정·삭제, 썸네일 및 업로드 개수 제한

### 메인 페이지와 외부 API

- Ajax 기반 홍보·행사 목록 및 페이지 이동
- 공공데이터 푸드트럭 허가구역 조회 결과를 Kakao Maps 마커, 정보창, 클러스터로 표시
- Geolocation 기반 현재 위치 반영
- Thymeleaf 공통 Header, Footer 및 레이아웃 구성

### 문제 해결 및 협업

- 댓글 StackOverflow 오류, 썸네일 설정 오류, 메인 페이지 페이징 오류 수정 경험
- 공통 이미지 엔티티 사용 시 담당 기능별 Repository 및 Service 명칭 구분
- 요구사항, ERD, API 명세, 목업 및 스토리보드 제작 참여
- 서기로서 회의록 및 팀원별 진행 상황 기록

## 구조

```text
src/main/java/com/example/matcha/
  config/       환경 및 보안 설정
  controller/   요청 처리
  service/      업무 로직
  repository/   데이터 접근 및 검색
  entity/       영속 엔티티
  dto/          데이터 전달 객체
src/main/resources/
  templates/    Thymeleaf 화면
  static/       CSS, JavaScript, 이미지
  application.properties
src/test/       기존 테스트 코드
```

## 로컬 실행 준비

1. JDK 17 및 MariaDB를 설치하고 `matcha` 데이터베이스와 전용 계정을 준비합니다. 기존 설정은 Hibernate `ddl-auto=update`이므로 운영 DB가 아닌 별도 개발 DB를 사용합니다.
2. `.env.example`을 참고하여 IDE 실행 설정 또는 운영체제 환경변수에 값을 등록합니다. Spring Boot는 `.env` 파일을 자동으로 읽지 않습니다.
3. Google, Naver, Kakao OAuth2 클라이언트 및 SMTP 인증 정보를 준비합니다. OAuth2 리다이렉트 URI는 application.properties의 설정과 공급자 콘솔을 일치시킵니다.
4. Kakao Maps JavaScript 키와 공공데이터 API의 디코딩된 서비스 키를 설정합니다. 지도 키는 허용 도메인을 제한하고, 공공데이터 키는 기존 브라우저 직접 호출 구조상 사용자에게 노출되므로 공개 배포 시 서버 프록시 방식으로 개선해야 합니다.
5. 이미지 저장 경로는 기본 `./uploads`이며 변경 시 IMAGE_LOCATION과 UPLOAD_RESOURCE_PATH를 함께 설정합니다.

```bash
./gradlew bootRun
```

Windows에서는 `gradlew.bat bootRun`을 사용합니다. 기본 접속 주소는 http://localhost:8090 입니다.

## 공개용 정리 및 제한 사항

- DB, SMTP, OAuth2, 지도 및 공공데이터 인증 정보 외부화
- 기존 Git 이력, IDE 설정, 빌드 산출물 제외
- 원본 회의록 및 발표 자료는 포함하지 않음
- 기존 기능 보존을 우선했으며 설정 변경 후 컴파일 및 실제 외부 API 연동은 검증하지 못했습니다.
- 당시 개선 과제로 남았던 지도 데이터 조회 성능, 입력값 검증, 반복 이미지 수정 및 미리보기 기능은 완료 성과로 기재하지 않습니다.
- 교육용 프로젝트로 운영 환경의 보안 및 안정성을 보장하지 않습니다. 기존 인증 정보는 폐기 또는 재발급하고, 실제 서비스 배포 전 별도의 보안 검토가 필요합니다.
- 기존 이미지 등 외부 리소스의 이용 조건은 별도로 확인해야 합니다. 별도의 오픈소스 라이선스를 부여하지 않았습니다.
