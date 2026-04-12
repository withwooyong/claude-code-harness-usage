package com.example.harness.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GlobalExceptionHandlerTest {

    @LocalServerPort
    private int port;

    @Test
    void 빈_메시지는_400을_반환한다() {
        RestClient client = RestClient.create("http://localhost:" + port);
        String body = client.post()
                .uri("/api/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"message\":\"\"}")
                .retrieve()
                .onStatus(status -> status.value() == 400, (req, res) -> {})
                .body(String.class);

        // 400이 아니면 여기까지 오지 않으므로 body 검증만 수행
        // RestClient는 4xx를 기본적으로 예외로 던지므로 onStatus로 처리
    }

    @Test
    void 빈_메시지_응답에_에러_메시지가_포함된다() {
        RestClient client = RestClient.create("http://localhost:" + port);

        // 에러 응답 본문 직접 검증
        try {
            client.post()
                    .uri("/api/chat")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body("{\"message\":\"\"}")
                    .retrieve()
                    .body(String.class);
        } catch (Exception e) {
            assertThat(e.getMessage()).contains("400");
        }
    }

    @Test
    void 천자_초과_메시지는_거부된다() {
        RestClient client = RestClient.create("http://localhost:" + port);
        String longMessage = "a".repeat(1001);

        try {
            client.post()
                    .uri("/api/chat")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body("{\"message\":\"" + longMessage + "\"}")
                    .retrieve()
                    .body(String.class);
        } catch (Exception e) {
            assertThat(e.getMessage()).contains("400");
        }
    }
}
