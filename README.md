# Claude Code Harness 학습 프로젝트

Claude Code의 Harness 엔지니어링을 실습하기 위한 프로젝트입니다.

CLAUDE.md 기반 작업 계약서, Hooks, Settings를 활용하여 AI 에이전트의 행동을 제어하는 방법을 학습합니다.

## 기술 스택

| 구분 | 기술 |
|------|------|
| Backend | Spring Boot 4.0, Java 21, Gradle |
| Frontend | Next.js 15, React 19, TypeScript |
| Database | H2 (인메모리) |
| AI | OpenAI GPT-4o-mini, Claude CLI |

## 프로젝트 구조

```
claude-code-harness-usage/
├── backend/                 # Spring Boot API 서버
│   ├── CLAUDE.md            # 백엔드 작업 계약서
│   ├── src/main/java/       # 소스 코드
│   └── src/test/java/       # 테스트 (19건)
├── frontend/                # Next.js 프론트엔드
│   └── CLAUDE.md            # 프론트엔드 작업 계약서
├── harness-scripts/         # Claude CLI 하네스 스크립트
└── CLAUDE_CODE_HARNESS_TUTORIAL.md  # 학습 튜토리얼
```

## 실행 방법

### Backend (포트 8080)

```bash
cd backend
./gradlew bootRun
```

### Frontend (포트 3000)

```bash
cd frontend
npm install
npm run dev
```

### 환경 변수

```bash
export OPENAI_API_KEY=your-key
export SPRING_SECURITY_USER=admin
export SPRING_SECURITY_PASSWORD=your-password
export HARNESS_ALLOWED_BASE_DIR=/path/to/workspace
```

## 주요 기능

- **/api/chat** — OpenAI 기반 채팅 (스트리밍 지원)
- **/api/harness** — Claude CLI 하네스 실행 (run, review, analyze)
- **/api/tools** — OpenAI Tool Use 에이전트 루프

## 보안

- Rate Limiting: IP당 분당 10회 (Bucket4j + Caffeine)
- 입력값 검증: 모든 엔드포인트에 @Valid 적용
- 경로 조작 방지: allowedBaseDir 화이트리스트
- 프롬프트 인젝션 방어: --allowedTools 제한
- 크레덴셜 외부화: 환경변수로 관리
