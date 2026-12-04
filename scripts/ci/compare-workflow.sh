#!/usr/bin/env bash
set -euo pipefail

BASE_REF="${1:-HEAD~1}"
TARGET_REF="${2:-HEAD}"

echo "=== Comparing Workflow Lifecycle ($BASE_REF -> $TARGET_REF) ==="
CHANGED_FILES=$(git diff --name-only "$BASE_REF" "$TARGET_REF" -- .github/ scripts/ci/ || true)

if [ -z "$CHANGED_FILES" ]; then
  echo "No workflow or CI script changes detected."
  exit 0
fi

echo "Changed CI/Workflow files:"
echo "$CHANGED_FILES"

echo ""
echo "=== Impact & Compatibility Analysis ==="
DIFF_CONTENT=$(git diff "$BASE_REF" "$TARGET_REF" -- .github/workflows/ .github/actions/ scripts/ci/ || true)

BREAKING=0
if echo "$DIFF_CONTENT" | grep -qE '^[+-]\s*(permissions:|secrets:|inputs:|outputs:|on:)'; then
  echo "[BREAKING RISK] Detected changes to triggers, inputs, outputs, permissions, or secrets."
  BREAKING=1
fi

if echo "$DIFF_CONTENT" | grep -qE '^[+-]\s*needs:'; then
  echo "[STRUCTURAL] Detected job dependency changes."
fi

if [ "$BREAKING" -eq 1 ]; then
  echo "Reminder: Ensure .github/workflow-version.json is updated with changeType='breaking' and a dedicated workflow-v* tag if merging."
fi
