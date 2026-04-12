# /ted-run 스킬 가이드

> 작업계획서 기반 구현 → 코드리뷰 → 빌드검증 → 핸드오프/커밋/푸시 자동 파이프라인

## 기능 요약

`/ted-run`은 하나의 명령으로 아래 4단계를 자동으로 실행하는 커스텀 스킬입니다.
각 단계를 통과하지 못하면 자동으로 수정 후 재검증합니다.

```
Step 1: 구현       작업계획서를 읽고 코드 구현 (병렬 가능)
    ↓
Step 2: 코드 리뷰   CRITICAL/HIGH 0건까지 자동 수정 루프
    ↓
Step 3: 빌드 검증   컴파일 + 실행 검증
    ↓
Step 4: 배포       핸드오프 문서 → 커밋 → 푸시
```

## 사용법

### 기본 실행

```
/ted-run
```
현재 프로젝트의 작업계획서를 찾아서 전체 파이프라인을 실행합니다.

### 작업계획서 지정

```
/ted-run docs/plans/JIRA-123_결제API추가.md
```
특정 작업계획서를 지정하여 파이프라인을 실행합니다.

### 특정 단계부터 재개

```
/ted-run --from review    # Step 2 코드 리뷰부터
/ted-run --from build     # Step 3 빌드 검증부터
/ted-run --from commit    # Step 4 커밋/푸시부터
```
이전 단계가 이미 완료된 상태에서 특정 단계부터 이어서 실행합니다.

## 각 단계 상세

### Step 1: 구현

작업계획서(md)를 읽고 코드를 구현합니다.

**단일 작업인 경우:** Claude가 직접 구현

**복잡한 작업인 경우:** 분야별 전문가 에이전트를 병렬로 실행

| 프로젝트 | 전문가 에이전트 |
|----------|----------------|
| Java/Spring Boot | java-reviewer |
| Kotlin/Spring Boot | kotlin-reviewer |
| TypeScript/React | typescript-reviewer |
| Python | python-reviewer |
| Go | go-reviewer |
| Rust | rust-reviewer |

### Step 2: 코드 리뷰

구현 완료 후 자동으로 코드 리뷰를 실행합니다.

| 심각도 | 조치 |
|--------|------|
| CRITICAL | 즉시 수정 → 재리뷰 |
| HIGH | 즉시 수정 → 재리뷰 |
| MEDIUM | 수정 후 진행 |
| LOW | 기록만 하고 진행 |

**CRITICAL/HIGH가 0건이 될 때까지 수정 → 재리뷰를 반복합니다.**

### Step 3: 빌드 + 실행 검증

2단계로 구성됩니다.

**3-1. 컴파일 빌드**

| 프로젝트 | 명령어 |
|----------|--------|
| Java/Gradle | `./gradlew compileJava` |
| Kotlin/Gradle | `./gradlew compileKotlin` |
| TypeScript | `npx tsc --noEmit` |
| Go | `go build ./...` |

**3-2. 실행 검증**

컴파일은 되지만 실행 시 발생하는 오류를 확인합니다:
- Bean 생성 실패, 설정 누락, DB 연결 오류 등
- 빌드 오류 발생 시 언어별 전문 에이전트가 자동 수정

### Step 4: 핸드오프 / 커밋 / 푸시

1. HANDOFF.md 업데이트
2. 변경 파일 스테이징 (민감 파일 제외)
3. 한글 커밋 메시지 작성
4. 사용자 확인 후 푸시

## 실제 사용 예시

### 예시 1: 단순 기능 추가

```
# 작업계획서 작성 후
/ted-run docs/plans/JIRA-100_사용자목록API.md
```

결과:
```
## Pipeline 진행 현황

| Step | 상태 | 비고 |
|------|------|------|
| 1. 구현 | ✅ 완료 | UserController, UserService 생성 |
| 2. 코드 리뷰 | ✅ 완료 | 2라운드, CRITICAL 0 HIGH 0 |
| 3. 빌드 검증 | ✅ 완료 | ./gradlew build 성공, 테스트 12건 통과 |
| 4. 커밋/푸시 | ⬜ 대기 | 커밋/푸시 진행할까요? |
```

### 예시 2: 복잡한 기능 (프론트+백엔드)

```
/ted-run docs/plans/JIRA-200_결제시스템.md
```

Step 1에서 자동으로 병렬 실행:
```
├─ Backend 에이전트: PaymentController, PaymentService 구현
├─ Frontend 에이전트: PaymentPage, API 연동 구현
└─ 완료 후 통합 → Step 2로 진행
```

### 예시 3: 코드 리뷰에서 이슈 발견

```
/ted-run docs/plans/JIRA-300_인증토큰.md
```

Step 2에서 자동 수정 루프:
```
1차 리뷰: CRITICAL 1건 (하드코딩된 시크릿) → 자동 수정
2차 리뷰: HIGH 2건 (입력값 미검증, XSS) → 자동 수정
3차 리뷰: CRITICAL 0, HIGH 0 → Step 3으로 진행
```

### 예시 4: 빌드 실패 후 자동 복구

```
/ted-run docs/plans/JIRA-400_캐시적용.md
```

Step 3에서:
```
./gradlew compileJava → 실패 (import 누락)
→ java-build-resolver 에이전트가 자동 수정
→ 재빌드 → 성공 → Step 4로 진행
```

### 예시 5: 중간부터 재개

코드 리뷰까지 끝났는데 빌드에서 문제가 생겨서 수동으로 수정한 경우:

```
/ted-run --from build
```

Step 3(빌드 검증)부터 다시 시작합니다.

## 작업계획서 작성 팁

`/ted-run`이 잘 동작하려면 작업계획서가 명확해야 합니다.

**좋은 작업계획서:**
```markdown
## 수정 범위
### Backend
- src/main/java/.../PaymentController.java: POST /api/payments 엔드포인트 추가
- src/main/java/.../PaymentService.java: 결제 처리 로직 구현

## 테스트 계획
- PaymentController 단위 테스트 3건
- 결제 성공/실패/중복 시나리오

## 검증 기준
- ./gradlew build 성공
- 테스트 전체 통과
```

**나쁜 작업계획서:**
```markdown
결제 기능 만들어주세요.
```

수정 범위, 테스트 계획, 검증 기준이 구체적일수록 파이프라인 결과가 좋아집니다.

## AI_개발_파이프라인_가이드.md와의 관계

`AI_개발_파이프라인_가이드.md`에서 설명한 **"방법 B: 커스텀 스킬로 자동화"**가 바로 `/ted-run`입니다.

```
가이드 문서의 파이프라인 설계  →  /ted-run이 실제 구현체
```

| 가이드 문서 | ted-run |
|------------|---------|
| 작업계획서 템플릿 | Step 1에서 읽는 입력 |
| 품질 게이트 4단계 | Step 2~3의 자동 검증 루프 |
| 핸드오프 문서 | Step 4에서 자동 생성 |
| CLAUDE.md 작업 규칙 | ted-run이 자동으로 따름 |
