package io.github.aapunain.neetrevision.model

/**
 * A problem tracked for revision.
 *
 * @property slug NeetCode problem slug, the stable ID used in persisted progress. Never rename an existing slug.
 */
data class Question(
    val slug: String,
    val title: String,
    val topic: Topic,
    val difficulty: Difficulty,
) {
    val neetCodeUrl: String get() = "$NEETCODE_PROBLEM_BASE_URL$slug"

    companion object {
        const val NEETCODE_PROBLEM_BASE_URL = "https://neetcode.io/problems/"
    }
}

enum class Difficulty(
    val label: String,
) {
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard"),
}

/** NeetCode topics. Declaration order is the display order (same as the NeetCode 250 roadmap). */
enum class Topic(
    val title: String,
) {
    ARRAYS_AND_HASHING("Arrays & Hashing"),
    TWO_POINTERS("Two Pointers"),
    SLIDING_WINDOW("Sliding Window"),
    STACK("Stack"),
    BINARY_SEARCH("Binary Search"),
    LINKED_LIST("Linked List"),
    TREES("Trees"),
    HEAP_PRIORITY_QUEUE("Heap / Priority Queue"),
    BACKTRACKING("Backtracking"),
    TRIES("Tries"),
    GRAPHS("Graphs"),
    ADVANCED_GRAPHS("Advanced Graphs"),
    DP_1D("1-D Dynamic Programming"),
    DP_2D("2-D Dynamic Programming"),
    GREEDY("Greedy"),
    INTERVALS("Intervals"),
    MATH_AND_GEOMETRY("Math & Geometry"),
    BIT_MANIPULATION("Bit Manipulation"),
}
