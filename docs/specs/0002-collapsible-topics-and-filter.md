# 0002. Collapsible topic sections and status filter

- Status: Done
- Requirement IDs: R7, R8
- Date: 2026-12-25

## Goal

Let the owner focus on remaining or completed problems by filtering between All, Not revised, and Revised, and by
collapsing or expanding individual (or all) category sections.

## Owner answers

- Requested directly: make category revision sections collapsible and expandable, and add a filter for not revised and
  revised.

## Behavior

- A filter bar sits above the topic list with three options showing live counts for the selected revision:
  - `All (<total>)` (default)
  - `Not revised (<remaining>)`
  - `Revised (<done>)`
- Filtering hides categories that have zero matching problems. Each visible category header still shows its overall
  `done / total` count and progress bar for the selected revision so topic progress stays accurate.
- When no problems match the selected filter, a short empty-state message is shown instead of category cards.
- Clicking a category card header toggles whether its problem rows are shown or hidden. A chevron on the header
  indicates expanded (pointing down) vs. collapsed (pointing right). All categories start expanded.
- A `Collapse all` / `Expand all` action on the filter bar toggles all currently visible categories at once.
- Both filter and collapse state are in-memory view state only; `data/progress.json` is unchanged.
- Overall header progress (`X / Y revised in Revision N`) always reflects the full revision, regardless of filter or
  collapsed state.

## Design notes

- `shared/src/commonMain/.../domain/RevisionRules.kt`: add `RevisionFilter` enum, `FilteredTopicSection`, and
  `RevisionRules.filterSections(sections, filter)`.
- `shared/src/commonMain/.../presentation/TrackerUiState.kt`: add `filter`, `collapsedTopics`, and computed
  `notRevisedCount`, `visibleSections`, and `allVisibleCollapsed`.
- `shared/src/commonMain/.../presentation/TrackerViewModel.kt`: add `setFilter`, `toggleTopicCollapsed`, and
  `toggleAllTopics`.
- `composeApp/src/commonMain/.../ui/TrackerScreen.kt`: add `FilterBar` and make `TopicCard` header clickable with a
  Canvas-drawn chevron (no new icon dependencies) and `AnimatedVisibility` for the rows.
- All colors come from `NeetCodeColors` / `MaterialTheme.colorScheme`.
- No schema changes, no new dependencies, no ADR needed.

## Acceptance criteria

- [x] Each category section header toggles collapse/expand and displays a clear chevron indicator.
- [x] A `Collapse all` / `Expand all` button toggles all currently visible categories.
- [x] Filter pills (`All`, `Not revised`, `Revised`) show counts and filter rows and empty categories immediately.
- [x] Marking a problem done or undoing it immediately updates counts and visible rows under the active filter.
- [x] Header progress and per-category `done / total` progress bars always reflect overall revision totals.
- [x] An empty-state message is displayed when no questions match the active filter.
- [x] `data/progress.json` schema is unchanged.

## Test plan

- Unit tests in `shared/src/commonTest/.../domain/RevisionRulesTest.kt` for `filterSections` across all filters,
  preserving overall counts, hiding empty topics, and handling empty results.
- Unit tests in `shared/src/commonTest/.../presentation/TrackerViewModelTest.kt` for `setFilter`, live updates on
  `setDone`, `toggleTopicCollapsed`, `toggleAllTopics`, and persistence across revision switching.
- Visual verification via headless Chrome screenshots of the production Wasm bundle (default expanded, filtered
  `Not revised`, and collapsed states).
