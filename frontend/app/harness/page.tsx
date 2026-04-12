"use client";

import { useState } from "react";
import Link from "next/link";
import { motion, AnimatePresence } from "motion/react";

type Mode = "prompt" | "review" | "analyze";

const MODES: { id: Mode; label: string }[] = [
  { id: "prompt", label: "프롬프트" },
  { id: "review", label: "코드 리뷰" },
  { id: "analyze", label: "프로젝트 분석" },
];

export default function HarnessPage() {
  const [mode, setMode] = useState<Mode>("prompt");
  const [prompt, setPrompt] = useState("");
  const [code, setCode] = useState("");
  const [workDir, setWorkDir] = useState("");
  const [result, setResult] = useState("");
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState("");

  async function handleRun() {
    if (!prompt.trim() || isLoading) return;
    setIsLoading(true);
    setResult("");
    setError("");

    try {
      let url = "";
      let body: Record<string, unknown> = {};

      if (mode === "prompt") {
        url = "http://localhost:8080/api/harness/run";
        body = { prompt };
      } else if (mode === "review") {
        url = "http://localhost:8080/api/harness/review";
        body = { code, prompt };
      } else {
        url = "http://localhost:8080/api/harness/analyze";
        body = {
          workDir,
          prompt,
          allowedTools: ["Read", "Glob", "Grep"],
        };
      }

      const res = await fetch(url, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(body),
      });

      if (!res.ok) {
        throw new Error(`HTTP ${res.status}: ${res.statusText}`);
      }

      const data = await res.json();
      setResult(
        typeof data === "string"
          ? data
          : data.result ?? data.output ?? JSON.stringify(data, null, 2)
      );
    } catch (err) {
      setError(err instanceof Error ? err.message : "알 수 없는 오류가 발생했습니다.");
    } finally {
      setIsLoading(false);
    }
  }

  return (
    <div className="min-h-screen flex flex-col max-w-4xl mx-auto px-6 py-8">
      {/* Header */}
      <motion.div
        initial={{ opacity: 0, y: -16 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.4 }}
        className="flex items-start gap-4 mb-8"
      >
        <Link
          href="/"
          className="mt-1 text-[var(--muted)] hover:text-[var(--foreground)] transition-colors"
        >
          <svg
            className="w-5 h-5"
            fill="none"
            viewBox="0 0 24 24"
            stroke="currentColor"
            strokeWidth={2}
          >
            <path strokeLinecap="round" strokeLinejoin="round" d="M15 19l-7-7 7-7" />
          </svg>
        </Link>
        <div>
          <h1 className="text-2xl font-bold text-[var(--foreground)] leading-tight">
            Phase 3: Claude Code Harness
          </h1>
          <p className="text-sm text-[var(--muted)] mt-1">
            claude -p CLI를 통해 파일 읽기, 코드 리뷰, 프로젝트 분석을 자동화합니다
          </p>
        </div>
      </motion.div>

      {/* Mode Tabs */}
      <motion.div
        initial={{ opacity: 0, y: 8 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.4, delay: 0.1 }}
        className="flex gap-1 p-1 rounded-xl bg-[var(--surface)] mb-6 w-fit"
      >
        {MODES.map((m) => (
          <button
            key={m.id}
            onClick={() => {
              setMode(m.id);
              setResult("");
              setError("");
            }}
            className={`px-4 py-2 rounded-lg text-sm font-medium transition-all duration-200 ${
              mode === m.id
                ? "bg-[var(--card)] text-[var(--accent)] shadow-sm border border-[var(--card-border)]"
                : "text-[var(--muted)] hover:text-[var(--foreground)]"
            }`}
          >
            {m.label}
          </button>
        ))}
      </motion.div>

      {/* Input Area */}
      <motion.div
        initial={{ opacity: 0, y: 8 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.4, delay: 0.2 }}
        className="flex flex-col gap-4 mb-6"
      >
        <AnimatePresence mode="wait">
          {mode === "review" && (
            <motion.div
              key="code-input"
              initial={{ opacity: 0, height: 0 }}
              animate={{ opacity: 1, height: "auto" }}
              exit={{ opacity: 0, height: 0 }}
              transition={{ duration: 0.25 }}
              className="overflow-hidden"
            >
              <label className="block text-sm font-medium text-[var(--foreground)] mb-2">
                코드
              </label>
              <textarea
                value={code}
                onChange={(e) => setCode(e.target.value)}
                placeholder="리뷰할 코드를 붙여넣으세요..."
                rows={8}
                className="w-full px-4 py-3 rounded-xl border border-[var(--card-border)] bg-[var(--code-bg)] text-[var(--code-text)] text-sm font-mono placeholder:text-[#585b70] focus:outline-none focus:ring-2 focus:ring-[var(--accent)] focus:border-transparent resize-y transition-shadow"
              />
            </motion.div>
          )}

          {mode === "analyze" && (
            <motion.div
              key="workdir-input"
              initial={{ opacity: 0, height: 0 }}
              animate={{ opacity: 1, height: "auto" }}
              exit={{ opacity: 0, height: 0 }}
              transition={{ duration: 0.25 }}
              className="overflow-hidden"
            >
              <label className="block text-sm font-medium text-[var(--foreground)] mb-2">
                디렉토리 경로
              </label>
              <input
                type="text"
                value={workDir}
                onChange={(e) => setWorkDir(e.target.value)}
                placeholder="/Users/username/my-project"
                className="w-full h-11 px-4 rounded-xl border border-[var(--card-border)] bg-[var(--card)] text-[var(--foreground)] text-sm font-mono placeholder:text-[var(--muted)] focus:outline-none focus:ring-2 focus:ring-[var(--accent)] focus:border-transparent transition-shadow"
              />
            </motion.div>
          )}
        </AnimatePresence>

        <div>
          <label className="block text-sm font-medium text-[var(--foreground)] mb-2">
            프롬프트
          </label>
          <textarea
            value={prompt}
            onChange={(e) => setPrompt(e.target.value)}
            placeholder={
              mode === "prompt"
                ? "Claude에게 요청할 내용을 입력하세요..."
                : mode === "review"
                ? "코드 리뷰 요청사항을 입력하세요..."
                : "프로젝트 분석 요청사항을 입력하세요..."
            }
            rows={4}
            className="w-full px-4 py-3 rounded-xl border border-[var(--card-border)] bg-[var(--card)] text-[var(--foreground)] text-sm placeholder:text-[var(--muted)] focus:outline-none focus:ring-2 focus:ring-[var(--accent)] focus:border-transparent resize-y transition-shadow"
          />
        </div>

        <div className="flex justify-end">
          <button
            onClick={handleRun}
            disabled={isLoading || !prompt.trim()}
            className="inline-flex items-center gap-2 h-11 px-6 rounded-xl bg-[var(--accent)] hover:bg-[var(--accent-hover)] text-white text-sm font-medium disabled:opacity-40 disabled:cursor-not-allowed transition-colors"
          >
            {isLoading ? (
              <>
                <svg className="w-4 h-4 animate-spin" fill="none" viewBox="0 0 24 24">
                  <circle
                    className="opacity-25"
                    cx="12"
                    cy="12"
                    r="10"
                    stroke="currentColor"
                    strokeWidth="4"
                  />
                  <path
                    className="opacity-75"
                    fill="currentColor"
                    d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z"
                  />
                </svg>
                실행 중...
              </>
            ) : (
              <>
                <svg
                  className="w-4 h-4"
                  fill="none"
                  viewBox="0 0 24 24"
                  stroke="currentColor"
                  strokeWidth={2}
                >
                  <path
                    strokeLinecap="round"
                    strokeLinejoin="round"
                    d="M5.25 5.653c0-.856.917-1.398 1.667-.986l11.54 6.348a1.125 1.125 0 010 1.971l-11.54 6.347a1.125 1.125 0 01-1.667-.985V5.653z"
                  />
                </svg>
                실행
              </>
            )}
          </button>
        </div>
      </motion.div>

      {/* Result Area */}
      <AnimatePresence>
        {(result || error) && (
          <motion.div
            initial={{ opacity: 0, y: 12 }}
            animate={{ opacity: 1, y: 0 }}
            exit={{ opacity: 0, y: 12 }}
            transition={{ duration: 0.3 }}
          >
            <div className="flex items-center gap-2 mb-2">
              <span className="text-sm font-medium text-[var(--foreground)]">결과</span>
              {error && (
                <span className="text-xs px-2 py-0.5 rounded-full bg-red-100 text-red-600 font-medium">
                  오류
                </span>
              )}
            </div>
            <div className="rounded-xl bg-[var(--code-bg)] text-[var(--code-text)] p-5 font-mono text-sm leading-relaxed overflow-auto max-h-96">
              {error ? (
                <pre className="whitespace-pre-wrap text-red-400">{error}</pre>
              ) : (
                <pre className="whitespace-pre-wrap">{result}</pre>
              )}
            </div>
          </motion.div>
        )}
      </AnimatePresence>
    </div>
  );
}
