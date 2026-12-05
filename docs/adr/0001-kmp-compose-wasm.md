# 0001. Kotlin Multiplatform with Compose Multiplatform on Kotlin/Wasm for the web

- Status: Accepted
- Date: 2026-12-05

## Context

The site runs on GitHub Pages today. The owner wants the same features in an app later, on a platform not yet
chosen, and asked for Kotlin Multiplatform (KMP) for the web too. The tech choice was left to the agent.

## Options considered

1. **Compose Multiplatform UI on Kotlin/Wasm.** One UI codebase for web, Android, iOS, and desktop. Downsides:
   renders to a canvas, so it needs WebGL2, ships a bundle of about 4 MB compressed, and its text isn't searchable.
2. **Kotlin/JS with Compose HTML (DOM).** Lighter and more web-native, but only the logic is shared. Every future
   app needs its own UI.
3. **Plain web stack (TypeScript) plus a separate KMP core.** Does not meet the "use KMP" requirement for the site.

## Decision

Option 1. The site has one user, so SEO and first-load size matter little. Sharing the UI with future apps removes
the most duplicated work. Logic lives in `shared` with no Compose dependency, so a different UI toolkit can still
reuse it.

## Consequences

- New platforms add a target and an entry point; screens are reused.
- Headless UI checks need Chrome with SwiftShader WebGL (see AGENTS.md).
- Versions: Kotlin 2.4.x and Compose Multiplatform 1.13.x, pinned in `gradle/libs.versions.toml`.
