# Changelog

Format: [Keep a Changelog](https://keepachangelog.com/en/1.1.0/). Newest first. Agents add entries under
"Unreleased" with each change and move them under a dated heading when they ship.

## Unreleased

### Added

- Collapsible and expandable category sections with a rotating chevron and a `Collapse all` / `Expand all` toggle
  ([spec 0002](docs/specs/0002-collapsible-topics-and-filter.md)).
- Filter pills (`All`, `Not revised`, `Revised`) with live counts; empty categories are hidden while overall topic
  and header progress totals stay unchanged.

### Fixed

- The live site showed the README instead of the app. The Pages source was "Deploy from a branch", so every
  progress commit republished the README. Switched the source to GitHub Actions and documented the required setting.

## 2026-12-05

### Added

- Revision tracker MVP ([spec 0001](docs/specs/0001-revision-tracker-mvp.md)): 102 solved NeetCode problems by topic,
  mark done/undo, multiple revisions with a confirmed reset, and read-only history.
- Progress stored in `data/progress.json`, committed by the site through the GitHub API.
- Kotlin Multiplatform project: `shared` (logic) and `composeApp` (Compose Multiplatform UI, Wasm web target).
- CI: format check, tests, and build on every push, and deploy to GitHub Pages from `main`.
- Agent setup: `AGENTS.md`, Kiro steering, docs (requirements, architecture, ADRs, specs, runbooks).

### Removed

- Placeholder Hello World `index.html`.
