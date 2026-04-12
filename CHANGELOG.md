# Changelog

All notable changes to this project are documented in this file.
Format follows [Keep a Changelog](https://keepachangelog.com/ko/1.1.0/).

## [2026-04-12] 보안/품질 리뷰 및 Rate Limiting 구현

### Added
- ChatController Rate Limiting 구현 (Bucket4j + Caffeine 캐시, IP당 분당 10회 제한)
- RateLimitFilter: /api/chat, /api/harness, /api/tools 경로 적용
- HarnessController 입력값 검증 (@Valid, @NotBlank, @Size)
- ToolController 입력값 검증 (@Valid, @NotBlank, @Size)
- GlobalExceptionHandler에 IllegalArgumentException, RuntimeException 핸들러 추가
- ClaudeCodeService workDir 경로 조작 방지 (allowedBaseDir 검증)
- ClaudeCodeService allowedTools 서버 화이트리스트 (Read, Grep, Glob)
- ClaudeCodeService 프롬프트 인젝션 방어 (--allowedTools "none")
- application-dev.yml 분리 (H2 콘솔 dev 프로파일 전용)
- harness.allowed-base-dir 설정 외부화 (@Value + fail-fast 검증)
- plan.md 구현 계획서

### Changed
- ToolDispatcher: String.format → ObjectMapper로 JSON 안전 생성
- ClaudeCodeService: ConcurrentHashMap → Caffeine 캐시 (TTL 기반 자동 만료)
- ClaudeCodeService: throws Exception → RuntimeException 래핑
- ClaudeCodeService: runWithInput stdin 별도 스레드 처리 (데드락 방지)
- ToolController: ObjectMapper 생성자 주입, WebClient timeout 30초 추가
- ToolController: OpenAI 응답 null 방어, 에이전트 루프 최대 반복 방어
- OpenAiChatService: 응답 null 방어, streamChat null chunk 필터
- WebConfig: frameOptions sameOrigin, H2 permitAll 제거, CSRF 비활성 사유 주석
- application.yml: admin/admin → 환경변수 외부화
- test application.yml: admin/admin 제거, H2 콘솔 비활성화
- build.gradle: Bucket4j, Caffeine 의존성 추가, Spring milestone 리포지토리 추가

### Fixed
- RateLimitFilter OPTIONS preflight 토큰 소비 문제
- RateLimitFilter 경로 매칭 오탐 (/api/chatbot 등 제외)
- 프로세스 exit code 미검증 문제
- stdinWriter 스레드 타임아웃 후 미정리 문제
