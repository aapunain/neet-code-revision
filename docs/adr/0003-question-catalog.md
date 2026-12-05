# 0003. Question catalog in Kotlin source, ordered like NeetCode

- Status: Accepted
- Date: 2026-12-05

## Context

The site must list the owner's solved problems by topic, in the same order as NeetCode's practice list. The solved
list comes from `aapunain/neetcode-submissions` (one folder per NeetCode slug). NeetCode's "Solved" filter needs a
login, and NeetCode has no public API, but its site bundle contains the full ordered problem list.

## Decision

- `QuestionCatalog.kt` holds the tracked questions as Kotlin code. It is type-safe, needs no runtime loading, and
  tests check it (unique slugs, topic grouping).
- Topic order is the NeetCode 250 roadmap order (`Topic` enum). Inside a topic, questions follow NeetCode's full list
  order. The NeetCode 250 is an ordered subset of that list, so its relative order is preserved. Solved problems
  outside the NeetCode 250 go where the full list puts them.
- `heap` (Design Min Heap) is a NeetCode course problem, not in the list, so it goes at the end of its topic.
- The seed has 102 problems: 89 from the NeetCode 250 and 13 extras.
- `scripts/neetcode-catalog.mjs` gives future agents the metadata and positions they need to add problems.

## Consequences

Adding questions means a code change and a deploy, which is acceptable while agents maintain the list. If the owner
later wants to add questions from the UI, move the catalog to data (record that in a new ADR).
