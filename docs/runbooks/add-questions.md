# Runbook: add questions to track

1. Get the NeetCode slug, which is the last part of `https://neetcode.io/problems/<slug>`. A new folder in
   `aapunain/neetcode-submissions/Data Structures & Algorithms/` uses the same slug.
2. Look up the metadata: `node scripts/neetcode-catalog.mjs <slug> [...]`. It prints the title, topic, difficulty,
   and `index` (position in NeetCode's full list).
3. In `shared/src/commonMain/kotlin/io/github/aapunain/neetrevision/catalog/QuestionCatalog.kt`, insert one
   `q(...)` line per question inside its topic block, so that the `index` values within the topic stay ascending.
   Run the script on the neighboring slugs to compare. Course problems that aren't in the list (the script reports
   "not in NeetCode problem list") go at the end of their topic.
4. If the topic block doesn't exist yet, add it in `Topic` enum order. If the topic is new on NeetCode, add it to the
   `Topic` enum in NeetCode 250 roadmap order.
5. Update the expected count in `QuestionCatalogTest.containsTheSolvedProblemsSeed`.
6. Run `./gradlew spotlessApply check`. Commit with `feat: track <n> more questions`, `git pull --rebase`, then push.

Never change or remove an existing slug: `data/progress.json` refers to slugs. To stop tracking a question, remove
its line. Its old progress entries stay in the file harmlessly.
