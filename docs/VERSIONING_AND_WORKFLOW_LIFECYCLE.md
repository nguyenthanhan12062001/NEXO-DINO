# Versioning & GitHub Workflow Lifecycle

## 1. Two Independent Lifecycle Tracks
- **App Versioning (`/version.json`)**: Single source of truth for `stable` and `beta` channels (`versionName`, `versionCode`, `minimumSupportedVersionCode`, `releaseNotes`, `history`). App release tags use `v<versionName>`.
- **Workflow Versioning (`/.github/workflow-version.json`)**: Tracks CI/CD infrastructure changes independently (`patch`, `minor`, `breaking`). Workflow milestone tags use `workflow-v<workflowVersion>` and never share `v*` app tags.

## 2. Gradle Integration
- `gradle/versioning.gradle.kts` reads `version.json` directly into `app/build.gradle.kts` (`defaultConfig.versionCode` and `defaultConfig.versionName`).
- Run `./gradlew validateVersionHistory` to enforce monotonic `versionCode`, prevent changing `versionCode` for an already released `versionName`, validate Git tags, and require full Git history (`fetch-depth: 0`).
- Run `./gradlew generateChangelog` to build `CHANGELOG.md` with separated **Stable Releases** and **Beta Releases** sections.

## 3. Independent Workflow Comparison & Rollback
- Compare two workflow states: `bash scripts/ci/compare-workflow.sh <refA> <refB>`
- Rollback workflows independently of app code: `bash scripts/ci/rollback-workflow.sh <ref> [--dry-run]`
- Validate workflow syntax, job graph, pinned SHAs, and concurrency rules: `bash scripts/ci/validate-workflows.sh`

## 4. Release Signing Secrets
Configure these 4 Repository Secrets in GitHub Settings -> Secrets and variables -> Actions:
- `RELEASE_KEYSTORE_BASE64`: Base64-encoded `.jks` upload keystore
- `RELEASE_STORE_PASSWORD`: Keystore password (mapped to `STORE_PASSWORD`)
- `RELEASE_KEY_PASSWORD`: Key password (mapped to `KEY_PASSWORD`)
- `RELEASE_KEY_ALIAS`: Must be `upload` (matches `signingConfigs.release.keyAlias` in `app/build.gradle.kts`)
