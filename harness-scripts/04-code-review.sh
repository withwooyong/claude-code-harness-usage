#!/bin/bash
# 자동 코드 리뷰 스크립트

set -e
TARGET_DIR=${1:-.}

echo "=== Claude Code 자동 코드 리뷰 ==="
echo "대상: $TARGET_DIR"

if git rev-parse --git-dir > /dev/null 2>&1; then
    DIFF=$(git diff --cached --diff-filter=ACMR)
    if [ -z "$DIFF" ]; then
        DIFF=$(git diff --diff-filter=ACMR)
    fi

    if [ -n "$DIFF" ]; then
        echo "$DIFF" | claude -p \
            --max-turns 3 \
            "이 코드 변경사항을 리뷰해줘. 버그, 보안 이슈, 코드 스타일 문제를 확인해줘."
        exit 0
    fi
fi

cd "$TARGET_DIR"
claude -p \
    --max-turns 5 \
    --allowedTools "Read,Glob,Grep" \
    "이 프로젝트의 코드 품질을 분석해줘. 주요 이슈를 보고해줘."
