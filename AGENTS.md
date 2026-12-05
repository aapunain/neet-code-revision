# AGENTS.md

Instructions for AI coding agents (Kiro, Claude Code, Codex, Copilot, …) working in this repository.
This file is the single source of truth. Tool-specific files (`.kiro/steering/`, `CLAUDE.md`) only point here.

The owner gives **requirements only**. Agents own design, implementation, tests, docs, and deployment.
The owner does not review code; CI and the rules below are the safety net, so follow them strictly.

## Product

A personal site for revising solved NeetCode problems in rounds ("revisions").
Live: https://aapunain.github.io/neet-code-revision/ — hosted on GitHub Pages from this repo.

- Requirements and decisions: [docs/product/requirements.md](docs/product/requirements.md)
- Architecture: [docs/architecture.md](docs/architecture.md)
- Decision records: [docs/adr/](docs/adr/)
- Feature specs: [docs/specs/](docs/specs/)
- History: [CHANGELOG.md](CHANGELOG.md)

## Repository map

```
shared/                 KMP library: models, catalog, rules, storage, view-model. No UI.
  src/commonMain/…/model/        Question, Topic, Difficulty, ProgressData, Revision
  src/commonMain/…/catalog/      QuestionCatalog: the tracked questions, in display order
  src/commonMain/…/domain/       RevisionRules: pure business rules
  src/commonMain/…/data/         ProgressRepository contract, ProgressJson, GitHub implementation
  src/commonMain/…/presentation/ TrackerViewModel + TrackerUiState (platform-independent)
  src/wasmJsMain/                Browser-only code: localStorage token store, dependency wiring
  src/commonTest/                Unit tests (run on JVM and Wasm/Node)
composeApp/             Compose Multiplatform UI
  src/commonMain/…/ui/           Screens, components, NeetCode theme (shared by future apps)
  src/wasmJsMain/                Web entry point (Main.kt), index.html, styles.css
data/progress.json      Revision progress. Written by the live site through the GitHub API.
scripts/                Helper scripts (NeetCode metadata lookup)
docs/                   Requirements, architecture, ADRs, specs, runbooks
.github/workflows/ci.yml  Check + build on push/PR; deploy to Pages from main
```

Package root: `io.github.aapunain.neetrevision`.

## Commands

Requires JDK 17+. Node is needed only for `scripts/`; Gradle downloads its own Node for Wasm tests.

| Purpose | Command |
|---|---|
| Format code (run before committing) | `./gradlew spotlessApply` |
| Full verification (format check + all tests) | `./gradlew check` |
| Fast unit tests | `./gradlew :shared:jvmTest` |
| Run the site locally with hot reload | `./gradlew :composeApp:wasmJsBrowserDevelopmentRun` |
| Production bundle (what CI deploys) | `./gradlew :composeApp:wasmJsBrowserDistribution` → `composeApp/build/dist/wasmJs/productionExecutable/` |
| Look up NeetCode problem metadata | `node scripts/neetcode-catalog.mjs <slug>` or `--nc250` |

Gradle builds take a minute or more; run long builds in the background if your tool has short timeouts.

### Verifying UI changes

Compose for Web renders to a canvas, so DOM-based checks see nothing. Verify visually:

```sh
cd composeApp/build/dist/wasmJs/productionExecutable && python3 -m http.server 8765 &
"<chrome>" --headless=new --use-angle=swiftshader --enable-unsafe-swiftshader \
  --window-size=1280,900 --virtual-time-budget=20000 --screenshot=/tmp/shot.png http://localhost:8765/
```

Do not pass `--disable-gpu`: the app needs WebGL2 and only shows an error without it.

## Architecture rules

1. Dependencies point inward: `composeApp/ui` → `shared/presentation` → `shared/domain` → `shared/model`.
   `shared/data` implements interfaces that `presentation` uses. Nothing in `shared` depends on Compose.
