package io.github.aapunain.neetrevision.model

import kotlinx.serialization.Serializable

/**
 * Persisted revision progress. Serialized as `data/progress.json` in the repository.
 *
 * Schema changes must bump [CURRENT_SCHEMA_VERSION] and keep old files readable
 * (see docs/architecture.md, "Data file").
 */
@Serializable
data class ProgressData(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val revisions: List<Revision> = emptyList(),
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
    }
}

/**
 * One full pass over all tracked questions.
 *
 * @property number 1-based, increasing. The highest number is the active revision.
 * @property startedAt ISO-8601 UTC instant.
 * @property completed Slugs of questions marked done in this revision, kept sorted for stable diffs.
 */
@Serializable
data class Revision(
    val number: Int,
    val startedAt: String,
    val completed: List<String> = emptyList(),
)
