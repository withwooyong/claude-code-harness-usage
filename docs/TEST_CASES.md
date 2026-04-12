# Phase 3 테스트 케이스

## 모드 1: 프롬프트

| # | 입력 | 확인 포인트 |
|---|------|----------|
| 1 | `Java 17의 주요 기능 3가지를 알려줘` | Claude Code가 응답하는지 |
| 2 | `현재 디렉토리에 어떤 파일이 있는지 확인해줘` | 도구(Glob/Bash) 사용 여부 |
| 3 | `1부터 10까지 합을 구하는 Python 코드를 작성해줘` | 코드 블록 포함 응답 |

## 모드 2: 코드 리뷰

| # | 코드 입력 | 프롬프트 | 확인 포인트 |
|---|---------|---------|----------|
| 4 | `public class UserService { public User findUser(String id) { return null; } }` | `이 코드를 리뷰해줘` | null 반환 문제 지적 |
| 5 | `String password = "admin123"; if(input.equals(password)) { return true; }` | `보안 이슈를 찾아줘` | 하드코딩 비밀번호 지적 |

## 모드 3: 프로젝트 분석

| # | 디렉토리 경로 | 프롬프트 | 확인 포인트 |
|---|-----------|---------|----------|
| 6 | `/Users/heowooyong/cursor/learning/claude-code-harness-usage/backend` | `이 프로젝트를 분석해줘` | 파일 구조, 기술 스택 분석 |
| 7 | `/Users/heowooyong/cursor/learning/claude-code-harness-usage/frontend` | `코드 품질을 분석해줘` | Next.js 프로젝트 분석 |
