# ChatController Rate Limiting 구현 계획

## 1. 현재 경로

| 파일 | 역할 |
|------|------|
| `src/main/java/com/example/harness/controller/ChatController.java` | `/api/chat`, `/api/chat/stream` 엔드포인트 |
| `src/main/java/com/example/harness/config/WebConfig.java` | Spring Security 설정 (현재 rate limiting 없음) |
| `src/main/java/com/example/harness/config/GlobalExceptionHandler.java` | 검증 실패 에러 응답 핸들러 |
| `build.gradle` | 의존성 관리 (현재 rate limiting 라이브러리 없음) |

## 2. 수정 범위

### 신규 파일
- `src/main/java/com/example/harness/config/RateLimitFilter.java` — Servlet Filter로 IP 기반 요청 제한

### 수정 파일
- `build.gradle` — Bucket4j 의존성 추가
- `GlobalExceptionHandler.java` — 429 Too Many Requests 응답 핸들링 추가

### 방식: Bucket4j + Servlet Filter
- **이유**: Spring Boot와 통합이 간단하고, 외부 인프라(Redis 등) 없이 인메모리로 동작
- **대상**: `/api/chat/**` 경로만 적용
- **제한**: IP당 분당 10회 (조정 가능)
- **알고리즘**: Token Bucket — 버스트 허용하면서 평균 속도 제한

### 변경하지 않는 것
- ChatController 자체 코드는 수정하지 않음
- Security 설정(WebConfig)은 수정하지 않음
- 기존 검증 로직(@Valid, @NotBlank, @Size)은 그대로 유지

## 3. 검증 계획

| 단계 | 내용 | 명령어 |
|------|------|--------|
| 1 | 빌드 성공 확인 | `./gradlew build` |
| 2 | 정상 요청 테스트 | POST `/api/chat` → 200 OK |
| 3 | 제한 초과 테스트 | 11번째 요청 → 429 응답 확인 |
| 4 | 스트리밍 경로 테스트 | POST `/api/chat/stream` → 동일 제한 적용 확인 |
| 5 | 기존 테스트 통과 | `./gradlew test` |
