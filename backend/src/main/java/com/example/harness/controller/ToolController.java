package com.example.harness.controller;

import com.example.harness.service.ToolDispatcher;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/tools")
@CrossOrigin(origins = "http://localhost:3000")
public class ToolController {

    private final WebClient webClient;
    private final ObjectMapper mapper;
    private final ToolDispatcher toolDispatcher;

    public ToolController(
            WebClient.Builder builder,
            @Value("${spring.ai.openai.api-key}") String apiKey,
            ObjectMapper mapper,
            ToolDispatcher toolDispatcher) {
        this.webClient = builder
            .baseUrl("https://api.openai.com")
            .defaultHeader("Authorization", "Bearer " + apiKey)
            .defaultHeader("Content-Type", "application/json")
            .build();
        this.mapper = mapper;
        this.toolDispatcher = toolDispatcher;
    }

    @PostMapping("/chat")
    public AgentResult chat(@Valid @RequestBody ChatRequest request) {
        return runAgenticLoop(request.message());
    }

    private AgentResult runAgenticLoop(String userMessage) {
        ArrayNode tools = mapper.createArrayNode();
        tools.add(createTool("get_weather",
            "특정 도시의 현재 날씨 정보를 조회합니다",
            "{\"type\":\"object\",\"properties\":{\"city\":{\"type\":\"string\",\"description\":\"도시 이름\"}},\"required\":[\"city\"]}"));
        tools.add(createTool("calculate",
            "수학 계산을 수행합니다",
            "{\"type\":\"object\",\"properties\":{\"expression\":{\"type\":\"string\",\"description\":\"계산할 수식\"}},\"required\":[\"expression\"]}"));
        tools.add(createTool("search_web",
            "웹에서 정보를 검색합니다",
            "{\"type\":\"object\",\"properties\":{\"query\":{\"type\":\"string\",\"description\":\"검색 쿼리\"}},\"required\":[\"query\"]}"));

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
                .timeout(Duration.ofSeconds(30))
                .block();

            JsonNode response = mapper.readTree(responseJson);
            JsonNode choices = response.get("choices");
            if (choices == null || choices.isEmpty()) {
                throw new RuntimeException("OpenAI API 응답에 choices가 없습니다");
            }
            JsonNode choice = choices.get(0);
            String finishReason = choice.get("finish_reason").asText();
            JsonNode message = choice.get("message");

            messages.add(message);

            if ("stop".equals(finishReason)) {
                JsonNode contentNode = message.get("content");
                finalResponse = (contentNode != null && !contentNode.isNull())
                        ? contentNode.asText() : "";
                break;
            }

            if ("tool_calls".equals(finishReason)) {
                JsonNode toolCalls = message.get("tool_calls");

                for (JsonNode toolCall : toolCalls) {
                    String toolName = toolCall.get("function").get("name").asText();
                    String toolArgs = toolCall.get("function").get("arguments").asText();
                    String toolCallId = toolCall.get("id").asText();

                    JsonNode argsNode = mapper.readTree(toolArgs);
                    String result = toolDispatcher.dispatch(toolName, argsNode);

                    toolCallHistory.add(new ToolCallRecord(
                        i + 1, toolName, toolArgs, result
                    ));

                    messages.add(mapper.createObjectNode()
                        .put("role", "tool")
                        .put("tool_call_id", toolCallId)
                        .put("content", result));
                }
            }
        }

        if (finalResponse.isEmpty()) {
            throw new RuntimeException("에이전트 루프가 최대 반복 횟수에 도달했습니다");
        }

        return new AgentResult(finalResponse, toolCallHistory);
    }

    private ObjectNode createTool(String name, String description, String parametersJson) {
        ObjectNode tool = mapper.createObjectNode();
        tool.put("type", "function");
        ObjectNode function = tool.putObject("function");
        function.put("name", name);
        function.put("description", description);
        function.set("parameters", mapper.readTree(parametersJson));
        return tool;
    }

    record ChatRequest(
            @NotBlank(message = "메시지는 비어있을 수 없습니다")
            @Size(max = 1000, message = "메시지는 1000자를 초과할 수 없습니다")
            String message
    ) {}
    record ToolCallRecord(int step, String toolName, String input, String result) {}
    record AgentResult(String response, List<ToolCallRecord> toolCalls) {}
}