2. Business rules go in `RevisionRules` (or new pure objects in `domain/`) and get unit tests.
3. Composables only render `TrackerUiState` and call view-model functions. No I/O or business logic in UI.
4. Platform code stays in platform source sets (`wasmJsMain`, later `androidMain`/`iosMain`).
   Common code uses interfaces (`TokenStore`, `ProgressRepository`). Wiring lives in `di/` per platform.
5. Every UI color comes from `NeetCodeColors` in `ui/theme/`. The look follows neetcode.io's dark theme.
6. New libraries go through `gradle/libs.versions.toml`. Prefer Kotlin Multiplatform libraries.
7. Keep it simple: no new modules, frameworks, or abstractions unless a spec needs them.

## Data rules (`data/progress.json`)

- The live site commits this file on the owner's behalf (commit messages start with `progress:`).
  **Always `git pull --rebase` before pushing**, because `main` may have new progress commits.
- Never reset, rewrite, or "clean up" this file. It is the owner's history. Change it only in code-reviewed
  migrations.
- The schema is `ProgressData`. Changes must stay backward compatible: add fields with defaults; never rename or
  remove fields. Bump `schemaVersion` when the meaning changes, and keep old files decodable (add a test).
- Question slugs are IDs stored in this file. Never rename or reuse a slug in `QuestionCatalog`.

## Workflow for every change

1. **Clarify.** If a requirement is ambiguous, ask the owner before building. Record answers in the spec.
2. **Spec.** For any feature or behavior change, copy `docs/specs/_template.md` to `docs/specs/NNNN-short-name.md`
   (next free number) and fill in the goal, behavior, acceptance criteria, and test plan. Pure bug fixes and
   chores skip the spec, but their commit message must say what was wrong.
3. **Decide.** Record significant technical decisions (new dependency, storage change, architecture change)
   as an ADR in `docs/adr/` using `docs/adr/_template.md`.
4. **Implement** in small commits. Follow the existing patterns in neighboring files.
5. **Test.** Add or update tests in `shared/src/commonTest` for every rule, data, or view-model change.
   Test behavior through public APIs, using fakes like the ones in `TrackerViewModelTest`.
6. **Verify.** Run `./gradlew spotlessApply check`. For UI changes, build the distribution and check a screenshot.
7. **Document.** Update `CHANGELOG.md` (Unreleased section), the spec status, and any doc that is now outdated,
   including this file.
8. **Ship.** Commit to `main` (the owner chose direct pushes), `git pull --rebase`, then push. Watch the CI run
   (`gh run watch`). If it fails, fix it right away.

If the live site shows the README instead of the app, the Pages source was switched back to "Deploy from a branch".
See "Build and deploy" in [docs/architecture.md](docs/architecture.md).

### Definition of done

- Acceptance criteria in the spec are met, with tests where logic is involved.
- `./gradlew check` passes locally, and CI is green on `main`.
- The deployed site works (check https://aapunain.github.io/neet-code-revision/ after the deploy job).
- Docs and the changelog are updated.

## Conventions

- Kotlin official style, enforced by ktlint through Spotless (`.editorconfig`). Max line length 140.
- Commits use Conventional Commits: `feat:`, `fix:`, `docs:`, `test:`, `refactor:`, `chore:`, `ci:`.
  `progress:` is reserved for data commits made by the site.
- KDoc on public types explains *why* and the constraints, not what the code obviously does.
- Tests are named for behavior (`startNewRevisionResetsStateAndKeepsHistory`).

## Common tasks

- **Add questions to track:** [docs/runbooks/add-questions.md](docs/runbooks/add-questions.md)
- **Add a new platform (Android/iOS/desktop):** add the target to `shared` and `composeApp`, add an entry point and
  a `di/` factory in that platform's source set, implement `TokenStore` for it, and write an ADR.

## Security

- Writes use a fine-grained GitHub token that the owner pastes into the site. It lives in the browser's
  localStorage and is sent only to `api.github.com`. Never log it, commit it, or send it anywhere else.
- Never commit secrets. CI needs none: it uses the built-in `GITHUB_TOKEN` and Pages OIDC.
