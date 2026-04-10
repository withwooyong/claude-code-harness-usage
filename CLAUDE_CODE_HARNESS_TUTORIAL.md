# Claude Code Harness 프로그래밍 학습 프로젝트

## 목차

1. [개요 - Claude Code Harness란?](#1-개요)
2. [학습 요구사항 도출](#2-학습-요구사항-도출)
3. [프로젝트 구조](#3-프로젝트-구조)
4. [Phase 1 - 기초: LLM API 연동 (OpenAI)](#4-phase-1---기초-llm-api-연동-openai)
5. [Phase 2 - 중급: Tool Use & Agentic Loop (OpenAI)](#5-phase-2---중급-tool-use--agentic-loop-openai)
6. [Phase 3 - 핵심: Claude Code CLI Harness](#6-phase-3---핵심-claude-code-cli-harness)
7. [Phase 4 - 실전: Claude Agent SDK & 평가 시스템](#7-phase-4---실전-claude-agent-sdk--평가-시스템)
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
| Phase 4 | Agent SDK & 평가 시스템 | SDK, Hooks, 세션, 평가 | **Claude Agent SDK** |

### 2.2 기술 스택

**프론트엔드 (Next.js)**
- Next.js 14+ (App Router)
- TypeScript
- Tailwind CSS
- Server-Sent Events (SSE) 클라이언트

**백엔드 (Spring Boot)**
- Java 17+
- Spring Boot 3.x
- Spring AI (OpenAI 통합) ← Phase 1-2
- ProcessBuilder (Claude Code CLI 호출) ← Phase 3
- WebFlux (스트리밍용)

### 2.3 사전 준비사항

- [ ] Node.js 18+ 설치
- [ ] Java 17+ & Maven/Gradle 설치
- [ ] OpenAI API 키 보유 (Phase 1-2 용)
- [ ] Claude Code CLI 설치 (`npm install -g @anthropic-ai/claude-code`)
- [ ] Claude Max 구독 활성화 (Phase 3-4 용)
- [ ] `claude` 명령어 동작 확인 (`claude -p "hello"`)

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
│   └── pom.xml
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
  -d type=maven-project \
  -d language=java \
  -d bootVersion=3.3.0 \
  -d baseDir=backend \
  -d groupId=com.example \
  -d artifactId=harness \
  -o backend.zip && unzip backend.zip
```

#### Step 2: Spring AI OpenAI 의존성

**`pom.xml`**:
```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.ai</groupId>
            <artifactId>spring-ai-bom</artifactId>
            <version>1.0.0</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>

<dependencies>
    <!-- Spring AI OpenAI -->
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-openai-spring-boot-starter</artifactId>
    </dependency>
</dependencies>

<repositories>
    <repository>
        <id>spring-milestones</id>
        <url>https://repo.spring.io/milestone</url>
    </repository>
</repositories>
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
- [ ] Spring Boot 서버 실행 (`mvn spring-boot:run`)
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
cat pom.xml | claude -p "이 빌드 파일의 의존성을 분석해줘"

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

## 7. Phase 4 - 실전: Claude Agent SDK & 평가 시스템

### 학습 목표
- Claude Agent SDK로 프로덕션급 에이전트 구축
- Hooks로 도구 실행 감시/제어
- 세션 관리로 맥락 유지
- 평가(Eval) 시스템으로 에이전트 품질 측정

> **Claude Agent SDK**는 `claude -p`보다 더 세밀한 제어가 가능합니다.
> Max 구독으로 사용 가능하며, Python/TypeScript에서 라이브러리로 호출합니다.

---

### 7.1 Agent SDK 설치

```bash
# Python
pip install claude-agent-sdk

# TypeScript
npm install @anthropic-ai/claude-agent-sdk
```

### 7.2 기본 사용법

**Python:**
```python
import asyncio
from claude_agent_sdk import query, ClaudeAgentOptions

async def basic_query():
    """기본 질의"""
    async for message in query(
        prompt="현재 디렉토리의 파일 목록을 보여줘",
        options=ClaudeAgentOptions(
            allowed_tools=["Bash", "Glob"],
            permission_mode="acceptEdits"
        ),
    ):
        if hasattr(message, "result"):
            print(message.result)

asyncio.run(basic_query())
```

**TypeScript:**
```typescript
import { query } from "@anthropic-ai/claude-agent-sdk";

for await (const message of query({
  prompt: "현재 디렉토리의 파일 목록을 보여줘",
  options: {
    allowedTools: ["Bash", "Glob"],
    permissionMode: "acceptEdits",
  },
})) {
  if ("result" in message) {
    console.log(message.result);
  }
}
```

### 7.3 Hooks: 도구 실행 감시/제어

```python
import asyncio
from claude_agent_sdk import query, ClaudeAgentOptions, HookMatcher

async def audit_hook(input_data, tool_use_id, context):
    """모든 파일 수정을 감시하는 Hook"""
    file_path = input_data.get("tool_input", {}).get("file_path", "unknown")
    print(f"  [AUDIT] 파일 수정 감지: {file_path}")
    # return {} → 허용
    # return {"decision": "deny", "reason": "..."} → 거부
    return {}

async def run_with_hooks():
    async for message in query(
        prompt="README.md 파일을 업데이트해줘",
        options=ClaudeAgentOptions(
            permission_mode="acceptEdits",
            hooks={
                "PostToolUse": [
                    HookMatcher(
                        matcher="Edit|Write",  # Edit, Write 도구만 감시
                        hooks=[audit_hook]
                    )
                ]
            },
        ),
    ):
        if hasattr(message, "result"):
            print(f"\n결과: {message.result}")

asyncio.run(run_with_hooks())
```

### 7.4 세션 관리: 맥락 유지

```python
import asyncio
from claude_agent_sdk import query, ClaudeAgentOptions, SystemMessage

async def multi_step_session():
    """여러 단계에 걸쳐 맥락을 유지하는 세션"""
    session_id = None

    # Step 1: 프로젝트 구조 파악
    print("=== Step 1: 프로젝트 분석 ===")
    async for message in query(
        prompt="이 프로젝트의 구조를 파악하고 주요 파일을 설명해줘",
        options=ClaudeAgentOptions(
            allowed_tools=["Read", "Glob", "Grep"],
        ),
    ):
        if isinstance(message, SystemMessage) and message.subtype == "init":
            session_id = message.data["session_id"]
            print(f"  세션 ID: {session_id}")
        if hasattr(message, "result"):
            print(f"  {message.result[:200]}...")

    # Step 2: 같은 세션에서 계속 (맥락 유지!)
    print("\n=== Step 2: 보안 분석 ===")
    async for message in query(
        prompt="방금 분석한 프로젝트에서 보안 취약점을 찾아줘",
        options=ClaudeAgentOptions(
            resume=session_id,  # 이전 세션 이어서
            allowed_tools=["Read", "Grep"],
        ),
    ):
        if hasattr(message, "result"):
            print(f"  {message.result[:200]}...")

    # Step 3: 이슈 수정
    print("\n=== Step 3: 수정 적용 ===")
    async for message in query(
        prompt="발견된 보안 이슈를 수정해줘",
        options=ClaudeAgentOptions(
            resume=session_id,
            permission_mode="acceptEdits",
        ),
    ):
        if hasattr(message, "result"):
            print(f"  {message.result[:200]}...")

asyncio.run(multi_step_session())
```

### 7.5 평가(Evaluation) 시스템

**`harness-scripts/evaluation/eval-runner.py`**:
```python
"""
Claude Code Harness 평가 시스템

테스트 케이스를 정의하고, Claude Code가 올바르게 해결하는지 평가합니다.
Max 구독으로 실행 가능합니다.
"""

import asyncio
import json
import tempfile
import subprocess
from dataclasses import dataclass, field
from pathlib import Path
from datetime import datetime

@dataclass
class TestCase:
    name: str
    description: str
    setup_files: dict[str, str]     # {파일명: 내용}
    prompt: str                      # Claude에게 줄 지시
    expected_files: dict[str, str]  # {파일명: 포함되어야 할 문자열}
    expected_keywords: list[str]    # 응답에 포함되어야 할 키워드

@dataclass
class EvalResult:
    test_name: str
    passed: bool
    duration_sec: float
    file_checks: dict[str, bool] = field(default_factory=dict)
    keyword_checks: dict[str, bool] = field(default_factory=dict)
    output: str = ""
    error: str = ""


# ========== 테스트 케이스 정의 ==========

TEST_CASES = [
    TestCase(
        name="bug_fix_simple",
        description="간단한 파이썬 버그 수정",
        setup_files={
            "calculator.py": """
def add(a, b):
    return a - b  # BUG: 빼기가 아니라 더하기여야 함

def multiply(a, b):
    return a * b
""",
        },
        prompt="calculator.py의 add 함수에 버그가 있어. 찾아서 수정해줘.",
        expected_files={"calculator.py": "return a + b"},
        expected_keywords=["수정", "add"],
    ),

    TestCase(
        name="file_creation",
        description="새 파일 생성",
        setup_files={},
        prompt="hello.py 파일을 만들어줘. print('Hello, World!')를 포함해야 해.",
        expected_files={"hello.py": "Hello, World!"},
        expected_keywords=[],
    ),

    TestCase(
        name="code_analysis_readonly",
        description="읽기 전용 코드 분석",
        setup_files={
            "app.py": """
import os
password = "admin123"  # 하드코딩된 비밀번호
DB_URL = os.getenv("DATABASE_URL", "postgresql://root:root@localhost/db")

def login(user, pw):
    if pw == password:
        return True
    return False
""",
        },
        prompt="app.py의 보안 이슈를 분석해줘. 수정은 하지 말고 분석만 해줘.",
        expected_files={},
        expected_keywords=["password", "하드코딩"],
    ),
]


# ========== 실행 엔진 ==========

def run_test_case(test_case: TestCase) -> EvalResult:
    """단일 테스트 케이스를 claude -p로 실행"""
    start = datetime.now()

    with tempfile.TemporaryDirectory() as tmpdir:
        # 파일 셋업
        for filename, content in test_case.setup_files.items():
            filepath = Path(tmpdir) / filename
            filepath.parent.mkdir(parents=True, exist_ok=True)
            filepath.write_text(content)

        # claude -p 실행
        try:
            cmd = [
                "claude", "-p",
                "--max-turns", "10",
                "--permission-mode", "acceptEdits",
                test_case.prompt,
            ]

            result = subprocess.run(
                cmd,
                cwd=tmpdir,
                capture_output=True,
                text=True,
                timeout=120,
            )
            output = result.stdout
            error = result.stderr

        except subprocess.TimeoutExpired:
            return EvalResult(
                test_name=test_case.name,
                passed=False,
                duration_sec=(datetime.now() - start).total_seconds(),
                error="타임아웃 (120초)",
            )
        except Exception as e:
            return EvalResult(
                test_name=test_case.name,
                passed=False,
                duration_sec=(datetime.now() - start).total_seconds(),
                error=str(e),
            )

        # 파일 검증
        file_checks = {}
        for filename, expected_substr in test_case.expected_files.items():
            filepath = Path(tmpdir) / filename
            if filepath.exists():
                content = filepath.read_text()
                file_checks[filename] = expected_substr in content
            else:
                file_checks[filename] = False

        # 키워드 검증
        keyword_checks = {}
        output_lower = output.lower()
        for keyword in test_case.expected_keywords:
            keyword_checks[keyword] = keyword.lower() in output_lower

        # 종합 판정
        all_files_ok = all(file_checks.values()) if file_checks else True
        all_keywords_ok = all(keyword_checks.values()) if keyword_checks else True
        passed = all_files_ok and all_keywords_ok

        duration = (datetime.now() - start).total_seconds()

        return EvalResult(
            test_name=test_case.name,
            passed=passed,
            duration_sec=duration,
            file_checks=file_checks,
            keyword_checks=keyword_checks,
            output=output[:500],
            error=error[:200] if error else "",
        )


def run_all_evals():
    """전체 평가 실행"""
    print("=" * 60)
    print("  Claude Code Harness 평가 시스템")
    print("  (claude -p 사용, Max 구독으로 실행)")
    print("=" * 60)

    results: list[EvalResult] = []

    for i, tc in enumerate(TEST_CASES, 1):
        print(f"\n[{i}/{len(TEST_CASES)}] {tc.name}: {tc.description}")
        result = run_test_case(tc)
        results.append(result)

        status = "PASS" if result.passed else "FAIL"
        print(f"  결과: {status} ({result.duration_sec:.1f}초)")

        if result.error:
            print(f"  오류: {result.error}")
        for fname, ok in result.file_checks.items():
            print(f"  파일 {fname}: {'OK' if ok else 'FAIL'}")
        for kw, ok in result.keyword_checks.items():
            print(f"  키워드 '{kw}': {'OK' if ok else 'FAIL'}")

    # 요약
    total = len(results)
    passed = sum(1 for r in results if r.passed)
    total_time = sum(r.duration_sec for r in results)

    print(f"\n{'=' * 60}")
    print(f"  결과: {passed}/{total} 통과 ({passed/total*100:.0f}%)")
    print(f"  총 소요시간: {total_time:.1f}초")
    print(f"{'=' * 60}")

    # JSON 리포트
    report = {
        "timestamp": datetime.now().isoformat(),
        "total": total,
        "passed": passed,
        "pass_rate": f"{passed/total*100:.0f}%",
        "total_duration_sec": round(total_time, 1),
        "results": [
            {
                "name": r.test_name,
                "passed": r.passed,
                "duration_sec": round(r.duration_sec, 1),
                "file_checks": r.file_checks,
                "keyword_checks": r.keyword_checks,
                "error": r.error or None,
            }
            for r in results
        ],
    }

    report_path = Path("eval-report.json")
    report_path.write_text(json.dumps(report, ensure_ascii=False, indent=2))
    print(f"\n리포트 저장: {report_path}")


if __name__ == "__main__":
    run_all_evals()
```

### 7.6 Phase 4 실습 체크리스트

- [ ] Agent SDK 설치 (`pip install claude-agent-sdk`)
- [ ] 기본 query 실행 테스트
- [ ] Hooks로 파일 수정 감시 테스트
- [ ] 세션 관리로 다단계 작업 실행
- [ ] 평가 시스템 실행 (`python eval-runner.py`)
- [ ] 테스트 케이스 추가하여 평가 확장
- [ ] 합격률 확인 및 프롬프트 최적화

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

Week 4: Phase 4 (Agent SDK & 평가)
├── Day 1-2: Agent SDK 기본 + Hooks + 세션
├── Day 3-4: 평가 시스템 구축 + 테스트 케이스 작성
└── Day 5: 전체 복습 + 실전 프로젝트에 적용
```

### 8.2 Phase별 난이도와 소요시간

| Phase | 난이도 | 예상 소요 | 핵심 파악 포인트 |
|-------|--------|-----------|------------------|
| 1 | 쉬움 | 3-5일 | API 호출 패턴, SSE 스트리밍 |
| 2 | 중간 | 3-5일 | Tool Use 루프 = Agentic Loop의 본질 |
| 3 | 중간 | 5-7일 | **`claude -p`가 Phase 2를 대체함** → 이 깨달음이 핵심 |
| 4 | 어려움 | 5-7일 | SDK로 세밀한 제어, 평가로 품질 보장 |

### 8.3 핵심 학습 포인트 요약

```
Phase 1-2에서 배운 것:
  "LLM에게 도구를 주고 → 호출하면 → 결과를 돌려주고 → 반복한다"

Phase 3에서 깨닫는 것:
  "Claude Code가 이걸 이미 다 해준다!
   Read, Edit, Bash, Grep... 수십 개의 도구가 내장되어 있고,
   claude -p 한 줄이면 Agentic Loop가 자동 실행된다."

Phase 4에서 완성하는 것:
  "Agent SDK로 더 세밀하게 제어하고,
   평가 시스템으로 품질을 보장한다."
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
mvn spring-boot:run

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
