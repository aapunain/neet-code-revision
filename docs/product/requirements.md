# Product requirements

Living document. Update it when the owner adds or changes a requirement, and link the spec that implements it.

## Purpose

The owner has solved about 100 NeetCode problems and wants to revise them in rounds. NeetCode has no way to track
revisions, so this site lists the problems and tracks which ones are revised in each round.

## Users and platforms

- One user (the owner). No accounts.
- Web today: GitHub Pages, https://aapunain.github.io/neet-code-revision/.
- A mobile or desktop app may come later and should reuse the shared code (Kotlin Multiplatform).

## Requirements

| ID | Requirement | Status | Spec |
|---|---|---|---|
| R1 | Show the solved problems grouped by topic, in NeetCode 250 order. Source: the owner's submissions repo `aapunain/neetcode-submissions` (folder `Data Structures & Algorithms`). | Done | [0001](../specs/0001-revision-tracker-mvp.md) |
| R2 | Each row has a status check on the left (like NeetCode), then the title. Clicking the title opens the problem on neetcode.io. A "mark done" button is on the right. | Done | [0001](../specs/0001-revision-tracker-mvp.md) |
| R3 | Multiple revisions (1st, 2nd, 3rd, …). Each revision tracks done/not done per problem. | Done | [0001](../specs/0001-revision-tracker-mvp.md) |
| R4 | A "New revision" button resets every problem to not done. It asks for confirmation first, warning that the current state will be lost, so data isn't lost by accident. | Done | [0001](../specs/0001-revision-tracker-mvp.md) |
| R5 | Progress is stored as JSON in this GitHub repository, not in local browser storage, so it is not lost. | Done | [0001](../specs/0001-revision-tracker-mvp.md) |
| R6 | Look and feel follow neetcode.io (dark theme, difficulty colors). | Done | [0001](../specs/0001-revision-tracker-mvp.md) |
| R7 | Topic revision sections can be collapsed and expanded individually or all at once. | Done | [0002](../specs/0002-collapsible-topics-and-filter.md) |
| R8 | Filter questions by All, Not revised, or Revised, hiding empty topic sections. | Done | [0002](../specs/0002-collapsible-topics-and-filter.md) |

## Explicit non-goals (owner decisions)

- No notes per problem.
- No revising only a subset of problems: a revision always covers every tracked problem.

## Owner decisions log

| Date | Decision |
|---|---|
| 2026-12-05 | Agents push directly to `main`; no PR flow. |
| 2026-12-05 | Replace the old Hello World `index.html`; deploy with GitHub Actions. |
| 2026-12-05 | Tech choice left to agents; the future app platform is open. Chosen: Compose Multiplatform on Kotlin/Wasm ([ADR 0001](../adr/0001-kmp-compose-wasm.md)). |
| 2026-12-05 | Progress lives in a JSON file in the repo ([ADR 0002](../adr/0002-progress-json-in-repo.md)). |
| 2026-12-05 | Past revisions stay viewable as read-only history (agent decision; the confirmation dialog still warns that the current state is reset). |
