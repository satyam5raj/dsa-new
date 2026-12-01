#!/usr/bin/env bash
# Runs every problem file and reports failures.   ./run-all.sh [path-filter]
cd "$(dirname "$0")"
total=0; failed=0
while IFS= read -r f; do
  total=$((total+1))
  if out=$(cd "$(dirname "$f")" && java "$(basename "$f")" 2>&1); then
    echo "✓ $f  ($(echo "$out" | tail -1 | xargs))"
  else
    failed=$((failed+1)); echo "✗ $f"; echo "$out" | grep -E 'FAIL|Exception|error' | head -5
  fi
done < <(find . -name '*.java' | grep "${1:-.}" | sort)
echo "──────── $((total-failed))/$total files passing"
[ $failed -eq 0 ]
