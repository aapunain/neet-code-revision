# 0002. Store progress as a JSON file in this repo, written through the GitHub Contents API

- Status: Accepted
- Date: 2026-12-05

## Context

The owner wants progress stored "in some JSON in the repo so it doesn't get lost", not in browser storage. The site
is static (GitHub Pages) and has no backend.

## Options considered

1. **Commit `data/progress.json` from the browser through the GitHub Contents API, using a fine-grained token.**
   No backend. The data is versioned in git, so every change is a recoverable commit. The user pastes a token once
   per browser.
2. **GitHub OAuth login.** A nicer login, but GitHub's OAuth token exchange needs a server (no CORS), so a backend
   or proxy would be required.
3. **Hosted database (Firebase or Supabase).** Real-time sync and login, but the data is not in the repo, which
   misses the requirement, and it adds an external account.

## Decision

Option 1. Reads are anonymous, because the repo is public. Writes send the whole file with the last known blob SHA,
so GitHub rejects stale writes (409/422), and the app reloads instead of overwriting. Edits are debounced so that a
burst of clicks makes one commit.

## Consequences

- `main` gets `progress:` commits from the site. Agents must `git pull --rebase` before pushing.
- CI ignores `data/**`, so progress commits don't redeploy.
- The token is kept in `localStorage`. It is scoped to one repo and only Contents permission, so a leak exposes
  only this repo's contents. The owner can revoke it at any time on GitHub.
- Storage sits behind `ProgressRepository`, so moving to a backend later only needs a new implementation.
