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

    public String chat(String userMessage) {
        Prompt prompt = new Prompt(List.of(
            new SystemMessage("당신은 도움이 되는 프로그래밍 어시스턴트입니다. 한국어로 답변하세요."),
            new UserMessage(userMessage)
        ));
        ChatResponse response = chatModel.call(prompt);
        if (response == null || response.getResult() == null || response.getResult().getOutput() == null) {
            throw new RuntimeException("OpenAI 응답이 비어있습니다");
        }
        return response.getResult().getOutput().getText();
    }

    public Flux<String> streamChat(String userMessage) {
        Prompt prompt = new Prompt(List.of(
            new SystemMessage("당신은 도움이 되는 프로그래밍 어시스턴트입니다. 한국어로 답변하세요."),
            new UserMessage(userMessage)
        ));
        return chatModel.stream(prompt)
            .filter(chunk -> chunk.getResult() != null && chunk.getResult().getOutput() != null)
            .map(chunk -> {
                String content = chunk.getResult().getOutput().getText();
                return content != null ? content : "";
            })
            .filter(text -> !text.isEmpty());
    }
}
