# Architecture

## Overview

```
┌──────────────── composeApp (Compose Multiplatform) ────────────────┐
│ wasmJsMain/Main.kt ── builds ──▶ commonMain/ui: App → TrackerScreen │
└───────────────────────────────┬────────────────────────────────────┘
                                │ renders TrackerUiState, calls functions
┌───────────────────────────────▼──────────── shared (KMP) ──────────┐
│ presentation: TrackerViewModel ─▶ domain: RevisionRules             │
│        │                               ▲                             │
│        ▼                               │                             │
│ data: ProgressRepository ◀─ GitHubProgressRepository (Ktor)        │
│       TokenStore         ◀─ LocalStorageTokenStore (wasmJsMain)     │
│ catalog: QuestionCatalog      model: Question, ProgressData, …      │
└─────────────────────────────────────────────────────────────────────┘
                                │ HTTPS (GitHub Contents API)
                                ▼
                 github.com/aapunain/neet-code-revision: data/progress.json
```

- **Targets:** `shared` builds for `jvm` (fast tests, future Android/desktop) and `wasmJs`. `composeApp` builds for
  `wasmJs`. A new platform adds its target and a small entry point; UI and logic are reused as they are.
- **State:** `TrackerViewModel` exposes a `StateFlow<TrackerUiState>`. It is plain Kotlin (no AndroidX), so it runs
  and is tested on every target. UI-only state (whether the confirmation dialog is open) stays in Compose.
- **Dependency injection:** manual, one small factory per platform (`shared/src/wasmJsMain/.../di/WebDependencies.kt`).

## Data flow

1. On start, the view-model loads `data/progress.json` from `main` through the GitHub Contents API.
   Reading needs no token, because the repo is public. A cache-busting query parameter avoids stale browser caches.
2. An empty or missing file starts Revision 1 in memory. Nothing is written until the first edit.
3. Edits update the UI immediately. After 1.5 s without further edits, the view-model commits the whole file with
   the last known blob SHA (optimistic concurrency). Starting a new revision commits immediately.
4. If the SHA no longer matches (the file changed elsewhere), the app reloads the latest data and tells the user to
   redo the last change. Other errors keep the edit and offer Retry.
5. The browser warns before closing the tab while an edit is still unsaved.

## Data file

`data/progress.json`, serialized by `ProgressJson` (pretty-printed, sorted slugs, stable diffs):

```json
{
  "schemaVersion": 1,
  "revisions": [
    { "number": 1, "startedAt": "2026-12-05T13:13:40Z", "completed": ["duplicate-integer"] }
  ]
}
```

- The highest `number` is the current revision; lower ones are read-only history.
- `completed` holds the question slugs from `QuestionCatalog`. Unknown slugs are kept but not counted.
- Compatibility: unknown keys are ignored and missing keys get defaults, so adding fields is safe. Renaming or removing
  fields is not. Bump `schemaVersion` and add a decoding test for old files when the meaning changes.

## Auth

Writes need a fine-grained personal access token limited to this repository, with **Contents: Read and write**. The
user pastes it into the "Connect GitHub" dialog. The app checks it with `GET /repos/{owner}/{repo}` and keeps it in
`localStorage`. Without a token the site is read-only, and editing opens the connect dialog. See
[ADR 0002](adr/0002-progress-json-in-repo.md).

## Build and deploy

`.github/workflows/ci.yml` runs on every push and PR:

1. `./gradlew check`: Spotless/ktlint, plus `shared` tests on JVM and Wasm (Node).
2. `./gradlew :composeApp:wasmJsBrowserDistribution`.
3. On `main`, the job uploads `composeApp/build/dist/wasmJs/productionExecutable` and deploys it to GitHub Pages.

Commits that only touch `data/**` skip CI, because the site reads the data at runtime.

**Repository setting (required):** Settings → Pages → Source must be **GitHub Actions**. With "Deploy from a branch",
GitHub's built-in Jekyll build runs on every push, including the site's `progress:` commits, and publishes
`README.md` over the app. Check with `gh api repos/aapunain/neet-code-revision/pages --jq .build_type`; it must
print `workflow`. To redeploy, run `gh workflow run ci.yml --ref main`.

## Known constraints

- Compose for Web draws on a canvas: it needs WebGL2, the first load is about 4 MB compressed, and search engines
  can't read the text. That is acceptable for a personal tool ([ADR 0001](adr/0001-kmp-compose-wasm.md)).
- Unauthenticated GitHub API reads are limited to 60 per hour per IP. Connecting a token raises the limit.
