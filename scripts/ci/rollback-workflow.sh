#!/usr/bin/env bash
set -euo pipefail

if [ "$#" -lt 1 ]; then
  echo "Usage: $0 <git-commit-or-workflow-tag> [--dry-run]"
  exit 1
fi

TARGET_REF="$1"
DRY_RUN="${2:-}"
PATHS=(".github/workflows" ".github/actions" ".github/workflow-version.json" "scripts/ci")

if ! git rev-parse --verify "$TARGET_REF" >/dev/null 2>&1; then
  echo "ERROR: Unknown Git ref '$TARGET_REF'"
  exit 1
fi

BEFORE_SHA=$(git rev-parse HEAD)
echo "Current HEAD       : $BEFORE_SHA"
echo "Rollback Target    : $TARGET_REF ($(git rev-parse "$TARGET_REF"))"
echo "Scoped Paths       : ${PATHS[*]}"
echo "Note               : App source code, version.json, and app release tags (v*) will NOT be modified."

if [ "$DRY_RUN" = "--dry-run" ]; then
  git diff --stat HEAD "$TARGET_REF" -- "${PATHS[@]}"
  exit 0
fi

git restore --source="$TARGET_REF" --staged --worktree -- "${PATHS[@]}"
if git diff --cached --quiet -- "${PATHS[@]}"; then
  echo "No workflow differences between HEAD and $TARGET_REF."
  exit 0
fi

bash scripts/ci/validate-workflows.sh
git commit -m "chore(ci): rollback workflow files to $TARGET_REF"
AFTER_SHA=$(git rev-parse HEAD)
echo "Workflow rollback committed cleanly: $BEFORE_SHA -> $AFTER_SHA"
