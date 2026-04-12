package com.example.harness.service;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;
import org.springframework.stereotype.Service;

// 도구 호출 디스패처 — ObjectMapper로 JSON을 안전하게 생성
@Service
public class ToolDispatcher {

    private final ObjectMapper mapper;

    public ToolDispatcher(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    public String dispatch(String toolName, JsonNode input) {
        return switch (toolName) {
            case "get_weather" -> {
                String city = input.get("city").asText();
                ObjectNode node = mapper.createObjectNode();
                node.put("city", city);
                node.put("temperature", 22);
                node.put("condition", "맑음");
                node.put("humidity", 45);
                yield mapper.writeValueAsString(node);
            }
            case "calculate" -> {
                String expr = input.get("expression").asText();
                ObjectNode node = mapper.createObjectNode();
                node.put("expression", expr);
                node.put("result", "계산 완료 (데모)");
                yield mapper.writeValueAsString(node);
            }
            case "search_web" -> {
                String query = input.get("query").asText();
                ObjectNode node = mapper.createObjectNode();
                node.put("query", query);
                ArrayNode results = node.putArray("results");
                results.add("결과1: 관련 정보");
                results.add("결과2: 추가 정보");
                yield mapper.writeValueAsString(node);
            }
            default -> {
                ObjectNode node = mapper.createObjectNode();
                node.put("error", "알 수 없는 도구: " + toolName);
                yield mapper.writeValueAsString(node);
            }
        };
    }
}
