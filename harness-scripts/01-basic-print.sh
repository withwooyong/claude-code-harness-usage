#!/bin/bash
# Claude Code Print 모드 기본 사용법

echo "=== 1. 기본 질의 ==="
claude -p "Spring Boot에서 REST API를 만드는 방법을 간단히 설명해줘"

echo ""
echo "=== 2. 파이프 입력 ==="
echo "public class Hello { public static void main(String[] args) { System.out.println(\"Hello\"); } }" | \
  claude -p "이 Java 코드를 리뷰해줘"

echo ""
echo "=== 3. JSON 출력 ==="
claude -p --output-format json "1+1은?"
