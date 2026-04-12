package com.example.harness.controller;

import com.example.harness.service.OpenAiChatService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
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
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) {
        String reply = chatService.chat(request.message());
        return new ChatResponse(reply);
    }

    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamChat(@Valid @RequestBody ChatRequest request) {
        return chatService.streamChat(request.message());
    }

    // 메시지는 필수이며 최대 1000자까지 허용
    record ChatRequest(
            @NotBlank(message = "메시지는 비어있을 수 없습니다")
            @Size(max = 1000, message = "메시지는 1000자를 초과할 수 없습니다")
            String message
    ) {}

    record ChatResponse(String reply) {}
}
