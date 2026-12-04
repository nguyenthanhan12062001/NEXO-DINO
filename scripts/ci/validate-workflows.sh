#!/usr/bin/env bash
set -euo pipefail

echo "=== Validating GitHub Workflows & Lifecycle ==="

if [ ! -f ".github/workflow-version.json" ]; then
  echo "ERROR: Missing .github/workflow-version.json"
  exit 1
fi

python3 - <<'PY'
import glob, json, os, re, sys

wf_meta = json.load(open(".github/workflow-version.json"))
assert "workflowVersion" in wf_meta, "Missing workflowVersion"
assert wf_meta.get("tagPrefix", "").startswith("workflow-"), "Workflow tagPrefix must stay distinct from app release tags (v*)"

yaml_files = sorted(glob.glob(".github/workflows/*.yml") + glob.glob(".github/actions/*/action.yml"))
if not yaml_files:
    print("ERROR: No workflow YAML files found")
    sys.exit(1)

# Try PyYAML if available; otherwise perform structural checks
try:
    import yaml
    has_pyyaml = True
except ImportError:
    has_pyyaml = False

for path in yaml_files:
    with open(path, "r", encoding="utf-8") as f:
        text = f.read()
    if has_pyyaml:
        doc = yaml.safe_load(text)
        if not isinstance(doc, dict):
            print(f"ERROR: Invalid YAML object in {path}")
            sys.exit(1)
        if path.startswith(".github/workflows/"):
            if "jobs" not in doc or not isinstance(doc["jobs"], dict):
                print(f"ERROR: Missing jobs map in {path}")
                sys.exit(1)
            job_names = set(doc["jobs"].keys())
            for jname, jdef in doc["jobs"].items():
                needs = jdef.get("needs", [])
                if isinstance(needs, str):
                    needs = [needs]
                for dep in needs:
                    if dep not in job_names:
                        print(f"ERROR: Job '{jname}' in {path} depends on unknown job '{dep}'")
                        sys.exit(1)
    # Check pinned action SHAs for external actions
    for line_no, line in enumerate(text.splitlines(), 1):
        m = re.search(r'uses:\s*([A-Za-z0-9_.-]+/[A-Za-z0-9_./-]+)@([^\s#]+)', line)
        if m:
            action, ref = m.group(1), m.group(2)
            if not re.fullmatch(r'[0-9a-f]{40}', ref):
                print(f"ERROR: External action {action}@{ref} in {path}:{line_no} is not pinned to a 40-char commit SHA")
                sys.exit(1)
    # Check release workflow permissions and concurrency
    if os.path.basename(path) == "release.yml":
        if "concurrency:" not in text or "cancel-in-progress: false" not in text:
            print("ERROR: release.yml must declare concurrency with cancel-in-progress: false")
            sys.exit(1)

print(f"Validated {len(yaml_files)} workflow/action YAML files (workflowVersion={wf_meta['workflowVersion']}, pyyaml={has_pyyaml}).")
PY
