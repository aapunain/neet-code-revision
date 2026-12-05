package io.github.aapunain.neetrevision.catalog

import io.github.aapunain.neetrevision.model.Topic
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class QuestionCatalogTest {
    private val questions = QuestionCatalog.questions

    @Test
    fun slugsAreUnique() {
        val duplicates = questions.groupBy { it.slug }.filterValues { it.size > 1 }.keys
        assertTrue(duplicates.isEmpty(), "Duplicate slugs: $duplicates")
    }

    @Test
    fun slugsAreUrlSafe() {
        val invalid = questions.map { it.slug }.filterNot { Regex("[a-z0-9]+(-[a-z0-9]+)*").matches(it) }
        assertTrue(invalid.isEmpty(), "Invalid slugs: $invalid")
    }

    @Test
    fun questionsAreGroupedByTopicInRoadmapOrder() {
        val topicOrder = questions.map { it.topic }.distinct()
        assertEquals(topicOrder.sortedBy { it.ordinal }, topicOrder, "Topics must appear in Topic enum order")
        val ordinals = questions.map { it.topic.ordinal }
        assertEquals(ordinals.sorted(), ordinals, "Questions of one topic must be contiguous")
    }

    @Test
    fun containsTheSolvedProblemsSeed() {
        assertEquals(102, questions.size)
        assertEquals("duplicate-integer", questions.first().slug)
        assertEquals(Topic.ARRAYS_AND_HASHING, questions.first().topic)
    }

    @Test
    fun neetCodeUrlUsesSlug() {
        assertEquals("https://neetcode.io/problems/two-integer-sum", QuestionCatalog.find("two-integer-sum")?.neetCodeUrl)
    }
}
