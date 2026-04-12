# Claude Code Harness 프로그래밍 학습 프로젝트

## 목차

1. [개요 - Claude Code Harness란?](#1-개요)
2. [학습 요구사항 도출](#2-학습-요구사항-도출)
3. [프로젝트 구조](#3-프로젝트-구조)
4. [Phase 1 - 기초: LLM API 연동 (OpenAI)](#4-phase-1---기초-llm-api-연동-openai)
5. [Phase 2 - 중급: Tool Use & Agentic Loop (OpenAI)](#5-phase-2---중급-tool-use--agentic-loop-openai)
6. [Phase 3 - 핵심: Claude Code CLI Harness](#6-phase-3---핵심-claude-code-cli-harness)
7. [Phase 4 - 실전: 하네스 설계 실습](#7-phase-4---실전-하네스-설계-실습)
8. [프로젝트 진행 방법](#8-프로젝트-진행-방법)

---

## 1. 개요

### Claude Code Harness란?

**"Harness"** 는 Claude Code를 **프로그래밍적으로 제어**하는 아키텍처 패턴입니다.

일반적으로 Claude Code는 터미널에서 대화형으로 사용하지만, Harness를 구축하면:
- CI/CD 파이프라인에서 자동 코드 리뷰
- 웹 애플리케이션에서 AI 코딩 어시스턴트
- 자동화된 테스트 생성 및 버그 수정
- 평가(Evaluation) 시스템

등을 구현할 수 있습니다.

### 인증 방식 차이

| 방식 | 인증 | 비용 |
|------|------|------|
| **Claude API** (직접 호출) | Anthropic API 키 필요 | API 사용량 과금 |
| **Claude Code CLI** (`claude -p`) | Max 구독으로 사용 가능 | 구독료에 포함 |
| **Claude Agent SDK** | Max 구독으로 사용 가능 | 구독료에 포함 |

> **이 프로젝트에서는 Claude Max 구독만으로 harness 프로그래밍을 학습합니다.**
> LLM API 기초 개념은 OpenAI API(키 보유)로 실습하고,
> 핵심인 harness 부분은 Claude Code CLI/Agent SDK로 진행합니다.

### Claude Code를 사용하는 3가지 방식

| 방식 | 용도 | 상호작용 |
|------|------|----------|
| **대화형 CLI** (`claude`) | 일상적인 개발 | 사람이 직접 조작 |
| **Print 모드** (`claude -p`) | 스크립트, CI/CD | 헤드리스, 일회성 |
| **Agent SDK** (Python/TypeScript) | 프로덕션 앱, 복잡한 자동화 | 완전 프로그래밍 |

### 이 프로젝트에서 배울 것

```
[Phase 1-2: LLM API 기초 (OpenAI)]
[사용자] → [Next.js] → [Spring Boot] → [OpenAI API]
              ↑              ↑               ↑
          채팅 UI      Tool Use 관리    GPT 응답 생성

[Phase 3-4: Claude Code Harness (핵심)]
[사용자] → [Next.js] → [Spring Boot] → [claude -p / Agent SDK]
              ↑              ↑               ↑
         결과 표시     프로세스 관리    Claude Code 실행
                                        (Max 구독)
```

---

## 2. 학습 요구사항 도출

### 2.1 학습 목표

| 단계 | 목표 | 핵심 개념 | 사용 API |
|------|------|-----------|----------|
| Phase 1 | LLM API 기본 연동 | Messages API, 스트리밍, SSE | **OpenAI** |
| Phase 2 | Tool Use & Agentic Loop | Function Calling, 도구 실행 루프 | **OpenAI** |
| Phase 3 | Claude Code CLI Harness | `claude -p`, 파이프, JSON 출력, 자동화 | **Claude Code** |
| Phase 4 | 하네스 설계 실습 | CLAUDE.md, settings.json, hooks, 권한, 평가 | **Claude Code** |

### 2.2 프로젝트 아키텍처

```
┌─────────────────────────────────────────────────────────────┐
│                    사용자 (브라우저)                           │
└──────────────────────┬──────────────────────────────────────┘
                       │
┌──────────────────────▼──────────────────────────────────────┐
│              Frontend (Next.js 14+ / App Router)            │
│                                                             │
│  ┌─────────┐  ┌─────────┐  ┌──────────┐  ┌──────────────┐  │
│  │ /chat   │  │ /tools  │  │ /harness │  │ /agent-sdk   │  │
│  │ Phase 1 │  │ Phase 2 │  │ Phase 3  │  │ Phase 4      │  │
│  └────┬────┘  └────┬────┘  └────┬─────┘  └──────┬───────┘  │
│       │            │            │               │           │
│  API Routes (Next.js Server-Side)                           │
│  ┌─────────────────────────────────────────────────────┐    │
│  │  /api/chat/stream  /api/tools  /api/harness  /api/… │    │
│  └──────────────────────┬──────────────────────────────┘    │
└─────────────────────────┼───────────────────────────────────┘
                          │ HTTP (REST + SSE)
┌─────────────────────────▼───────────────────────────────────┐
│              Backend (Spring Boot 3.x / Java 17+)           │
│              빌드: Gradle (Groovy DSL)                       │
│                                                             │
│  ┌───────────────────────────────────────────────────────┐  │
│  │ Controller Layer                                      │  │
│  │  ChatController ─ ToolController ─ HarnessController  │  │
│  └──────────────────────┬────────────────────────────────┘  │
│  ┌──────────────────────▼────────────────────────────────┐  │
│  │ Service Layer                                         │  │
│  │  OpenAiChatService   ToolDispatcher   ClaudeCodeSvc   │  │
│  └───┬──────────────────────┬────────────────┬───────────┘  │
└──────┼──────────────────────┼────────────────┼──────────────┘
       │                      │                │
       ▼                      ▼                ▼
┌──────────────┐  ┌───────────────┐  ┌─────────────────────┐
│  OpenAI API  │  │ Tool 실행기    │  │ Claude Code CLI     │
│  (Phase 1-2) │  │ (Phase 2)     │  │ claude -p (Phase 3) │
│  gpt-4o-mini │  │ 날씨,계산,검색 │  │ Agent SDK (Phase 4) │
└──────────────┘  └───────────────┘  └─────────────────────┘
```

### 2.3 기술 스택

**프론트엔드**

| 기술 | 버전 | 용도 |
|------|------|------|
| Next.js | 14+ | App Router, API Routes |
| TypeScript | 5.x | 타입 안전성 |
| Tailwind CSS | 3.x | UI 스타일링 |
| SSE Client | - | 스트리밍 응답 수신 |

**백엔드**

| 기술 | 버전 | 용도 |
|------|------|------|
| Java | 21 | 언어 |
| Spring Boot | 4.0.5 | 웹 프레임워크 |
| **Gradle (Groovy DSL)** | 8.x | **빌드 도구** |
| Spring AI | 2.0.0-M4 | OpenAI 통합 (Phase 1-2) |
| Spring WebFlux | - | SSE 스트리밍 |
| ProcessBuilder | - | Claude Code CLI 호출 (Phase 3) |

**인프라 / 도구**

| 기술 | 용도 |
|------|------|
| OpenAI API (gpt-4o-mini) | Phase 1-2 LLM 호출 |
| Claude Code CLI (`claude -p`) | Phase 3 harness |
| Claude Agent SDK (Python) | Phase 4 평가 시스템 |
| Git | 버전 관리 |

### 2.4 사전 준비사항

- [x] Node.js 18+ 설치 (v22.17.0)
- [x] Java 21+ 설치 (OpenJDK 25)
- [x] OpenAI API 키 설정 (`.env` 파일)
- [x] Claude Code CLI 설치
- [x] Claude Max 구독 활성화
- [x] `claude -p "hello"` 동작 확인

---

## 3. 프로젝트 구조

```
claude-code-harness-usage/
├── frontend/                          # Next.js 프론트엔드
│   ├── app/
│   │   ├── page.tsx                       # 메인 페이지 (네비게이션)
│   │   ├── chat/page.tsx                  # Phase 1: 기본 채팅 UI
│   │   ├── tools/page.tsx                 # Phase 2: Tool Use 데모 UI
│   │   ├── harness/page.tsx               # Phase 3: Claude Code Harness UI
│   │   ├── agent-sdk/page.tsx             # Phase 4: Agent SDK UI
│   │   ├── api/
│   │   │   ├── chat/route.ts              # Phase 1: OpenAI 채팅 API
│   │   │   ├── chat/stream/route.ts       # Phase 1: 스트리밍 API
│   │   │   ├── tools/route.ts             # Phase 2: Tool Use API
│   │   │   ├── harness/route.ts           # Phase 3: Claude Code 실행 API
│   │   │   └── agent-sdk/route.ts         # Phase 4: Agent SDK API
│   │   └── layout.tsx
│   ├── components/
│   │   ├── ChatMessage.tsx
│   │   ├── ToolCallViewer.tsx
│   │   └── HarnessStepViewer.tsx
│   ├── .env.local
│   └── package.json
│
├── backend/                           # Spring Boot 백엔드
│   ├── src/main/java/com/example/harness/
│   │   ├── HarnessApplication.java
│   │   ├── controller/
│   │   │   ├── ChatController.java        # Phase 1: OpenAI 채팅
│   │   │   ├── ToolController.java        # Phase 2: Tool Use
│   │   │   ├── HarnessController.java     # Phase 3: Claude Code CLI
│   │   │   └── AgentSdkController.java    # Phase 4: Agent SDK
│   │   ├── service/
│   │   │   ├── OpenAiChatService.java     # Phase 1-2: OpenAI 서비스
│   │   │   ├── ToolDispatcher.java        # Phase 2: Tool 실행기
│   │   │   ├── ClaudeCodeService.java     # Phase 3: CLI 실행 서비스
│   │   │   └── AgentSdkService.java       # Phase 4: Agent SDK 연동
│   │   └── config/
│   │       └── AppConfig.java
│   ├── src/main/resources/
│   │   └── application.yml
│   ├── build.gradle
│   └── settings.gradle
│
├── harness-scripts/                   # Phase 3-4: 자동화 스크립트
│   ├── 01-basic-print.sh                 # claude -p 기본
│   ├── 02-pipe-input.sh                  # 파이프 입력
│   ├── 03-json-output.sh                 # JSON 출력
│   ├── 04-code-review.sh                 # 코드 리뷰 자동화
│   ├── 05-test-generator.sh              # 테스트 생성
│   └── evaluation/
│       ├── eval-runner.py                # 평가 시스템
│       └── test-cases.json               # 테스트 케이스
│
└── CLAUDE_CODE_HARNESS_TUTORIAL.md
```

---

## 4. Phase 1 - 기초: LLM API 연동 (OpenAI)

### 학습 목표
- LLM API 호출 패턴 이해 (요청 → 응답)
- 스트리밍(SSE) 방식 이해
- Spring Boot ↔ Next.js 간 실시간 데이터 전달

> **왜 OpenAI로 먼저?** API 호출, Tool Use, Agentic Loop 등의 개념은
> OpenAI나 Claude나 거의 동일합니다. 보유 중인 OpenAI 키로 기초를 익히고,
> Phase 3부터 Claude Code harness의 진짜 차별점을 학습합니다.

---

### 4.1 백엔드: Spring Boot 설정

#### Step 1: 프로젝트 생성

```bash
# Spring Initializr (https://start.spring.io)
# Dependencies: Spring Web, Spring Reactive Web

curl https://start.spring.io/starter.zip \
  -d dependencies=web,webflux \
  -d type=gradle-project \
  -d language=java \
  -d bootVersion=4.0.5 \
  -d baseDir=backend \
  -d groupId=com.example \
  -d artifactId=harness \
  -d javaVersion=21 \
  -o backend.zip && unzip backend.zip
```

#### Step 2: Spring AI OpenAI 의존성

**`build.gradle`**:
```groovy
plugins {
    id 'java'
    id 'org.springframework.boot' version '4.0.5'
    id 'io.spring.dependency-management' version '1.1.7'
}

group = 'com.example'
version = '0.0.1-SNAPSHOT'

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

ext {
    set('springAiVersion', "2.0.0-M4")
}

dependencies {
    implementation 'org.springframework.boot:spring-boot-h2console'
    implementation 'org.springframework.boot:spring-boot-starter-actuator'
    implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
    implementation 'org.springframework.boot:spring-boot-starter-security'
    implementation 'org.springframework.boot:spring-boot-starter-validation'
    implementation 'org.springframework.boot:spring-boot-starter-webflux'
    implementation 'org.springframework.boot:spring-boot-starter-webmvc'
    implementation 'org.springframework.ai:spring-ai-starter-model-openai'
    compileOnly 'org.projectlombok:lombok'
    runtimeOnly 'com.h2database:h2'
    annotationProcessor 'org.projectlombok:lombok'
    testImplementation 'org.springframework.boot:spring-boot-starter-actuator-test'
    testImplementation 'org.springframework.boot:spring-boot-starter-data-jpa-test'
    testImplementation 'org.springframework.boot:spring-boot-starter-security-test'
    testImplementation 'org.springframework.boot:spring-boot-starter-validation-test'
    testImplementation 'org.springframework.boot:spring-boot-starter-webflux-test'
    testImplementation 'org.springframework.boot:spring-boot-starter-webmvc-test'
    testCompileOnly 'org.projectlombok:lombok'
    testRuntimeOnly 'org.junit.platform:junit-platform-launcher'
    testAnnotationProcessor 'org.projectlombok:lombok'
}

dependencyManagement {
    imports {
        mavenBom "org.springframework.ai:spring-ai-bom:${springAiVersion}"
    }
}

tasks.named('test') {
    useJUnitPlatform()
}
```

#### Step 3: 설정 파일

**`application.yml`**:
```yaml
spring:
  ai:
    openai:
      api-key: ${OPENAI_API_KEY}
      chat:
        options:
          model: gpt-4o-mini   # 비용 효율적인 모델
          max-tokens: 2048
          temperature: 0.7

server:
  port: 8080
```

#### Step 4: 채팅 서비스

**`OpenAiChatService.java`**:
```java
package com.example.harness.service;

import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;

@Service
public class OpenAiChatService {

    private final OpenAiChatModel chatModel;

    public OpenAiChatService(OpenAiChatModel chatModel) {
        this.chatModel = chatModel;
    }

    /** 동기 방식 */
    public String chat(String userMessage) {
        Prompt prompt = new Prompt(List.of(
            new SystemMessage("당신은 도움이 되는 프로그래밍 어시스턴트입니다. 한국어로 답변하세요."),
            new UserMessage(userMessage)
        ));
        ChatResponse response = chatModel.call(prompt);
        return response.getResult().getOutput().getText();
    }

    /** 스트리밍 방식 - 토큰 단위로 실시간 전송 */
    public Flux<String> streamChat(String userMessage) {
        Prompt prompt = new Prompt(List.of(
            new SystemMessage("당신은 도움이 되는 프로그래밍 어시스턴트입니다. 한국어로 답변하세요."),
            new UserMessage(userMessage)
        ));
        return chatModel.stream(prompt)
            .map(chunk -> {
                String content = chunk.getResult().getOutput().getText();
                return content != null ? content : "";
            })
            .filter(text -> !text.isEmpty());
    }
}
```

#### Step 5: REST 컨트롤러

**`ChatController.java`**:
```java
package com.example.harness.controller;

import com.example.harness.service.OpenAiChatService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "http://localhost:3000")
public class ChatController {

    private final OpenAiChatService chatService;

    public ChatController(OpenAiChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public ChatResponse chat(@RequestBody ChatRequest request) {
        String reply = chatService.chat(request.message());
        return new ChatResponse(reply);
    }

    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamChat(@RequestBody ChatRequest request) {
        return chatService.streamChat(request.message());
    }

    record ChatRequest(String message) {}
    record ChatResponse(String reply) {}
}
```

---

### 4.2 프론트엔드: Next.js

#### Step 1: 프로젝트 생성

```bash
npx create-next-app@latest frontend \
  --typescript --tailwind --app --src-dir --no-import-alias
```

#### Step 2: 채팅 UI

`frontend/app/chat/page.tsx`:
```tsx
"use client";

import { useState, useRef, useEffect } from "react";

interface Message {
  role: "user" | "assistant";
  content: string;
}

export default function ChatPage() {
  const [messages, setMessages] = useState<Message[]>([]);
  const [input, setInput] = useState("");
  const [isStreaming, setIsStreaming] = useState(false);
  const endRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    endRef.current?.scrollIntoView({ behavior: "smooth" });
  }, [messages]);

  async function handleSend() {
    if (!input.trim() || isStreaming) return;

    const userMsg: Message = { role: "user", content: input };
    setMessages((prev) => [...prev, userMsg, { role: "assistant", content: "" }]);
    setInput("");
    setIsStreaming(true);

    try {
      // Spring Boot 백엔드의 스트리밍 엔드포인트 호출
      const res = await fetch("http://localhost:8080/api/chat/stream", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ message: input }),
      });

      const reader = res.body!.getReader();
      const decoder = new TextDecoder();

      while (true) {
        const { done, value } = await reader.read();
        if (done) break;

        const chunk = decoder.decode(value);
        // Spring WebFlux SSE 형식: data:텍스트\n\n
        const lines = chunk.split("\n").filter((l) => l.startsWith("data:"));

        for (const line of lines) {
          const text = line.slice(5); // "data:" 제거
          if (!text) continue;

          setMessages((prev) => {
            const updated = [...prev];
            const last = updated[updated.length - 1];
            updated[updated.length - 1] = { ...last, content: last.content + text };
            return updated;
          });
        }
      }
    } catch (err) {
      console.error("Streaming error:", err);
    } finally {
      setIsStreaming(false);
    }
  }

  return (
    <div className="flex flex-col h-screen max-w-4xl mx-auto p-4">
      <h1 className="text-2xl font-bold mb-4">Phase 1: LLM 채팅 (OpenAI)</h1>

      <div className="flex-1 overflow-y-auto space-y-4 mb-4">
        {messages.map((msg, i) => (
          <div key={i} className={`flex ${msg.role === "user" ? "justify-end" : "justify-start"}`}>
            <div className={`max-w-[80%] p-3 rounded-lg ${
              msg.role === "user" ? "bg-blue-600 text-white" : "bg-gray-100 text-gray-900"
            }`}>
              <pre className="whitespace-pre-wrap font-sans">
                {msg.content}
                {isStreaming && i === messages.length - 1 && msg.role === "assistant" && (
                  <span className="animate-pulse">|</span>
                )}
              </pre>
            </div>
          </div>
        ))}
        <div ref={endRef} />
      </div>

      <div className="flex gap-2">
        <input
          className="flex-1 border rounded-lg px-4 py-2 focus:outline-none focus:ring-2 focus:ring-blue-500"
          value={input}
          onChange={(e) => setInput(e.target.value)}
          onKeyDown={(e) => e.key === "Enter" && handleSend()}
          placeholder="메시지를 입력하세요..."
          disabled={isStreaming}
        />
        <button
          onClick={handleSend}
          disabled={isStreaming || !input.trim()}
          className="bg-blue-600 text-white px-6 py-2 rounded-lg disabled:opacity-50"
        >
          {isStreaming ? "전송 중..." : "전송"}
        </button>
      </div>
    </div>
  );
}
```

### 4.3 Phase 1 실습 체크리스트

- [ ] `OPENAI_API_KEY` 환경변수 설정
- [ ] Spring Boot 서버 실행 (`./gradlew bootRun`)
- [ ] `curl -X POST http://localhost:8080/api/chat -H "Content-Type: application/json" -d '{"message":"안녕"}'`
- [ ] 스트리밍 엔드포인트 테스트
- [ ] Next.js 프론트엔드에서 채팅 확인 (`npm run dev`, http://localhost:3000/chat)

---

## 5. Phase 2 - 중급: Tool Use & Agentic Loop (OpenAI)

### 학습 목표
- Function Calling(Tool Use) 패턴 이해
- 도구 정의 → 호출 → 결과 반환 루프
- Agentic Loop: `end_turn`까지 반복 실행

> **핵심 개념:** Tool Use는 OpenAI, Claude, Gemini 모두 거의 동일한 패턴입니다.
> 여기서 배운 개념이 Phase 3-4의 Claude Code 도구와 직접 연결됩니다.

---

### 5.1 Tool Use 플로우

```
[사용자] "서울 날씨 알려줘"
     ↓
[LLM API 호출] tools=[get_weather, search_code, ...]
     ↓
[LLM 응답] finish_reason="tool_calls"
           tool_calls=[{name:"get_weather", args:{city:"서울"}}]
     ↓
[백엔드] get_weather("서울") 실행 → "22°C, 맑음"
     ↓
[LLM API 재호출] tool_result="22°C, 맑음" 포함
     ↓
[LLM 최종 응답] "서울의 현재 날씨는 22°C로 맑습니다."

※ 이 과정이 여러 번 반복되면 = Agentic Loop
```

### 5.2 백엔드: Tool Use + Agentic Loop

**`ToolController.java`**:
```java
package com.example.harness.controller;

import com.example.harness.service.ToolDispatcher;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/tools")
@CrossOrigin(origins = "http://localhost:3000")
public class ToolController {

    private final WebClient webClient;
    private final ObjectMapper mapper = new ObjectMapper();
    private final ToolDispatcher toolDispatcher;

    public ToolController(
            WebClient.Builder builder,
            @Value("${spring.ai.openai.api-key}") String apiKey,
            ToolDispatcher toolDispatcher) {
        this.webClient = builder
            .baseUrl("https://api.openai.com")
            .defaultHeader("Authorization", "Bearer " + apiKey)
            .defaultHeader("Content-Type", "application/json")
            .build();
        this.toolDispatcher = toolDispatcher;
    }

    @PostMapping("/chat")
    public AgentResult chat(@RequestBody ChatRequest request) throws Exception {
        return runAgenticLoop(request.message());
    }

    /**
     * Agentic Loop: LLM이 "stop"할 때까지 Tool 호출을 반복
     */
    private AgentResult runAgenticLoop(String userMessage) throws Exception {
        // 도구 정의
        ArrayNode tools = mapper.createArrayNode();
        tools.add(createTool("get_weather",
            "특정 도시의 현재 날씨 정보를 조회합니다",
            """
            {"type":"object","properties":{
              "city":{"type":"string","description":"도시 이름"}
            },"required":["city"]}
            """));
        tools.add(createTool("calculate",
            "수학 계산을 수행합니다",
            """
            {"type":"object","properties":{
              "expression":{"type":"string","description":"계산할 수식"}
            },"required":["expression"]}
            """));
        tools.add(createTool("search_web",
            "웹에서 정보를 검색합니다",
            """
            {"type":"object","properties":{
              "query":{"type":"string","description":"검색 쿼리"}
            },"required":["query"]}
            """));

        // 메시지 기록
        ArrayNode messages = mapper.createArrayNode();
        messages.add(mapper.createObjectNode()
            .put("role", "system")
            .put("content", "도구를 활용하여 사용자의 질문에 답변하세요. 한국어로 응답하세요."));
        messages.add(mapper.createObjectNode()
            .put("role", "user")
            .put("content", userMessage));

        List<ToolCallRecord> toolCallHistory = new ArrayList<>();
        String finalResponse = "";
        int maxIterations = 10;

        for (int i = 0; i < maxIterations; i++) {
            // OpenAI API 호출
            ObjectNode requestBody = mapper.createObjectNode()
                .put("model", "gpt-4o-mini")
                .put("max_tokens", 2048);
            requestBody.set("tools", tools);
            requestBody.set("messages", messages);

            String responseJson = webClient.post()
                .uri("/v1/chat/completions")
                .bodyValue(mapper.writeValueAsString(requestBody))
                .retrieve()
                .bodyToMono(String.class)
                .block();

            JsonNode response = mapper.readTree(responseJson);
            JsonNode choice = response.get("choices").get(0);
            String finishReason = choice.get("finish_reason").asText();
            JsonNode message = choice.get("message");

            // assistant 메시지를 기록에 추가
            messages.add(message);

            if ("stop".equals(finishReason)) {
                finalResponse = message.get("content").asText();
                break;
            }

            if ("tool_calls".equals(finishReason)) {
                JsonNode toolCalls = message.get("tool_calls");

                for (JsonNode toolCall : toolCalls) {
                    String toolName = toolCall.get("function").get("name").asText();
                    String toolArgs = toolCall.get("function").get("arguments").asText();
                    String toolCallId = toolCall.get("id").asText();

                    // 도구 실행
                    JsonNode argsNode = mapper.readTree(toolArgs);
                    String result = toolDispatcher.dispatch(toolName, argsNode);

                    // 이력 기록
                    toolCallHistory.add(new ToolCallRecord(
                        i + 1, toolName, toolArgs, result
                    ));

                    // tool 결과를 메시지에 추가
                    messages.add(mapper.createObjectNode()
                        .put("role", "tool")
                        .put("tool_call_id", toolCallId)
                        .put("content", result));
                }
            }
        }

        return new AgentResult(finalResponse, toolCallHistory);
    }

    private ObjectNode createTool(String name, String description, String parametersJson) throws Exception {
        ObjectNode tool = mapper.createObjectNode();
        tool.put("type", "function");
        ObjectNode function = tool.putObject("function");
        function.put("name", name);
        function.put("description", description);
        function.set("parameters", mapper.readTree(parametersJson));
        return tool;
    }

    record ChatRequest(String message) {}
    record ToolCallRecord(int step, String toolName, String input, String result) {}
    record AgentResult(String response, List<ToolCallRecord> toolCalls) {}
}
```

**`ToolDispatcher.java`**:
```java
package com.example.harness.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;

@Service
public class ToolDispatcher {

    public String dispatch(String toolName, JsonNode input) {
        return switch (toolName) {
            case "get_weather" -> {
                String city = input.get("city").asText();
                // 데모용 더미 데이터 (실제로는 외부 API 호출)
                yield """
                    {"city":"%s","temperature":22,"condition":"맑음","humidity":45}
                    """.formatted(city);
            }
            case "calculate" -> {
                String expr = input.get("expression").asText();
                yield """
                    {"expression":"%s","result":"계산 완료 (데모)"}
                    """.formatted(expr);
            }
            case "search_web" -> {
                String query = input.get("query").asText();
                yield """
                    {"query":"%s","results":["결과1: 관련 정보","결과2: 추가 정보"]}
                    """.formatted(query);
            }
            default -> """
                {"error":"알 수 없는 도구: %s"}
                """.formatted(toolName);
        };
    }
}
```

### 5.3 프론트엔드: Tool Call 시각화

`frontend/app/tools/page.tsx`:
```tsx
"use client";

import { useState } from "react";

interface ToolCall {
  step: number;
  toolName: string;
  input: string;
  result: string;
}

interface AgentResult {
  response: string;
  toolCalls: ToolCall[];
}

export default function ToolsPage() {
  const [input, setInput] = useState("");
  const [result, setResult] = useState<AgentResult | null>(null);
  const [loading, setLoading] = useState(false);

  async function handleRun() {
    if (!input.trim()) return;
    setLoading(true);
    setResult(null);

    try {
      const res = await fetch("http://localhost:8080/api/tools/chat", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ message: input }),
      });
      setResult(await res.json());
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="max-w-5xl mx-auto p-6">
      <h1 className="text-2xl font-bold mb-2">Phase 2: Tool Use & Agentic Loop</h1>
      <p className="text-gray-500 mb-6">
        LLM이 도구를 선택하고, 결과를 받아 다시 추론하는 과정을 관찰합니다.
      </p>

      <div className="flex gap-2 mb-6">
        <input
          className="flex-1 border rounded-lg px-4 py-2"
          value={input}
          onChange={(e) => setInput(e.target.value)}
          onKeyDown={(e) => e.key === "Enter" && handleRun()}
          placeholder="예: 서울 날씨 알려줘 / 123 * 456 계산해줘"
          disabled={loading}
        />
        <button
          onClick={handleRun}
          disabled={loading}
          className="bg-green-600 text-white px-6 py-2 rounded-lg disabled:opacity-50"
        >
          {loading ? "처리 중..." : "실행"}
        </button>
      </div>

      {result && (
        <div className="space-y-4">
          {/* Agentic Loop 시각화 */}
          {result.toolCalls.length > 0 && (
            <div className="border rounded-lg overflow-hidden">
              <div className="bg-yellow-50 px-4 py-2 font-semibold border-b">
                Agentic Loop ({result.toolCalls.length}회 도구 호출)
              </div>
              {result.toolCalls.map((tc, i) => (
                <div key={i} className="border-b last:border-b-0 p-4">
                  <div className="flex items-center gap-2 mb-2">
                    <span className="bg-yellow-500 text-white text-xs px-2 py-1 rounded">
                      Step {tc.step}
                    </span>
                    <code className="font-bold text-yellow-800">
                      {tc.toolName}()
                    </code>
                  </div>
                  <div className="grid grid-cols-2 gap-2 text-sm font-mono">
                    <div className="bg-blue-50 p-2 rounded">
                      <div className="text-xs text-blue-600 mb-1">INPUT</div>
                      <pre className="text-xs">{tc.input}</pre>
                    </div>
                    <div className="bg-green-50 p-2 rounded">
                      <div className="text-xs text-green-600 mb-1">OUTPUT</div>
                      <pre className="text-xs">{tc.result}</pre>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )}

          {/* 최종 응답 */}
          <div className="bg-gray-50 border rounded-lg p-4">
            <div className="text-sm text-gray-500 mb-1">최종 응답</div>
            <pre className="whitespace-pre-wrap">{result.response}</pre>
          </div>
        </div>
      )}
    </div>
  );
}
```

### 5.4 Phase 2 실습 체크리스트

- [ ] 단일 도구 호출 테스트: "서울 날씨 알려줘"
- [ ] 다중 도구 호출 테스트: "서울 날씨 알려주고 123*456도 계산해줘"
- [ ] Agentic Loop 관찰: Step별 도구 호출 과정 확인
- [ ] `finish_reason` 별 분기 처리 이해 (`tool_calls` vs `stop`)
- [ ] **개념 정리:** 이 패턴이 Phase 3의 Claude Code 도구(Read, Edit, Bash...)와 동일함을 이해

---

## 6. Phase 3 - 핵심: Claude Code CLI Harness

### 학습 목표
- `claude -p` (Print 모드)로 Claude Code를 프로그래밍적으로 호출
- 파이프 입력, JSON/스트리밍 출력 처리
- Spring Boot에서 CLI 프로세스 관리
- 실전 자동화 스크립트 작성

> **여기가 핵심입니다.** Phase 1-2에서 배운 Tool Use 개념을
> Claude Code는 자체적으로 구현하고 있습니다.
> `claude -p`를 호출하면 Claude가 Read, Edit, Bash, Grep 등의
> 도구를 스스로 선택하고 실행합니다 — 우리가 직접 루프를 구현할 필요 없이!

---

### 6.1 Claude Code CLI 기초

#### Print 모드 기본

```bash
# 기본 사용
claude -p "hello world"

# 시스템 프롬프트 포함
claude -p --system-prompt "한국어로 답변하세요" "Java의 장점은?"

# JSON 출력
claude -p --output-format json "현재 디렉토리 구조를 분석해줘"

# 스트리밍 JSON (실시간 이벤트)
claude -p --output-format stream-json "파일을 읽고 분석해줘"
```

#### 파이프 입력

```bash
# 파일 내용을 분석
cat build.gradle | claude -p "이 빌드 파일의 의존성을 분석해줘"

# Git diff를 리뷰
git diff | claude -p "이 변경사항을 코드 리뷰해줘"

# 로그 분석
tail -100 app.log | claude -p "에러 패턴을 찾아줘"

# 여러 파일 한번에
find src -name "*.java" | head -5 | xargs cat | claude -p "코드 품질을 분석해줘"
```

#### 구조화된 출력 (JSON Schema)

```bash
# 분석 결과를 구조화된 JSON으로 받기
claude -p --output-format json --json-schema '{
  "type": "object",
  "properties": {
    "summary": {"type": "string"},
    "issues": {
      "type": "array",
      "items": {
        "type": "object",
        "properties": {
          "severity": {"type": "string", "enum": ["low","medium","high"]},
          "description": {"type": "string"},
          "file": {"type": "string"}
        }
      }
    },
    "score": {"type": "number", "minimum": 0, "maximum": 100}
  }
}' "src 디렉토리의 코드 품질을 분석해줘"
```

#### 안전 장치

```bash
# 비용 제한 (Max 구독이라 실질적으론 제한 없지만 턴 수 제한은 유효)
claude -p --max-turns 5 "테스트를 작성해줘"

# 도구 제한 (읽기만 허용)
claude -p --allowedTools "Read,Glob,Grep" "보안 취약점을 검사해줘"

# 편집 자동 승인
claude -p --permission-mode acceptEdits "버그를 수정해줘"
```

### 6.2 자동화 스크립트

**`harness-scripts/01-basic-print.sh`**:
```bash
#!/bin/bash
# Claude Code Print 모드 기본 사용법

echo "=== 1. 기본 질의 ==="
claude -p "Spring Boot에서 REST API를 만드는 방법을 간단히 설명해줘"

echo ""
echo "=== 2. 파이프 입력 ==="
echo "public class Hello { public static void main(String[] args) { System.out.println(\"Hello\"); } }" | \
  claude -p "이 Java 코드를 리뷰해줘"

echo ""
echo "=== 3. JSON 출력 ==="
claude -p --output-format json "1+1은?"
```

**`harness-scripts/04-code-review.sh`**:
```bash
#!/bin/bash
# 자동 코드 리뷰 스크립트 — CI/CD에서 사용 가능

set -e

TARGET_DIR=${1:-.}

echo "=== Claude Code 자동 코드 리뷰 ==="
echo "대상: $TARGET_DIR"

# 변경된 파일이 있는 경우 (git 환경)
if git rev-parse --git-dir > /dev/null 2>&1; then
    DIFF=$(git diff --cached --diff-filter=ACMR)
    if [ -z "$DIFF" ]; then
        DIFF=$(git diff --diff-filter=ACMR)
    fi

    if [ -n "$DIFF" ]; then
        echo "$DIFF" | claude -p \
            --max-turns 3 \
            --output-format json \
            --json-schema '{
                "type":"object",
                "properties":{
                    "summary":{"type":"string"},
                    "issues":{"type":"array","items":{"type":"object","properties":{
                        "file":{"type":"string"},
                        "line":{"type":"integer"},
                        "severity":{"type":"string","enum":["info","warning","error"]},
                        "message":{"type":"string"}
                    }}},
                    "approved":{"type":"boolean"}
                }
            }' \
            "이 코드 변경사항을 리뷰해줘. 버그, 보안 이슈, 코드 스타일 문제를 확인해줘."
        exit 0
    fi
fi

# 일반 디렉토리 분석
cd "$TARGET_DIR"
claude -p \
    --max-turns 5 \
    --allowedTools "Read,Glob,Grep" \
    "이 프로젝트의 코드 품질을 분석해줘. 주요 이슈를 보고해줘."
```

**`harness-scripts/05-test-generator.sh`**:
```bash
#!/bin/bash
# 특정 파일에 대한 테스트 자동 생성

FILE=$1

if [ -z "$FILE" ]; then
    echo "Usage: $0 <source-file>"
    echo "Example: $0 src/main/java/com/example/service/UserService.java"
    exit 1
fi

if [ ! -f "$FILE" ]; then
    echo "파일을 찾을 수 없습니다: $FILE"
    exit 1
fi

echo "=== 테스트 생성: $FILE ==="

claude -p \
    --max-turns 10 \
    --permission-mode acceptEdits \
    "파일 $FILE 에 대한 단위 테스트를 작성해줘.
     - 기존 테스트 프레임워크 컨벤션을 따라줘
     - 커버리지 80% 이상 목표
     - 엣지 케이스 포함
     - 테스트 파일을 실제로 생성해줘"
```

### 6.3 백엔드: Spring Boot에서 Claude Code CLI 호출

**`ClaudeCodeService.java`** — 핵심 서비스:
```java
package com.example.harness.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class ClaudeCodeService {

    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * claude -p 로 단일 질의 실행
     */
    public String runPrint(String prompt) throws Exception {
        ProcessBuilder pb = new ProcessBuilder(
            "claude", "-p", prompt
        );
        pb.redirectErrorStream(true);

        Process process = pb.start();
        String output = readStream(process.getInputStream());
        process.waitFor(120, TimeUnit.SECONDS);

        return output;
    }

    /**
     * claude -p 로 JSON 출력 실행
     */
    public JsonNode runPrintJson(String prompt) throws Exception {
        ProcessBuilder pb = new ProcessBuilder(
            "claude", "-p",
            "--output-format", "json",
            prompt
        );
        pb.redirectErrorStream(true);

        Process process = pb.start();
        String output = readStream(process.getInputStream());
        process.waitFor(120, TimeUnit.SECONDS);

        return mapper.readTree(output);
    }

    /**
     * 파이프 입력 + claude -p
     */
    public String runWithInput(String input, String prompt) throws Exception {
        ProcessBuilder pb = new ProcessBuilder(
            "claude", "-p", prompt
        );
        pb.redirectErrorStream(true);

        Process process = pb.start();

        // stdin으로 입력 전달
        try (OutputStream os = process.getOutputStream()) {
            os.write(input.getBytes(StandardCharsets.UTF_8));
            os.flush();
        }

        String output = readStream(process.getInputStream());
        process.waitFor(120, TimeUnit.SECONDS);

        return output;
    }

    /**
     * 스트리밍 JSON 이벤트를 실시간으로 반환
     */
    public List<JsonNode> runStreamJson(String prompt) throws Exception {
        ProcessBuilder pb = new ProcessBuilder(
            "claude", "-p",
            "--output-format", "stream-json",
            prompt
        );
        pb.redirectErrorStream(true);

        Process process = pb.start();
        List<JsonNode> events = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                try {
                    events.add(mapper.readTree(line));
                } catch (Exception e) {
                    // JSON이 아닌 라인은 무시
                }
            }
        }

        process.waitFor(120, TimeUnit.SECONDS);
        return events;
    }

    /**
     * 특정 작업 디렉토리에서 claude -p 실행
     */
    public String runInDirectory(String workDir, String prompt, List<String> allowedTools)
            throws Exception {
        List<String> command = new ArrayList<>(List.of("claude", "-p"));

        if (allowedTools != null && !allowedTools.isEmpty()) {
            command.add("--allowedTools");
            command.add(String.join(",", allowedTools));
        }

        command.add(prompt);

        ProcessBuilder pb = new ProcessBuilder(command);
        pb.directory(new File(workDir));
        pb.redirectErrorStream(true);

        Process process = pb.start();
        String output = readStream(process.getInputStream());
        process.waitFor(300, TimeUnit.SECONDS); // 복잡한 작업은 5분

        return output;
    }

    private String readStream(InputStream is) throws IOException {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
            return sb.toString().trim();
        }
    }
}
```

**`HarnessController.java`**:
```java
package com.example.harness.controller;

import com.example.harness.service.ClaudeCodeService;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/harness")
@CrossOrigin(origins = "http://localhost:3000")
public class HarnessController {

    private final ClaudeCodeService claudeCodeService;

    public HarnessController(ClaudeCodeService claudeCodeService) {
        this.claudeCodeService = claudeCodeService;
    }

    /** 기본 실행 */
    @PostMapping("/run")
    public HarnessResult run(@RequestBody HarnessRequest request) throws Exception {
        String result = claudeCodeService.runPrint(request.prompt());
        return new HarnessResult(result, "text");
    }

    /** JSON 출력 */
    @PostMapping("/run-json")
    public JsonNode runJson(@RequestBody HarnessRequest request) throws Exception {
        return claudeCodeService.runPrintJson(request.prompt());
    }

    /** 파이프 입력 (코드 리뷰 등) */
    @PostMapping("/review")
    public HarnessResult review(@RequestBody ReviewRequest request) throws Exception {
        String result = claudeCodeService.runWithInput(
            request.code(), request.prompt()
        );
        return new HarnessResult(result, "review");
    }

    /** 특정 디렉토리에서 실행 (프로젝트 분석 등) */
    @PostMapping("/analyze")
    public HarnessResult analyze(@RequestBody AnalyzeRequest request) throws Exception {
        String result = claudeCodeService.runInDirectory(
            request.workDir(),
            request.prompt(),
            request.allowedTools()
        );
        return new HarnessResult(result, "analysis");
    }

    record HarnessRequest(String prompt) {}
    record ReviewRequest(String code, String prompt) {}
    record AnalyzeRequest(String workDir, String prompt, List<String> allowedTools) {}
    record HarnessResult(String output, String type) {}
}
```

### 6.4 프론트엔드: Harness UI

`frontend/app/harness/page.tsx`:
```tsx
"use client";

import { useState } from "react";

type Mode = "prompt" | "review" | "analyze";

export default function HarnessPage() {
  const [mode, setMode] = useState<Mode>("prompt");
  const [prompt, setPrompt] = useState("");
  const [code, setCode] = useState("");
  const [workDir, setWorkDir] = useState("");
  const [result, setResult] = useState("");
  const [loading, setLoading] = useState(false);

  async function handleRun() {
    setLoading(true);
    setResult("");

    try {
      let res: Response;

      switch (mode) {
        case "prompt":
          res = await fetch("http://localhost:8080/api/harness/run", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ prompt }),
          });
          break;
        case "review":
          res = await fetch("http://localhost:8080/api/harness/review", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
              code,
              prompt: prompt || "이 코드를 리뷰해줘",
            }),
          });
          break;
        case "analyze":
          res = await fetch("http://localhost:8080/api/harness/analyze", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
              workDir: workDir || ".",
              prompt: prompt || "이 프로젝트를 분석해줘",
              allowedTools: ["Read", "Glob", "Grep"],
            }),
          });
          break;
      }

      const data = await res!.json();
      setResult(data.output || JSON.stringify(data, null, 2));
    } catch (err) {
      setResult("에러: " + String(err));
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="max-w-5xl mx-auto p-6">
      <h1 className="text-2xl font-bold mb-2">Phase 3: Claude Code Harness</h1>
      <p className="text-gray-500 mb-6">
        <code>claude -p</code>를 백엔드에서 호출하여 Claude Code의 모든 도구를 활용합니다.
      </p>

      {/* 모드 선택 */}
      <div className="flex gap-2 mb-4">
        {(["prompt", "review", "analyze"] as Mode[]).map((m) => (
          <button
            key={m}
            onClick={() => setMode(m)}
            className={`px-4 py-2 rounded-lg border ${
              mode === m
                ? "bg-purple-600 text-white border-purple-600"
                : "bg-white border-gray-300 hover:bg-gray-50"
            }`}
          >
            {m === "prompt" ? "프롬프트" : m === "review" ? "코드 리뷰" : "프로젝트 분석"}
          </button>
        ))}
      </div>

      {/* 입력 영역 */}
      <div className="space-y-3 mb-4">
        <textarea
          className="w-full border rounded-lg px-4 py-2 h-20"
          value={prompt}
          onChange={(e) => setPrompt(e.target.value)}
          placeholder="프롬프트를 입력하세요..."
        />

        {mode === "review" && (
          <textarea
            className="w-full border rounded-lg px-4 py-2 h-40 font-mono text-sm"
            value={code}
            onChange={(e) => setCode(e.target.value)}
            placeholder="리뷰할 코드를 붙여넣으세요..."
          />
        )}

        {mode === "analyze" && (
          <input
            className="w-full border rounded-lg px-4 py-2"
            value={workDir}
            onChange={(e) => setWorkDir(e.target.value)}
            placeholder="분석할 디렉토리 경로 (예: /Users/you/project)"
          />
        )}
      </div>

      <button
        onClick={handleRun}
        disabled={loading}
        className="bg-purple-600 text-white px-6 py-2 rounded-lg disabled:opacity-50 mb-4"
      >
        {loading ? "Claude Code 실행 중..." : "실행"}
      </button>

      {/* 결과 */}
      {result && (
        <div className="bg-gray-900 text-green-400 rounded-lg p-4 font-mono text-sm overflow-auto max-h-96">
          <pre className="whitespace-pre-wrap">{result}</pre>
        </div>
      )}
    </div>
  );
}
```

### 6.5 Phase 3 실습 체크리스트

- [ ] `claude -p "hello"` 로 CLI 동작 확인
- [ ] `harness-scripts/01-basic-print.sh` 실행
- [ ] `cat 파일 | claude -p "리뷰해줘"` 파이프 입력 테스트
- [ ] `--output-format json` 구조화된 출력 테스트
- [ ] `--json-schema` 로 스키마 검증 출력 테스트
- [ ] `--allowedTools` 로 도구 제한 테스트
- [ ] Spring Boot에서 `ClaudeCodeService` 로 CLI 호출 확인
- [ ] 프론트엔드 Harness UI에서 3가지 모드 테스트
- [ ] 자동 코드 리뷰 스크립트 실행
- [ ] **깨달음:** Phase 2에서 직접 구현한 Agentic Loop를 Claude Code가 이미 내장하고 있음을 체감!

---

## 7. Phase 4 - 실전: 하네스 설계 실습

### 학습 목표
- **하네스의 5가지 구성요소**를 직접 설계하고 적용
- CLAUDE.md, settings.json, hooks로 Claude의 작업 환경을 제어
- 같은 프롬프트라도 **하네스 유무에 따라 결과가 달라지는 것**을 체험
- 평가(Eval) 시스템으로 하네스 품질을 측정

> **Phase 3에서 깨달은 것:** `claude -p`가 Agentic Loop를 대체한다.
> **Phase 4에서 깨달을 것:** 같은 `claude -p`라도 **어떤 하네스 위에서 돌리느냐**에 따라 결과가 완전히 달라진다.

---

### 7.0 하네스란 무엇인가 (복습)

```
빈 책상 (하네스 없이)              완비된 작업실 (하네스 갖추고)
┌─────────────────┐            ┌─────────────────────────────┐
│                 │            │ CLAUDE.md     → 프로젝트 규칙│
│  claude -p      │            │ settings.json → 권한 제어    │
│  "분석해줘"     │     vs     │ hooks         → 자동 검증    │
│                 │            │ plan.md       → 작업 계획    │
│  → 매번 다른    │            │ handoff.md    → 인수인계     │
│    결과         │            │                             │
└─────────────────┘            │ → 일관된 고품질 결과         │
                               └─────────────────────────────┘
```

**하네스의 5가지 구성요소:**

| 구성요소 | 파일 | 역할 | 비유 |
|---------|------|------|------|
| **시스템 프롬프트** | `CLAUDE.md` | 프로젝트 규칙과 맥락 | 작업 지침서 |
| **권한 설정** | `.claude/settings.json` | 허용/차단 도구 제어 | 출입 카드 |
| **자동 개입** | `.claude/settings.json` (hooks) | 도구 실행 후 자동 검증 | 감시 카메라 |
| **작업 계획** | `plan.md` | 수정 전 계획 먼저 | 설계도 |
| **인수인계** | `handoff.md` | 세션 종료 시 상태 기록 | 업무 일지 |

---

### 7.1 실습 1: CLAUDE.md 작성

프로젝트 루트에 `CLAUDE.md`를 만들어 Claude의 행동 규칙을 정의합니다.

**`backend/CLAUDE.md`** 예시:
```markdown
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
```

#### 비교 실험: CLAUDE.md 유무 차이

**CLAUDE.md 없이:**
```bash
cd backend
claude -p "ChatController에 에러 핸들링을 추가해줘"
# → 스타일이 일관되지 않고, 테스트 없이 수정할 수 있음
```

**CLAUDE.md 있을 때:**
```bash
cd backend
claude -p "ChatController에 에러 핸들링을 추가해줘"
# → CLAUDE.md의 규칙을 읽고, 한국어 주석 + record DTO + 빌드 검증까지 수행
```

---

### 7.2 실습 2: settings.json으로 권한 제어

**`backend/.claude/settings.json`**:
```json
{
  "$schema": "https://json.schemastore.org/claude-code-settings.json",
  "permissions": {
    "allow": [
      "Read",
      "Edit",
      "Write",
      "Glob",
      "Grep",
      "Bash(./gradlew build)",
      "Bash(./gradlew test)"
    ],
    "deny": [
      "Read(./.env)",
      "Read(./.env.*)",
      "Bash(rm *)",
      "Bash(git push *)",
      "Bash(curl *)"
    ]
  }
}
```

#### 권한 모드 비교 실험

| 모드 | 명령어 | 특징 |
|------|--------|------|
| **default** | `claude -p "..."` | 위험 작업마다 승인 요청 |
| **acceptEdits** | `claude -p --permission-mode acceptEdits "..."` | 파일 수정은 자동 승인 |
| **plan** | `claude -p --permission-mode plan "..."` | 계획을 먼저 보여주고 승인 후 실행 |

```bash
# 실험 1: plan 모드로 실행 — 계획부터 보여줌
claude -p --permission-mode plan "ChatController에 입력값 검증을 추가해줘"

# 실험 2: 읽기 전용 분석 — 도구 제한
claude -p --allowedTools "Read,Glob,Grep" "이 프로젝트의 보안 취약점을 분석해줘"
```

---

### 7.3 실습 3: Hooks로 자동 검증

파일 수정 후 자동으로 린트/빌드를 실행하는 Hook을 설정합니다.

**`backend/.claude/settings.json`** (hooks 추가):
```json
{
  "permissions": {
    "allow": [
      "Read", "Edit", "Write", "Glob", "Grep",
      "Bash(./gradlew build)",
      "Bash(./gradlew test)"
    ],
    "deny": [
      "Read(./.env)",
      "Bash(rm *)"
    ]
  },
  "hooks": {
    "PostToolUse": [
      {
        "matcher": "Edit",
        "hooks": [
          {
            "type": "command",
            "command": "./gradlew build -q 2>&1 | tail -5"
          }
        ]
      }
    ]
  }
}
```

→ Claude가 파일을 **Edit할 때마다 자동으로 빌드가 실행**됩니다.
→ 빌드가 실패하면 Claude가 에러를 보고 즉시 수정합니다.

#### Hook 없이 vs Hook 있을 때

**Hook 없이:**
```
Claude가 코드를 수정함 → "다 했어요" → 실제로 빌드하면 컴파일 에러
```

**Hook 있을 때:**
```
Claude가 코드를 수정함 → 자동 빌드 실행 → 실패 → Claude가 즉시 수정 → 다시 빌드 → 성공
```

---

### 7.4 실습 4: plan.md와 handoff.md

#### plan.md — 수정 전에 계획을 먼저 쓰기

```bash
claude -p "ChatController에 rate limiting을 추가하려고 해.
바로 구현하지 말고 plan.md에 다음을 먼저 적어줘:
1. 현재 경로
2. 원인 가설
3. 수정 범위
4. 검증 계획
내가 확인 후 구현을 요청할게."
```

**생성되는 `plan.md` 예시:**
```markdown
# Plan: Rate Limiting 추가

## 현재 경로
- ChatController.java: /api/chat, /api/chat/stream

## 수정 범위
- WebConfig.java에 RateLimitFilter 추가
- 분당 10회 제한, IP 기반

## 검증 계획
- ./gradlew build 통과
- curl로 11회 연속 호출 시 429 응답 확인
```

#### handoff.md — 세션 종료 시 상태 기록

```bash
claude -p "지금까지 작업한 내용을 handoff.md에 정리해줘.
다음 사람이 바로 이어서 작업할 수 있도록:
1. 무엇을 했는지
2. 무엇이 남았는지
3. 주의할 점"
```

---

### 7.5 실습 5: 하네스 전체 조립 — Before/After 비교

#### Before: 하네스 없이 (빈 책상)

```bash
mkdir /tmp/no-harness && cd /tmp/no-harness
claude -p "Spring Boot로 간단한 TODO API를 만들어줘"
# → 어떤 Java 버전? 어떤 빌드 도구? 테스트는? 스타일은?
# → 매번 다른 결과, 검증 없음
```

#### After: 하네스 있을 때 (완비된 작업실)

```bash
mkdir /tmp/with-harness && cd /tmp/with-harness

# 1. CLAUDE.md 생성
cat > CLAUDE.md << 'EOF'
# TODO API 프로젝트
## 명령
- build: ./gradlew build
- test: ./gradlew test
## 안전 규칙
- 파일 삭제 금지
- 수정 전 plan.md에 계획 먼저 작성
## 코드 스타일
- Java 21, Spring Boot 4.x, Gradle
- record 타입으로 DTO 구현
- 한국어 주석
## 검증
- 모든 수정 후 ./gradlew build 실행
EOF

# 2. 권한 설정
mkdir -p .claude
cat > .claude/settings.json << 'EOF'
{
  "permissions": {
    "allow": ["Read","Edit","Write","Glob","Grep","Bash(./gradlew *)"],
    "deny": ["Bash(rm *)","Read(./.env)"]
  },
  "hooks": {
    "PostToolUse": [{
      "matcher": "Edit",
      "hooks": [{"type":"command","command":"./gradlew build -q 2>&1 | tail -3"}]
    }]
  }
}
EOF

# 3. 동일한 프롬프트 실행
claude -p "Spring Boot로 간단한 TODO API를 만들어줘"
# → CLAUDE.md 규칙을 따름 (Java 21, record DTO, 한국어 주석)
# → 파일 수정마다 자동 빌드
# → 일관된 고품질 결과
```

---

### 7.6 실습 6: 평가(Eval) 시스템

하네스 유무에 따른 결과 차이를 **정량적으로 측정**합니다.

**`harness-scripts/evaluation/eval-runner.sh`**:
```bash
#!/bin/bash
# 하네스 유무에 따른 결과 비교 평가

set -e

EVAL_DIR=$(mktemp -d)
echo "=== 하네스 평가 시스템 ==="
echo "작업 디렉토리: $EVAL_DIR"

# 테스트 케이스: 버그가 있는 파일
cat > "$EVAL_DIR/calculator.py" << 'PYEOF'
def add(a, b):
    return a - b  # BUG

def multiply(a, b):
    return a * b
PYEOF

echo ""
echo "--- 테스트 1: 하네스 없이 ---"
cd "$EVAL_DIR"
RESULT1=$(claude -p --max-turns 5 "calculator.py의 버그를 수정해줘" 2>/dev/null)
FIXED1=$(grep -c "return a + b" calculator.py 2>/dev/null || echo "0")
echo "버그 수정됨: $( [ "$FIXED1" -gt 0 ] && echo 'YES' || echo 'NO' )"

# 원본으로 복구
cat > "$EVAL_DIR/calculator.py" << 'PYEOF'
def add(a, b):
    return a - b  # BUG

def multiply(a, b):
    return a * b
PYEOF

# CLAUDE.md 추가 (하네스 설정)
cat > "$EVAL_DIR/CLAUDE.md" << 'EOF'
# 규칙
- 수정 후 반드시 python -c "from calculator import add; assert add(1,2)==3" 으로 검증
- 수정 이유를 한국어로 주석에 남길 것
EOF

echo ""
echo "--- 테스트 2: 하네스 있을 때 ---"
RESULT2=$(claude -p --max-turns 5 "calculator.py의 버그를 수정해줘" 2>/dev/null)
FIXED2=$(grep -c "return a + b" calculator.py 2>/dev/null || echo "0")
HAS_COMMENT=$(grep -c "#" calculator.py 2>/dev/null || echo "0")
echo "버그 수정됨: $( [ "$FIXED2" -gt 0 ] && echo 'YES' || echo 'NO' )"
echo "한국어 주석 포함: $( [ "$HAS_COMMENT" -gt 1 ] && echo 'YES' || echo 'NO' )"

echo ""
echo "=== 결론 ==="
echo "같은 프롬프트, 같은 모델이지만"
echo "하네스(CLAUDE.md)가 있으면 검증과 주석까지 포함된 결과를 얻습니다."

rm -rf "$EVAL_DIR"
```

---

### 7.7 Phase 4 실습 체크리스트

- [ ] `backend/CLAUDE.md` 작성하고 `claude -p`로 차이 체험
- [ ] `backend/.claude/settings.json` 에서 allow/deny 설정
- [ ] hooks로 Edit 후 자동 빌드 설정 → 빌드 실패 시 자동 수정 확인
- [ ] plan 모드로 계획 먼저 → 확인 후 구현 패턴 체험
- [ ] `--allowedTools`로 읽기 전용 분석 실행
- [ ] handoff.md 생성하여 세션 간 인수인계 체험
- [ ] Before/After 비교 실험 (하네스 없이 vs 있을 때)
- [ ] 평가 스크립트로 정량적 차이 측정

### 7.8 Phase 4 핵심 깨달음

```
Phase 1-2: "LLM에게 도구를 주고 루프를 돌린다"
Phase 3:   "claude -p가 그걸 이미 다 해준다"
Phase 4:   "같은 claude -p라도 어떤 하네스 위에서 돌리느냐로 결과가 완전히 달라진다"

하네스 = CLAUDE.md + settings.json + hooks + plan.md + handoff.md

이 최소 구조만 갖추면,
Claude는 매번 같은 실수를 반복하지 않고
점점 더 예측 가능한 도구가 된다.
```

---

## 8. 프로젝트 진행 방법

### 8.1 단계별 진행 순서

```
Week 1: Phase 1 (LLM API 기초)
├── Day 1-2: Spring Boot 프로젝트 셋업 + OpenAI API 연동
├── Day 3-4: Next.js 프론트엔드 + 스트리밍 채팅 UI
└── Day 5: 통합 테스트 + 개념 정리

Week 2: Phase 2 (Tool Use)
├── Day 1-2: Tool 정의 + Agentic Loop 구현
├── Day 3-4: Tool Call 시각화 UI
└── Day 5: 다양한 시나리오 테스트 + Phase 1-2 개념 정리

Week 3: Phase 3 (Claude Code Harness) ← 핵심!
├── Day 1: claude -p 기본 사용법 실습
├── Day 2: 파이프 입력, JSON 출력, 도구 제한
├── Day 3: 자동화 스크립트 작성 (코드 리뷰, 테스트 생성)
├── Day 4: Spring Boot에서 CLI 호출 서비스 구현
└── Day 5: 프론트엔드 Harness UI 완성

Week 4: Phase 4 (하네스 설계 실습) ← 진짜 핵심!
├── Day 1: CLAUDE.md 작성 + Before/After 비교
├── Day 2: settings.json 권한 제어 + 권한 모드 실험
├── Day 3: Hooks 설정 + 자동 빌드/검증
├── Day 4: plan.md + handoff.md 패턴 + 전체 조립
└── Day 5: 평가 시스템으로 하네스 효과 정량 측정
```

### 8.2 Phase별 난이도와 소요시간

| Phase | 난이도 | 예상 소요 | 핵심 파악 포인트 |
|-------|--------|-----------|------------------|
| 1 | 쉬움 | 3-5일 | API 호출 패턴, SSE 스트리밍 |
| 2 | 중간 | 3-5일 | Tool Use 루프 = Agentic Loop의 본질 |
| 3 | 중간 | 5-7일 | **`claude -p`가 Phase 2를 대체함** → 이 깨달음이 핵심 |
| 4 | 어려움 | 5-7일 | **하네스 유무로 같은 모델의 결과가 달라진다** → 핵심 깨달음 |

### 8.3 핵심 학습 포인트 요약

```
Phase 1-2에서 배운 것:
  "LLM에게 도구를 주고 → 호출하면 → 결과를 돌려주고 → 반복한다"

Phase 3에서 깨닫는 것:
  "Claude Code가 이걸 이미 다 해준다!
   Read, Edit, Bash, Grep... 수십 개의 도구가 내장되어 있고,
   claude -p 한 줄이면 Agentic Loop가 자동 실행된다."

Phase 4에서 완성하는 것:
  "같은 claude -p라도 하네스(CLAUDE.md + settings.json + hooks)를
   갖추면 결과가 완전히 달라진다. 하네스 설계가 진짜 실력이다."
```

### 8.4 주의사항

1. **API 키 보안**: `.env`, `.env.local` 은 `.gitignore`에 추가
2. **비용 관리**: OpenAI API는 `gpt-4o-mini` 사용 (저렴), Claude Code는 Max 구독 포함
3. **CLI 경로**: `claude` 명령어가 PATH에 있는지 확인 (`which claude`)
4. **보안**: 프로덕션에서 CLI 호출 시 입력값 검증 필수 (Command Injection 주의)
5. **타임아웃**: Claude Code 작업은 오래 걸릴 수 있으므로 적절한 타임아웃 설정

---

## 부록: 빠른 시작 커맨드

```bash
# 0. 사전 확인
claude -p "hello"          # Claude Code 동작 확인
echo $OPENAI_API_KEY       # OpenAI 키 확인

# 1. 백엔드 시작
cd backend
export OPENAI_API_KEY=sk-...
./gradlew bootRun

# 2. 프론트엔드 시작 (새 터미널)
cd frontend
npm install
npm run dev

# 3. 브라우저에서 확인
# http://localhost:3000/chat       ← Phase 1: OpenAI 채팅
# http://localhost:3000/tools      ← Phase 2: Tool Use 데모
# http://localhost:3000/harness    ← Phase 3: Claude Code Harness
# http://localhost:3000/agent-sdk  ← Phase 4: Agent SDK

# 4. CLI Harness 테스트
cd harness-scripts
chmod +x *.sh
./01-basic-print.sh

# 5. 평가 시스템 실행
cd evaluation
python eval-runner.py
```
