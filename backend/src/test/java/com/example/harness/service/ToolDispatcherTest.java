package com.example.harness.service;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ToolDispatcherTest {

    private ToolDispatcher dispatcher;
    private ObjectMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new ObjectMapper();
        dispatcher = new ToolDispatcher(mapper);
    }

    @Test
    void 날씨_도구는_올바른_JSON을_반환한다() throws Exception {
        JsonNode input = mapper.readTree("{\"city\":\"서울\"}");

        String result = dispatcher.dispatch("get_weather", input);

        JsonNode resultNode = mapper.readTree(result);
        assertThat(resultNode.get("city").asText()).isEqualTo("서울");
        assertThat(resultNode.get("temperature").asInt()).isEqualTo(22);
        assertThat(resultNode.get("condition").asText()).isEqualTo("맑음");
    }

    @Test
    void 계산_도구는_올바른_JSON을_반환한다() throws Exception {
        JsonNode input = mapper.readTree("{\"expression\":\"1+1\"}");

        String result = dispatcher.dispatch("calculate", input);

        JsonNode resultNode = mapper.readTree(result);
        assertThat(resultNode.get("expression").asText()).isEqualTo("1+1");
        assertThat(resultNode.get("result").asText()).contains("계산 완료");
    }

    @Test
    void 검색_도구는_배열_결과를_반환한다() throws Exception {
        JsonNode input = mapper.readTree("{\"query\":\"Claude Code\"}");

        String result = dispatcher.dispatch("search_web", input);

        JsonNode resultNode = mapper.readTree(result);
        assertThat(resultNode.get("query").asText()).isEqualTo("Claude Code");
        assertThat(resultNode.get("results").size()).isEqualTo(2);
    }

    @Test
    void 알_수_없는_도구는_에러_JSON을_반환한다() {
        JsonNode input = mapper.createObjectNode();

        String result = dispatcher.dispatch("unknown_tool", input);

        assertThat(result).contains("알 수 없는 도구");
        assertThat(result).contains("unknown_tool");
    }

    @Test
    void JSON_인젝션_시도는_이스케이프_된다() throws Exception {
        JsonNode input = mapper.readTree("{\"city\":\"\\\",\\\"injected\\\":\\\"true\"}");

        String result = dispatcher.dispatch("get_weather", input);

        JsonNode resultNode = mapper.readTree(result);
        // ObjectMapper가 자동으로 이스케이프하므로 유효한 JSON이 반환됨
        assertThat(resultNode.get("city").asText()).contains("injected");
        assertThat(resultNode.get("temperature").asInt()).isEqualTo(22);
    }
}
