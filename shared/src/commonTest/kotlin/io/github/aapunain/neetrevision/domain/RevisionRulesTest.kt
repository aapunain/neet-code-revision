package io.github.aapunain.neetrevision.domain

import io.github.aapunain.neetrevision.model.Difficulty
import io.github.aapunain.neetrevision.model.ProgressData
import io.github.aapunain.neetrevision.model.Question
import io.github.aapunain.neetrevision.model.Revision
import io.github.aapunain.neetrevision.model.Topic
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertSame

class RevisionRulesTest {
    private val now = "2025-01-02T03:04:05Z"

    @Test
    fun ensureStartedCreatesRevisionOneOnlyWhenEmpty() {
        val started = RevisionRules.ensureStarted(ProgressData(), now)
        assertEquals(listOf(Revision(1, now)), started.revisions)
        assertSame(started, RevisionRules.ensureStarted(started, "later"))
    }

    @Test
    fun currentRevisionIsHighestNumber() {
        val data = ProgressData(revisions = listOf(Revision(2, now), Revision(1, now)))
        assertEquals(2, RevisionRules.currentRevision(data)?.number)
        assertNull(RevisionRules.currentRevision(ProgressData()))
    }

    @Test
    fun setDoneOnlyChangesCurrentRevisionAndKeepsSlugsSorted() {
        val data = ProgressData(revisions = listOf(Revision(1, now, listOf("a")), Revision(2, now)))
        val updated =
            RevisionRules
                .setDone(data, "c", done = true)
                .let { RevisionRules.setDone(it, "b", done = true) }
        assertEquals(listOf("a"), updated.revisions[0].completed)
        assertEquals(listOf("b", "c"), updated.revisions[1].completed)
        assertEquals(listOf("c"), RevisionRules.setDone(updated, "b", done = false).revisions[1].completed)
    }

    @Test
    fun setDoneIsIdempotent() {
        val data = RevisionRules.setDone(ProgressData(revisions = listOf(Revision(1, now))), "a", true)
        assertEquals(data, RevisionRules.setDone(data, "a", true))
    }

    @Test
    fun setDoneWithoutRevisionFails() {
        assertFailsWith<IllegalArgumentException> { RevisionRules.setDone(ProgressData(), "a", true) }
    }

    @Test
    fun startNewRevisionResetsStateAndKeepsHistory() {
        val data = ProgressData(revisions = listOf(Revision(1, now, listOf("a", "b"))))
        val next = RevisionRules.startNewRevision(data, "2025-02-01T00:00:00Z")
        assertEquals(listOf(1, 2), next.revisions.map { it.number })
        assertEquals(listOf("a", "b"), next.revisions[0].completed)
        assertEquals(emptyList(), next.revisions[1].completed)
        assertEquals("2025-02-01T00:00:00Z", next.revisions[1].startedAt)
    }

    @Test
    fun sectionsFollowTopicOrderAndMarkDone() {
        val questions =
            listOf(
                Question("t1", "Tree", Topic.TREES, Difficulty.EASY),
                Question("a1", "Array 1", Topic.ARRAYS_AND_HASHING, Difficulty.EASY),
                Question("a2", "Array 2", Topic.ARRAYS_AND_HASHING, Difficulty.HARD),
            )
        val sections = RevisionRules.sections(questions, Revision(1, now, listOf("a2")))
        assertEquals(listOf(Topic.ARRAYS_AND_HASHING, Topic.TREES), sections.map { it.topic })
        assertEquals(listOf("a1", "a2"), sections[0].items.map { it.question.slug })
        assertEquals(listOf(false, true), sections[0].items.map { it.isDone })
        assertEquals(1, sections[0].doneCount)
        assertEquals(2, sections[0].total)
    }

    @Test
    fun filterSectionsHidesEmptyTopicsAndPreservesOverallCounts() {
        val questions =
            listOf(
                Question("a1", "Array 1", Topic.ARRAYS_AND_HASHING, Difficulty.EASY),
                Question("a2", "Array 2", Topic.ARRAYS_AND_HASHING, Difficulty.HARD),
                Question("t1", "Tree 1", Topic.TREES, Difficulty.EASY),
            )
        val sections = RevisionRules.sections(questions, Revision(1, now, listOf("a2", "t1")))

        val all = RevisionRules.filterSections(sections, RevisionFilter.ALL)
        assertEquals(listOf(Topic.ARRAYS_AND_HASHING, Topic.TREES), all.map { it.topic })
        assertEquals(listOf("a1", "a2", "t1"), all.flatMap { it.items }.map { it.question.slug })

        val notRevised = RevisionRules.filterSections(sections, RevisionFilter.NOT_REVISED)
        assertEquals(listOf(Topic.ARRAYS_AND_HASHING), notRevised.map { it.topic })
        assertEquals(listOf("a1"), notRevised.single().items.map { it.question.slug })
        assertEquals(1, notRevised.single().doneCount)
        assertEquals(2, notRevised.single().total)

        val revised = RevisionRules.filterSections(sections, RevisionFilter.REVISED)
        assertEquals(listOf(Topic.ARRAYS_AND_HASHING, Topic.TREES), revised.map { it.topic })
        assertEquals(listOf("a2", "t1"), revised.flatMap { it.items }.map { it.question.slug })
        assertEquals(1, revised[0].doneCount)
        assertEquals(2, revised[0].total)
        assertEquals(1, revised[1].doneCount)
        assertEquals(1, revised[1].total)
    }

    @Test
    fun filterSectionsReturnsEmptyListWhenNoItemsMatch() {
        val questions = listOf(Question("a1", "Array 1", Topic.ARRAYS_AND_HASHING, Difficulty.EASY))
        val noneDone = RevisionRules.sections(questions, Revision(1, now, emptyList()))
        val allDone = RevisionRules.sections(questions, Revision(1, now, listOf("a1")))

        assertEquals(emptyList(), RevisionRules.filterSections(noneDone, RevisionFilter.REVISED))
        assertEquals(emptyList(), RevisionRules.filterSections(allDone, RevisionFilter.NOT_REVISED))
    }
}
