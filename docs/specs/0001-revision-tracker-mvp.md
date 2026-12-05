# 0001. Revision tracker MVP

- Status: Done
- Requirement IDs: R1–R6
- Date: 2026-12-05

## Goal

Track revision rounds of the owner's solved NeetCode problems on the web.

## Owner answers

- Source of solved problems: `aapunain/neetcode-submissions/Data Structures & Algorithms`, ordered like NeetCode.
- Row layout: status check on the left (like NeetCode), then the title, which opens the NeetCode problem. A
  mark-done button is on the right. Theme follows NeetCode.
- No notes. No subsets.
- "New revision" resets all state after a confirmation dialog that warns about the state loss.
- Store progress as JSON in the repo, not locally.
- Push directly to `main`. Deploy with GitHub Actions, replacing the old `index.html`.

## Behavior

- The header shows the title, "X / 102 revised in Revision N", the save status, Connect/Disconnect, and New revision.
- Topic cards follow NeetCode 250 topic order. Each card shows done/total and a progress bar.
- Row: ring (pending) or green check (done), title link to `https://neetcode.io/problems/<slug>`, difficulty, and
  "Mark done" (or "Undo" when done).
- Without a token, the site is read-only, and Mark done or New revision opens the Connect GitHub dialog.
- New revision → confirmation dialog → Revision N+1 with nothing done, saved immediately.
- With two or more revisions, tabs show each revision. Past revisions are read-only and have no action buttons.
- Saving status shows "Unsaved changes…", "Saving…", or "Save failed: … Retry". On a conflict, the app reloads and
  shows a notice.

## Design notes

See [architecture](../architecture.md) and ADRs [0001](../adr/0001-kmp-compose-wasm.md),
[0002](../adr/0002-progress-json-in-repo.md), [0003](../adr/0003-question-catalog.md).

## Acceptance criteria

- [x] 102 solved problems shown by topic in NeetCode order.
- [x] Title opens the NeetCode problem.
- [x] Mark done/undo updates the row, the topic counter, and the header counter, and is committed to `data/progress.json`.
- [x] New revision asks for confirmation, then resets all questions, keeping old revisions as history.
- [x] Works read-only without a token. Connecting checks the token first.
- [x] Deployed to GitHub Pages by CI.

## Test plan

- `QuestionCatalogTest`, `RevisionRulesTest`, `ProgressJsonTest`, `GitHubProgressRepositoryTest`
  (Ktor MockEngine), and `TrackerViewModelTest` (fakes, virtual time for the debounce).
- Screenshot of the production bundle in headless Chrome.
