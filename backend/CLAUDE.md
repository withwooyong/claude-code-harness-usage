# 프로젝트 작업 계약서

## 명령
- dev: `./gradlew bootRun`
- test: `./gradlew test`
- build: `./gradlew build`

## 경계
- api: `src/main/java/com/example/harness/controller/`
- service: `src/main/java/com/example/harness/service/`
- config: `src/main/java/com/example/harness/config/`

## 안전 규칙
- .env 파일은 절대 읽거나 수정하지 마세요
- application.yml의 api-key 값을 로그에 출력하지 마세요
- 파일을 삭제하기 전에 반드시 확인을 요청하세요

## 코드 스타일
- 한국어 주석 사용
- Java record 타입을 DTO로 활용
- 서비스 클래스는 생성자 주입만 사용

## 검증
- 코드 수정 후 반드시 `./gradlew build` 실행
- 테스트가 깨지면 수정 전으로 되돌리기
