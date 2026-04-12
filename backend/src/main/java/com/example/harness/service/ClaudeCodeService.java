package com.example.harness.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
public class ClaudeCodeService {

    // runInDirectory 전용 도구 화이트리스트 (runPrint/runWithInput은 도구 사용을 완전 차단)
    private static final Set<String> DIRECTORY_ALLOWED_TOOLS = Set.of(
            "Read", "Grep", "Glob"
    );

    private final Path allowedBaseDir;

    public ClaudeCodeService(@Value("${harness.allowed-base-dir}") String allowedBaseDirConfig) {
        Path resolved = Path.of(allowedBaseDirConfig).toAbsolutePath().normalize();
        if (!resolved.toFile().isDirectory()) {
            throw new IllegalStateException(
                    "harness.allowed-base-dir 경로가 존재하지 않습니다: " + resolved);
        }
        this.allowedBaseDir = resolved;
    }

    public String runPrint(String prompt) {
        try {
            // 비신뢰 입력 처리 시 도구 사용을 차단하여 프롬프트 인젝션 방어
            List<String> command = List.of("claude", "-p", prompt, "--allowedTools", "none");
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.redirectErrorStream(true);

            Process process = pb.start();

            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            }

            boolean finished = process.waitFor(120, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                throw new RuntimeException("Claude CLI timed out after 120 seconds");
            }
            if (process.exitValue() != 0) {
                throw new RuntimeException("Claude CLI 실행 실패 (exit code: " + process.exitValue() + ")");
            }

            return output.toString().trim();
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException("Claude CLI 실행 중 오류 발생", e);
        }
    }

    public String runWithInput(String input, String prompt) {
        try {
            // 비신뢰 입력 처리 시 도구 사용을 차단하여 프롬프트 인젝션 방어
            List<String> command = List.of("claude", "-p", prompt, "--allowedTools", "none");
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.redirectErrorStream(true);

            Process process = pb.start();

            // stdin 쓰기를 별도 스레드에서 수행하여 stdout 파이프 데드락 방지
            Thread stdinWriter = new Thread(() -> {
                try (OutputStream stdin = process.getOutputStream()) {
                    stdin.write(input.getBytes(StandardCharsets.UTF_8));
                    stdin.flush();
                } catch (IOException ignored) {
                }
            });
            stdinWriter.start();

            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            }

            stdinWriter.join(10_000);
            if (stdinWriter.isAlive()) {
                stdinWriter.interrupt();
            }

            boolean finished = process.waitFor(120, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                stdinWriter.interrupt();
                throw new RuntimeException("Claude CLI timed out after 120 seconds");
            }
            if (process.exitValue() != 0) {
                throw new RuntimeException("Claude CLI 실행 실패 (exit code: " + process.exitValue() + ")");
            }

            return output.toString().trim();
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException("Claude CLI 실행 중 오류 발생", e);
        }
    }

    public String runInDirectory(String workDir, String prompt, List<String> allowedTools) {
        // 작업 디렉터리 경로 조작 방지: 허용된 기본 디렉터리 하위만 접근 가능
        Path requestedPath = Path.of(workDir).toAbsolutePath().normalize();
        if (!requestedPath.startsWith(allowedBaseDir)) {
            throw new IllegalArgumentException("허용되지 않은 작업 디렉터리입니다");
        }
        if (!requestedPath.toFile().isDirectory()) {
            throw new IllegalArgumentException("존재하지 않는 디렉터리입니다");
        }

        List<String> command = new ArrayList<>();
        command.add("claude");
        command.add("-p");
        command.add(prompt);

        // 서버 화이트리스트에 있는 도구만 전달 (DIRECTORY_ALLOWED_TOOLS: Read, Grep, Glob)
        if (allowedTools != null && !allowedTools.isEmpty()) {
            List<String> safeTools = allowedTools.stream()
                    .filter(DIRECTORY_ALLOWED_TOOLS::contains)
                    .toList();
            if (!safeTools.isEmpty()) {
                command.add("--allowedTools");
                command.add(String.join(",", safeTools));
            }
        }

        try {
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.redirectErrorStream(true);
            pb.directory(requestedPath.toFile());

            Process process = pb.start();

            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            }

            boolean finished = process.waitFor(120, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                throw new RuntimeException("Claude CLI timed out after 120 seconds");
            }
            if (process.exitValue() != 0) {
                throw new RuntimeException("Claude CLI 실행 실패 (exit code: " + process.exitValue() + ")");
            }

            return output.toString().trim();
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException("Claude CLI 실행 중 오류 발생", e);
        }
    }
}
