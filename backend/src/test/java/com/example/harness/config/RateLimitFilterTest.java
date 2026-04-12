package com.example.harness.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.assertThat;

class RateLimitFilterTest {

    private RateLimitFilter filter;

    @BeforeEach
    void setUp() {
        filter = new RateLimitFilter();
    }

    @Test
    void 정상_요청은_통과한다() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/chat");
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        filter.doFilterInternal(request, response, chain);

        assertThat(response.getStatus()).isEqualTo(200);
    }

    @Test
    void 제한_초과시_429를_반환한다() throws Exception {
        for (int i = 0; i < 10; i++) {
            MockHttpServletRequest req = new MockHttpServletRequest("POST", "/api/chat");
            req.setRemoteAddr("192.168.1.1");
            filter.doFilterInternal(req, new MockHttpServletResponse(), new MockFilterChain());
        }

        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/chat");
        request.setRemoteAddr("192.168.1.1");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilterInternal(request, response, new MockFilterChain());

        assertThat(response.getStatus()).isEqualTo(429);
        assertThat(response.getContentAsString()).contains("요청 횟수를 초과했습니다");
    }

    @Test
    void OPTIONS_요청은_필터를_건너뛴다() {
        MockHttpServletRequest request = new MockHttpServletRequest("OPTIONS", "/api/chat");

        boolean shouldSkip = filter.shouldNotFilter(request);

        assertThat(shouldSkip).isTrue();
    }

    @Test
    void chat_경로는_필터링_대상이다() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/chat");
        assertThat(filter.shouldNotFilter(request)).isFalse();
    }

    @Test
    void chat_하위_경로도_필터링_대상이다() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/chat/stream");
        assertThat(filter.shouldNotFilter(request)).isFalse();
    }

    @Test
    void harness_경로는_필터링_대상이다() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/harness/run");
        assertThat(filter.shouldNotFilter(request)).isFalse();
    }

    @Test
    void tools_경로는_필터링_대상이다() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/tools/chat");
        assertThat(filter.shouldNotFilter(request)).isFalse();
    }

    @Test
    void chatbot_경로는_필터링하지_않는다() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/chatbot");
        assertThat(filter.shouldNotFilter(request)).isTrue();
    }

    @Test
    void 다른_API_경로는_필터링하지_않는다() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/health");
        assertThat(filter.shouldNotFilter(request)).isTrue();
    }

    @Test
    void 서로_다른_IP는_독립적으로_제한된다() throws Exception {
        for (int i = 0; i < 10; i++) {
            MockHttpServletRequest req = new MockHttpServletRequest("POST", "/api/chat");
            req.setRemoteAddr("10.0.0.1");
            filter.doFilterInternal(req, new MockHttpServletResponse(), new MockFilterChain());
        }

        // 다른 IP는 아직 제한되지 않음
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/chat");
        request.setRemoteAddr("10.0.0.2");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilterInternal(request, response, new MockFilterChain());

        assertThat(response.getStatus()).isEqualTo(200);
    }
}
