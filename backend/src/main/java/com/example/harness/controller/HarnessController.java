package com.example.harness.controller;

import com.example.harness.service.ClaudeCodeService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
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

    @PostMapping("/run")
    public HarnessResult run(@Valid @RequestBody HarnessRequest request) {
        String output = claudeCodeService.runPrint(request.prompt());
        return new HarnessResult(output, "run");
    }

    @PostMapping("/review")
    public HarnessResult review(@Valid @RequestBody ReviewRequest request) {
        String output = claudeCodeService.runWithInput(request.code(), request.prompt());
        return new HarnessResult(output, "review");
    }

    @PostMapping("/analyze")
    public HarnessResult analyze(@Valid @RequestBody AnalyzeRequest request) {
        String output = claudeCodeService.runInDirectory(
                request.workDir(), request.prompt(), request.allowedTools());
        return new HarnessResult(output, "analyze");
    }

    record HarnessRequest(
            @NotBlank(message = "프롬프트는 비어있을 수 없습니다")
            @Size(max = 2000, message = "프롬프트는 2000자를 초과할 수 없습니다")
            String prompt
    ) {}

    record HarnessResult(String output, String type) {}

    record ReviewRequest(
            @NotBlank(message = "코드는 비어있을 수 없습니다")
            @Size(max = 5000, message = "코드는 5000자를 초과할 수 없습니다")
            String code,
            @NotBlank(message = "프롬프트는 비어있을 수 없습니다")
            @Size(max = 2000, message = "프롬프트는 2000자를 초과할 수 없습니다")
            String prompt
    ) {}

    record AnalyzeRequest(
            @NotBlank(message = "작업 디렉터리는 비어있을 수 없습니다")
            @Size(max = 500, message = "작업 디렉터리 경로는 500자를 초과할 수 없습니다")
            String workDir,
            @NotBlank(message = "프롬프트는 비어있을 수 없습니다")
            @Size(max = 2000, message = "프롬프트는 2000자를 초과할 수 없습니다")
            String prompt,
            @Size(max = 10, message = "허용 도구는 최대 10개까지 지정할 수 있습니다")
            List<String> allowedTools
    ) {}
}
