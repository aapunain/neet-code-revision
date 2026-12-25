package io.github.aapunain.neetrevision.domain

import io.github.aapunain.neetrevision.model.ProgressData
import io.github.aapunain.neetrevision.model.Question
import io.github.aapunain.neetrevision.model.Revision
import io.github.aapunain.neetrevision.model.Topic

/** Pure business rules for revisions. No I/O; everything here is unit-tested. */
object RevisionRules {
    /** The active (latest) revision, or null if none has been started. */
    fun currentRevision(data: ProgressData): Revision? = data.revisions.maxByOrNull { it.number }

    /** Guarantees at least one revision exists, starting revision 1 when the data is empty. */
    fun ensureStarted(
        data: ProgressData,
        nowIso: String,
    ): ProgressData = if (data.revisions.isEmpty()) startNewRevision(data, nowIso) else data

    /** Starts the next revision with every question reset to not done. Older revisions are kept as history. */
    fun startNewRevision(
        data: ProgressData,
        nowIso: String,
    ): ProgressData {
        val next = (currentRevision(data)?.number ?: 0) + 1
        return data.copy(revisions = data.revisions + Revision(number = next, startedAt = nowIso))
    }

    /** Sets [slug] done/not done in the active revision. Past revisions are read-only. */
    fun setDone(
        data: ProgressData,
        slug: String,
        done: Boolean,
    ): ProgressData {
        val current = requireNotNull(currentRevision(data)) { "No revision started" }
        val completed = current.completed.toMutableSet()
        if (done) completed += slug else completed -= slug
        val updated = current.copy(completed = completed.sorted())
        return data.copy(revisions = data.revisions.map { if (it.number == current.number) updated else it })
    }

    /** Groups [questions] by topic in [Topic] order, preserving catalog order inside each topic. */
    fun sections(
        questions: List<Question>,
        revision: Revision?,
    ): List<TopicSection> {
        val done = revision?.completed?.toSet().orEmpty()
        val byTopic = questions.groupBy { it.topic }
        return Topic.entries.mapNotNull { topic ->
            byTopic[topic]?.let { items ->
                TopicSection(topic, items.map { QuestionItem(it, isDone = it.slug in done) })
            }
        }
    }

    /** Returns sections containing at least one item matching [filter], keeping each topic's overall counts. */
    fun filterSections(
        sections: List<TopicSection>,
        filter: RevisionFilter,
    ): List<FilteredTopicSection> =
        sections.mapNotNull { section ->
            val matching =
                when (filter) {
                    RevisionFilter.ALL -> section.items
                    RevisionFilter.NOT_REVISED -> section.items.filter { !it.isDone }
                    RevisionFilter.REVISED -> section.items.filter { it.isDone }
                }
            if (matching.isEmpty()) {
                null
            } else {
                FilteredTopicSection(
                    topic = section.topic,
                    items = matching,
                    doneCount = section.doneCount,
                    total = section.total,
                )
            }
        }
}

enum class RevisionFilter(
    val label: String,
) {
    ALL("All"),
    NOT_REVISED("Not revised"),
    REVISED("Revised"),
}

data class QuestionItem(
    val question: Question,
    val isDone: Boolean,
)

data class TopicSection(
    val topic: Topic,
    val items: List<QuestionItem>,
) {
    val doneCount: Int get() = items.count { it.isDone }
    val total: Int get() = items.size
}

data class FilteredTopicSection(
    val topic: Topic,
    val items: List<QuestionItem>,
    val doneCount: Int,
    val total: Int,
)
