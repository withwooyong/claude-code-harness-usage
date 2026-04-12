# Session Handoff

> Last updated: 2026-04-12 09:20 (KST)
> Branch: `main`
> Latest commit: `6a69605` - 초기 프로젝트 설정: Claude Code Harness 학습 튜토리얼 문서 작성

## Current Status

Spring Boot 백엔드에 Rate Limiting을 추가하고, 8라운드에 걸쳐 보안/코드 품질 리뷰를 수행하여 40건 이상의 이슈를 수정 완료. 최종 리뷰에서 CRITICAL/HIGH/MEDIUM/LOW 전 항목 0건으로 통과. 모든 변경사항은 아직 커밋되지 않은 상태.

## Completed This Session

| # | Task | Files |
|---|------|-------|
| 1 | Rate Limiting 구현 계획 (plan.md) | `plan.md` |
| 2 | Bucket4j + Caffeine 기반 RateLimitFilter 구현 | `RateLimitFilter.java`, `build.gradle` |
| 3 | 8라운드 코드 리뷰 및 보안 이슈 수정 (40건+) | 전체 백엔드 파일 |
| 4 | 입력값 검증 추가 (HarnessController, ToolController) | `HarnessController.java`, `ToolController.java` |
| 5 | 경로 조작 방지 + allowedTools 화이트리스트 | `ClaudeCodeService.java` |
| 6 | 크레덴셜 외부화 + H2 콘솔 보안 | `application.yml`, `application-dev.yml`, `WebConfig.java` |
| 7 | ToolDispatcher JSON 인젝션 수정 | `ToolDispatcher.java` |
| 8 | GlobalExceptionHandler 예외 핸들러 확장 | `GlobalExceptionHandler.java` |
| 9 | OpenAI 응답 null 방어 + 에이전트 루프 방어 | `ToolController.java`, `OpenAiChatService.java` |

## In Progress / Pending

| # | Task | Status | Notes |
|---|------|--------|-------|
| 1 | 전체 변경사항 커밋 | 미완료 | backend/ 전체가 untracked, 커밋 필요 |
| 2 | 단위/통합 테스트 작성 | 미착수 | contextLoads() 외 테스트 없음 |

## Key Decisions Made

- **Rate Limiting 방식**: Bucket4j Token Bucket + Caffeine 캐시 선택 (외부 인프라 불필요, 인메모리 동작)
- **프롬프트 인젝션 방어**: runPrint/runWithInput에 `--allowedTools "none"` 적용, runInDirectory는 서버 화이트리스트(Read, Grep, Glob)로 제한
- **코드 리뷰 프로세스**: CRITICAL/HIGH가 남아있으면 묻지 않고 즉시 수정, MEDIUM/LOW도 포함하여 전부 수정
- **checked exception 처리**: ClaudeCodeService/ToolController/ToolDispatcher에서 throws Exception 제거, RuntimeException으로 래핑
- **H2 콘솔 보안**: 기본 비활성, dev 프로파일에서만 활성, WebConfig에서 permitAll 제거
- **allowed-base-dir**: 시작 시 경로 존재 검증 (fail-fast), 배포 환경 설정 필수 주석 명시

## Known Issues

- `Bandwidth.simple` deprecated 경고 (Bucket4j) — `refillGreedy` 방식으로 이미 우회
- Spring Boot 4.0.5 + Spring AI 2.0.0-M4 (milestone 의존성, 프로덕션 비권장)
- `spring-boot-starter-data-jpa` 포함되었으나 Entity 클래스 미사용 (불필요한 의존성)
- WebClient.block()이 Servlet 스레드에서 호출됨 (RestClient로 전환 권장)

## Context for Next Session

- **사용자 목표**: Claude Code Harness 엔지니어링 학습. 실제 Spring Boot 프로젝트에서 CLAUDE.md 기반 하네스 설계를 실습하고 있음
- **접근 방식**: plan.md → 구현 → 코드 리뷰 루프 (CRITICAL/HIGH 0건까지 반복)
- **사용자 피드백**: 코드 리뷰에서 CRITICAL/HIGH가 남아있으면 "수정할까요?"라고 묻지 말고 바로 수정할 것. MEDIUM/LOW도 전부 수정 요청
- **남은 작업**: 전체 변경사항 커밋 필요 (backend/ 전체 untracked), 테스트 코드 보강 필요
- **프로젝트 구조**: Next.js 프론트엔드(3000) + Spring Boot 백엔드(8080)

## Files Modified This Session

```
backend/build.gradle
backend/plan.md
backend/src/main/java/com/example/harness/config/GlobalExceptionHandler.java
backend/src/main/java/com/example/harness/config/RateLimitFilter.java (NEW)
backend/src/main/java/com/example/harness/config/WebConfig.java
backend/src/main/java/com/example/harness/controller/ChatController.java
backend/src/main/java/com/example/harness/controller/HarnessController.java
backend/src/main/java/com/example/harness/controller/ToolController.java
backend/src/main/java/com/example/harness/service/ClaudeCodeService.java
backend/src/main/java/com/example/harness/service/OpenAiChatService.java
backend/src/main/java/com/example/harness/service/ToolDispatcher.java
backend/src/main/resources/application.yml
backend/src/main/resources/application-dev.yml (NEW)
backend/src/test/resources/application.yml
```
