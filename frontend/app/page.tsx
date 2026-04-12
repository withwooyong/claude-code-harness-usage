"use client";

import Link from "next/link";
import { motion } from "motion/react";

const phases = [
  {
    phase: 1,
    title: "LLM 채팅",
    description: "OpenAI API를 통한 기본 채팅과 스트리밍",
    href: "/chat",
    active: true,
    icon: "💬",
    tag: "기초",
  },
  {
    phase: 2,
    title: "Tool Use",
    description: "Function Calling과 Agentic Loop",
    href: "/tools",
    active: true,
    icon: "🔧",
    tag: "중급",
  },
  {
    phase: 3,
    title: "Claude Code Harness",
    description: "claude -p CLI 자동화",
    href: "/harness",
    active: true,
    icon: "⚡",
    tag: "핵심",
  },
  {
    phase: 4,
    title: "Agent SDK",
    description: "Claude Agent SDK와 평가 시스템",
    href: "#",
    active: false,
    icon: "🤖",
    tag: "실전",
  },
];

export default function Home() {
  return (
    <div className="min-h-screen flex items-center justify-center p-8">
      <div className="max-w-3xl w-full">
        <motion.div
          initial={{ opacity: 0, y: -20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.5 }}
          className="text-center mb-12"
        >
          <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-[var(--accent-light)] text-[var(--accent)] text-sm font-medium mb-4">
            <span className="w-2 h-2 rounded-full bg-[var(--accent)] animate-pulse" />
            학습 프로젝트
          </div>
          <h1 className="text-4xl font-bold tracking-tight text-[var(--foreground)] mb-3">
            Claude Code Harness
          </h1>
          <p className="text-lg text-[var(--muted)]">
            LLM API부터 Agentic Loop까지, 단계별로 학습합니다
          </p>
        </motion.div>

        <div className="grid gap-4">
          {phases.map((phase, i) => (
            <motion.div
              key={phase.phase}
              initial={{ opacity: 0, x: -20 }}
              animate={{ opacity: 1, x: 0 }}
              transition={{ duration: 0.4, delay: i * 0.1 }}
            >
              {phase.active ? (
                <Link href={phase.href} className="block group">
                  <div className="flex items-center gap-5 p-5 rounded-xl border border-[var(--card-border)] bg-[var(--card)] hover:border-[var(--accent)] hover:shadow-lg hover:shadow-indigo-500/5 transition-all duration-200">
                    <div className="text-3xl">{phase.icon}</div>
                    <div className="flex-1 min-w-0">
                      <div className="flex items-center gap-2 mb-1">
                        <span className="text-xs font-mono text-[var(--muted)]">
                          Phase {phase.phase}
                        </span>
                        <span className="text-xs px-2 py-0.5 rounded-full bg-[var(--accent-light)] text-[var(--accent)] font-medium">
                          {phase.tag}
                        </span>
                      </div>
                      <h2 className="text-lg font-semibold text-[var(--foreground)] group-hover:text-[var(--accent)] transition-colors">
                        {phase.title}
                      </h2>
                      <p className="text-sm text-[var(--muted)]">
                        {phase.description}
                      </p>
                    </div>
                    <svg
                      className="w-5 h-5 text-[var(--muted)] group-hover:text-[var(--accent)] group-hover:translate-x-1 transition-all"
                      fill="none"
                      viewBox="0 0 24 24"
                      stroke="currentColor"
                      strokeWidth={2}
                    >
                      <path strokeLinecap="round" strokeLinejoin="round" d="M9 5l7 7-7 7" />
                    </svg>
                  </div>
                </Link>
              ) : (
                <div className="flex items-center gap-5 p-5 rounded-xl border border-dashed border-[var(--card-border)] bg-[var(--surface)] opacity-50">
                  <div className="text-3xl grayscale">{phase.icon}</div>
                  <div className="flex-1 min-w-0">
                    <div className="flex items-center gap-2 mb-1">
                      <span className="text-xs font-mono text-[var(--muted)]">
                        Phase {phase.phase}
                      </span>
                      <span className="text-xs px-2 py-0.5 rounded-full bg-[var(--surface)] text-[var(--muted)] font-medium">
                        {phase.tag}
                      </span>
                    </div>
                    <h2 className="text-lg font-semibold text-[var(--muted)]">
                      {phase.title}
                    </h2>
                    <p className="text-sm text-[var(--muted)]">
                      {phase.description}
                    </p>
                  </div>
                  <span className="text-xs text-[var(--muted)] font-mono">준비 중</span>
                </div>
              )}
            </motion.div>
          ))}
        </div>
      </div>
    </div>
  );
}
