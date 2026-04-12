"use client";

import { useState } from "react";
import Link from "next/link";
import { motion, AnimatePresence } from "motion/react";

interface ToolCall {
  step: number;
  toolName: string;
  input: string;
  result: string;
}

interface AgentResult {
  response: string;
  toolCalls: ToolCall[];
}

export default function ToolsPage() {
  const [input, setInput] = useState("");
  const [result, setResult] = useState<AgentResult | null>(null);
  const [loading, setLoading] = useState(false);

  async function handleRun() {
    if (!input.trim()) return;
    setLoading(true);
    setResult(null);

    try {
      const res = await fetch("http://localhost:8080/api/tools/chat", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ message: input }),
      });
      setResult(await res.json());
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="max-w-5xl mx-auto px-6 py-6">
      {/* Header */}
      <div className="flex items-center gap-4 mb-8">
        <Link
          href="/"
          className="text-[var(--muted)] hover:text-[var(--foreground)] transition-colors"
        >
          <svg className="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
            <path strokeLinecap="round" strokeLinejoin="round" d="M15 19l-7-7 7-7" />
          </svg>
        </Link>
        <div>
          <h1 className="text-lg font-semibold text-[var(--foreground)]">
            Phase 2: Tool Use &amp; Agentic Loop
          </h1>
          <p className="text-xs text-[var(--muted)]">
            LLM이 도구를 선택하고, 결과를 받아 다시 추론하는 과정을 관찰합니다
          </p>
        </div>
      </div>

      {/* Input */}
      <div className="flex gap-3 mb-8">
        <input
          className="flex-1 h-11 px-4 rounded-xl border border-[var(--card-border)] bg-[var(--card)] text-[var(--foreground)] text-sm placeholder:text-[var(--muted)] focus:outline-none focus:ring-2 focus:ring-[var(--accent)] focus:border-transparent transition-shadow"
          value={input}
          onChange={(e) => setInput(e.target.value)}
          onKeyDown={(e) => e.key === "Enter" && handleRun()}
          placeholder="예: 서울 날씨 알려줘 / 123 * 456 계산해줘"
          disabled={loading}
        />
        <button
          onClick={handleRun}
          disabled={loading}
          className="h-11 px-6 rounded-xl bg-[var(--accent)] hover:bg-[var(--accent-hover)] text-white text-sm font-medium disabled:opacity-40 disabled:cursor-not-allowed transition-colors"
        >
          {loading ? (
            <svg className="w-5 h-5 animate-spin" fill="none" viewBox="0 0 24 24">
              <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4" />
              <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z" />
            </svg>
          ) : (
            "실행"
          )}
        </button>
      </div>

      {/* Results */}
      <AnimatePresence>
        {result && (
          <motion.div
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.3 }}
            className="space-y-4"
          >
            {/* Tool Calls */}
            {result.toolCalls.length > 0 && (
              <div className="rounded-xl border border-[var(--card-border)] bg-[var(--card)] overflow-hidden">
                <div className="flex items-center gap-2 px-5 py-3 border-b border-[var(--card-border)] bg-[var(--surface)]">
                  <svg className="w-4 h-4 text-[var(--accent)]" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
                    <path strokeLinecap="round" strokeLinejoin="round" d="M4.5 12a7.5 7.5 0 0015 0m-15 0a7.5 7.5 0 1115 0m-15 0H3m16.5 0H21m-1.5 0H12m-8.457 3.077l1.41-.513m14.095-5.13l1.41-.513M5.106 17.785l1.15-.964m11.49-9.642l1.149-.964M7.501 19.795l.75-1.3m7.5-12.99l.75-1.3m-6.063 16.658l.26-1.477m2.605-14.772l.26-1.477m0 17.726l-.26-1.477M10.698 4.614l-.26-1.477M16.5 19.794l-.75-1.299M7.5 4.205L12 12m6.894 5.785l-1.149-.964M6.256 7.178l-1.15-.964m15.352 8.864l-1.41-.513M4.954 9.435l-1.41-.514M12.002 12l-3.75 6.495" />
                  </svg>
                  <span className="text-sm font-semibold text-[var(--foreground)]">
                    Agentic Loop
                  </span>
                  <span className="text-xs px-2 py-0.5 rounded-full bg-[var(--accent-light)] text-[var(--accent)] font-mono">
                    {result.toolCalls.length}회 호출
                  </span>
                </div>

                {result.toolCalls.map((tc, i) => (
                  <motion.div
                    key={i}
                    initial={{ opacity: 0 }}
                    animate={{ opacity: 1 }}
                    transition={{ delay: i * 0.1 }}
                    className="border-b last:border-b-0 border-[var(--card-border)] p-5"
                  >
                    <div className="flex items-center gap-2.5 mb-3">
                      <span className="inline-flex items-center justify-center w-6 h-6 rounded-md bg-[var(--foreground)] text-white text-xs font-mono font-bold">
                        {tc.step}
                      </span>
                      <code className="text-sm font-semibold text-[var(--foreground)] font-mono">
                        {tc.toolName}()
                      </code>
                    </div>
                    <div className="grid grid-cols-2 gap-3">
                      <div className="rounded-lg bg-[var(--code-bg)] p-4 overflow-auto">
                        <div className="text-[10px] uppercase tracking-widest text-slate-500 mb-2 font-semibold">
                          Input
                        </div>
                        <pre className="text-sm text-[var(--code-text)] whitespace-pre-wrap leading-relaxed font-mono">
                          {tc.input}
                        </pre>
                      </div>
                      <div className="rounded-lg bg-[var(--code-bg)] p-4 overflow-auto">
                        <div className="text-[10px] uppercase tracking-widest text-slate-500 mb-2 font-semibold">
                          Output
                        </div>
                        <pre className="text-sm text-[var(--code-accent)] whitespace-pre-wrap leading-relaxed font-mono">
                          {tc.result}
                        </pre>
                      </div>
                    </div>
                  </motion.div>
                ))}
              </div>
            )}

            {/* Final Response */}
            <div className="rounded-xl border border-[var(--card-border)] bg-[var(--card)] p-5">
              <div className="flex items-center gap-2 mb-3">
                <svg className="w-4 h-4 text-[var(--success)]" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
                  <path strokeLinecap="round" strokeLinejoin="round" d="M9 12.75L11.25 15 15 9.75M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
                </svg>
                <span className="text-sm font-semibold text-[var(--foreground)]">
                  최종 응답
                </span>
              </div>
              <p className="text-sm text-[var(--foreground)] leading-relaxed whitespace-pre-wrap">
                {result.response}
              </p>
            </div>
          </motion.div>
        )}
      </AnimatePresence>
    </div>
  );
}
