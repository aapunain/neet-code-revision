package io.github.aapunain.neetrevision.catalog

import io.github.aapunain.neetrevision.model.Difficulty
import io.github.aapunain.neetrevision.model.Question
import io.github.aapunain.neetrevision.model.Topic

/**
 * Questions tracked for revision, in display order.
 *
 * Order rule: topics follow [Topic] (NeetCode 250 roadmap order). Inside a topic, questions follow
 * the order of NeetCode's full problem list, of which the NeetCode 250 is an ordered subset.
 * Course problems that are not in that list (e.g. `heap`) go at the end of their topic.
 *
 * To add a question, run `node scripts/neetcode-catalog.mjs <slug>` to get its metadata and
 * position, then insert it here. See docs/runbooks/add-questions.md.
 */
object QuestionCatalog {
    val questions: List<Question> =
        listOf(
            // Arrays & Hashing
            q("duplicate-integer", "Contains Duplicate", Topic.ARRAYS_AND_HASHING, Difficulty.EASY),
            q("is-anagram", "Valid Anagram", Topic.ARRAYS_AND_HASHING, Difficulty.EASY),
            q("two-integer-sum", "Two Sum", Topic.ARRAYS_AND_HASHING, Difficulty.EASY),
            q("longest-common-prefix", "Longest Common Prefix", Topic.ARRAYS_AND_HASHING, Difficulty.EASY),
            q("anagram-groups", "Group Anagrams", Topic.ARRAYS_AND_HASHING, Difficulty.MEDIUM),
            q(
                "find-all-numbers-disappeared-in-an-array",
                "Find All Numbers Disappeared in An Array",
                Topic.ARRAYS_AND_HASHING,
                Difficulty.EASY,
            ),
            q("check-if-array-is-sorted-and-rotated", "Check if Array Is Sorted and Rotated", Topic.ARRAYS_AND_HASHING, Difficulty.EASY),
            q("sort-an-array", "Sort an Array", Topic.ARRAYS_AND_HASHING, Difficulty.MEDIUM),
            q("sort-colors", "Sort Colors", Topic.ARRAYS_AND_HASHING, Difficulty.MEDIUM),
            q("string-encode-and-decode", "Encode and Decode Strings", Topic.ARRAYS_AND_HASHING, Difficulty.MEDIUM),
            q("products-of-array-discluding-self", "Product of Array Except Self", Topic.ARRAYS_AND_HASHING, Difficulty.MEDIUM),
            q("valid-sudoku", "Valid Sudoku", Topic.ARRAYS_AND_HASHING, Difficulty.MEDIUM),
            q("longest-consecutive-sequence", "Longest Consecutive Sequence", Topic.ARRAYS_AND_HASHING, Difficulty.MEDIUM),
            q("largest-number", "Largest Number", Topic.ARRAYS_AND_HASHING, Difficulty.MEDIUM),
            q("sort-characters-by-frequency", "Sort Characters By Frequency", Topic.ARRAYS_AND_HASHING, Difficulty.MEDIUM),
            q("first-missing-positive", "First Missing Positive", Topic.ARRAYS_AND_HASHING, Difficulty.HARD),
            // Two Pointers
            q("is-palindrome", "Valid Palindrome", Topic.TWO_POINTERS, Difficulty.EASY),
            q("remove-duplicates-from-sorted-array", "Remove Duplicates From Sorted Array", Topic.TWO_POINTERS, Difficulty.EASY),
            q("two-integer-sum-ii", "Two Sum II Input Array Is Sorted", Topic.TWO_POINTERS, Difficulty.MEDIUM),
            q("three-integer-sum", "3Sum", Topic.TWO_POINTERS, Difficulty.MEDIUM),
            q("max-water-container", "Container With Most Water", Topic.TWO_POINTERS, Difficulty.MEDIUM),
            // Sliding Window
            q("contains-duplicate-ii", "Contains Duplicate II", Topic.SLIDING_WINDOW, Difficulty.EASY),
            q("buy-and-sell-crypto", "Best Time to Buy And Sell Stock", Topic.SLIDING_WINDOW, Difficulty.EASY),
            q(
                "longest-substring-without-duplicates",
                "Longest Substring Without Repeating Characters",
                Topic.SLIDING_WINDOW,
                Difficulty.MEDIUM,
            ),
            q(
                "longest-repeating-substring-with-replacement",
                "Longest Repeating Character Replacement",
                Topic.SLIDING_WINDOW,
                Difficulty.MEDIUM,
            ),
            q("permutation-string", "Permutation In String", Topic.SLIDING_WINDOW, Difficulty.MEDIUM),
            // Stack
            q("validate-parentheses", "Valid Parentheses", Topic.STACK, Difficulty.EASY),
            q("minimum-stack", "Min Stack", Topic.STACK, Difficulty.MEDIUM),
            q("evaluate-reverse-polish-notation", "Evaluate Reverse Polish Notation", Topic.STACK, Difficulty.MEDIUM),
            q("daily-temperatures", "Daily Temperatures", Topic.STACK, Difficulty.MEDIUM),
            q("online-stock-span", "Online Stock Span", Topic.STACK, Difficulty.MEDIUM),
            q("car-fleet", "Car Fleet", Topic.STACK, Difficulty.MEDIUM),
            q("largest-rectangle-in-histogram", "Largest Rectangle In Histogram", Topic.STACK, Difficulty.HARD),
            // Binary Search
            q("binary-search", "Binary Search", Topic.BINARY_SEARCH, Difficulty.EASY),
            q("search-2d-matrix", "Search a 2D Matrix", Topic.BINARY_SEARCH, Difficulty.MEDIUM),
            q("eating-bananas", "Koko Eating Bananas", Topic.BINARY_SEARCH, Difficulty.MEDIUM),
            q("capacity-to-ship-packages-within-d-days", "Capacity to Ship Packages Within D Days", Topic.BINARY_SEARCH, Difficulty.MEDIUM),
            q("find-minimum-in-rotated-sorted-array", "Find Minimum In Rotated Sorted Array", Topic.BINARY_SEARCH, Difficulty.MEDIUM),
            q("find-target-in-rotated-sorted-array", "Search In Rotated Sorted Array", Topic.BINARY_SEARCH, Difficulty.MEDIUM),
            q("time-based-key-value-store", "Time Based Key Value Store", Topic.BINARY_SEARCH, Difficulty.MEDIUM),
            q(
                "find-first-and-last-position-of-element-in-sorted-array",
                "Find First And Last Position of Element In Sorted Array",
                Topic.BINARY_SEARCH,
                Difficulty.MEDIUM,
            ),
            // Linked List
            q("reverse-a-linked-list", "Reverse Linked List", Topic.LINKED_LIST, Difficulty.EASY),
            q("merge-two-sorted-linked-lists", "Merge Two Sorted Lists", Topic.LINKED_LIST, Difficulty.EASY),
            q("linked-list-cycle-detection", "Linked List Cycle", Topic.LINKED_LIST, Difficulty.EASY),
            q("middle-of-the-linked-list", "Middle of the Linked List", Topic.LINKED_LIST, Difficulty.EASY),
            q("reorder-linked-list", "Reorder List", Topic.LINKED_LIST, Difficulty.MEDIUM),
            q("remove-node-from-end-of-linked-list", "Remove Nth Node From End of List", Topic.LINKED_LIST, Difficulty.MEDIUM),
            q("copy-linked-list-with-random-pointer", "Copy List With Random Pointer", Topic.LINKED_LIST, Difficulty.MEDIUM),
            q("add-two-numbers", "Add Two Numbers", Topic.LINKED_LIST, Difficulty.MEDIUM),
            q("sort-list", "Sort List", Topic.LINKED_LIST, Difficulty.MEDIUM),
            q("design-circular-queue", "Design Circular Queue", Topic.LINKED_LIST, Difficulty.MEDIUM),
            q("lru-cache", "LRU Cache", Topic.LINKED_LIST, Difficulty.MEDIUM),
            // Trees
            q("invert-a-binary-tree", "Invert Binary Tree", Topic.TREES, Difficulty.EASY),
            q("depth-of-binary-tree", "Maximum Depth of Binary Tree", Topic.TREES, Difficulty.EASY),
            q("binary-tree-diameter", "Diameter of Binary Tree", Topic.TREES, Difficulty.EASY),
            q("balanced-binary-tree", "Balanced Binary Tree", Topic.TREES, Difficulty.EASY),
            q("same-binary-tree", "Same Tree", Topic.TREES, Difficulty.EASY),
            q("subtree-of-a-binary-tree", "Subtree of Another Tree", Topic.TREES, Difficulty.EASY),
            q("lowest-common-ancestor-of-a-binary-tree", "Lowest Common Ancestor of a Binary Tree", Topic.TREES, Difficulty.MEDIUM),
            q(
                "lowest-common-ancestor-in-binary-search-tree",
                "Lowest Common Ancestor of a Binary Search Tree",
                Topic.TREES,
                Difficulty.MEDIUM,
            ),
            q("level-order-traversal-of-binary-tree", "Binary Tree Level Order Traversal", Topic.TREES, Difficulty.MEDIUM),
            q("binary-tree-right-side-view", "Binary Tree Right Side View", Topic.TREES, Difficulty.MEDIUM),
            q("binary-tree-zigzag-level-order-traversal", "Binary Tree Zigzag Level Order Traversal", Topic.TREES, Difficulty.MEDIUM),
            q("count-good-nodes-in-binary-tree", "Count Good Nodes In Binary Tree", Topic.TREES, Difficulty.MEDIUM),
            q("valid-binary-search-tree", "Validate Binary Search Tree", Topic.TREES, Difficulty.MEDIUM),
            q("kth-smallest-integer-in-bst", "Kth Smallest Element In a Bst", Topic.TREES, Difficulty.MEDIUM),
            q(
                "binary-tree-from-preorder-and-inorder-traversal",
                "Construct Binary Tree From Preorder And Inorder Traversal",
                Topic.TREES,
                Difficulty.MEDIUM,
            ),
            q("binary-tree-maximum-path-sum", "Binary Tree Maximum Path Sum", Topic.TREES, Difficulty.HARD),
            q("serialize-and-deserialize-binary-tree", "Serialize And Deserialize Binary Tree", Topic.TREES, Difficulty.HARD),
            // Heap / Priority Queue
            q("kth-largest-integer-in-a-stream", "Kth Largest Element In a Stream", Topic.HEAP_PRIORITY_QUEUE, Difficulty.EASY),
            q("last-stone-weight", "Last Stone Weight", Topic.HEAP_PRIORITY_QUEUE, Difficulty.EASY),
            q("kth-largest-element-in-an-array", "Kth Largest Element In An Array", Topic.HEAP_PRIORITY_QUEUE, Difficulty.MEDIUM),
            q("task-scheduling", "Task Scheduler", Topic.HEAP_PRIORITY_QUEUE, Difficulty.MEDIUM),
            q(
                "least-number-of-unique-integers-after-k-removals",
                "Least Number of Unique Integers after K Removal",
                Topic.HEAP_PRIORITY_QUEUE,
                Difficulty.MEDIUM,
            ),
            q("find-median-in-a-data-stream", "Find Median From Data Stream", Topic.HEAP_PRIORITY_QUEUE, Difficulty.HARD),
            q("heap", "Design Min Heap", Topic.HEAP_PRIORITY_QUEUE, Difficulty.MEDIUM),
            // Backtracking
            q("subsets", "Subsets", Topic.BACKTRACKING, Difficulty.MEDIUM),
            q("combination-target-sum", "Combination Sum", Topic.BACKTRACKING, Difficulty.MEDIUM),
            q("combination-target-sum-ii", "Combination Sum II", Topic.BACKTRACKING, Difficulty.MEDIUM),
            q("combinations", "Combinations", Topic.BACKTRACKING, Difficulty.MEDIUM),
            q("permutations", "Permutations", Topic.BACKTRACKING, Difficulty.MEDIUM),
            q("subsets-ii", "Subsets II", Topic.BACKTRACKING, Difficulty.MEDIUM),
            q("permutations-ii", "Permutations II", Topic.BACKTRACKING, Difficulty.MEDIUM),
            q("generate-parentheses", "Generate Parentheses", Topic.BACKTRACKING, Difficulty.MEDIUM),
            q("search-for-word", "Word Search", Topic.BACKTRACKING, Difficulty.MEDIUM),
            q("palindrome-partitioning", "Palindrome Partitioning", Topic.BACKTRACKING, Difficulty.MEDIUM),
            q("restore-ip-addresses", "Restore IP Addresses", Topic.BACKTRACKING, Difficulty.MEDIUM),
            q("combinations-of-a-phone-number", "Letter Combinations of a Phone Number", Topic.BACKTRACKING, Difficulty.MEDIUM),
            q("n-queens", "N Queens", Topic.BACKTRACKING, Difficulty.HARD),
            q("n-queens-ii", "N Queens II", Topic.BACKTRACKING, Difficulty.HARD),
            // Tries
            q("implement-prefix-tree", "Implement Trie Prefix Tree", Topic.TRIES, Difficulty.MEDIUM),
            q("design-word-search-data-structure", "Design Add And Search Words Data Structure", Topic.TRIES, Difficulty.MEDIUM),
            q("counting-words-with-a-given-prefix", "Counting Words With a Given Prefix", Topic.TRIES, Difficulty.EASY),
            // 1-D Dynamic Programming
            q("climbing-stairs", "Climbing Stairs", Topic.DP_1D, Difficulty.EASY),
            // Intervals
            q("merge-intervals", "Merge Intervals", Topic.INTERVALS, Difficulty.MEDIUM),
            // Math & Geometry
            q("rotate-matrix", "Rotate Image", Topic.MATH_AND_GEOMETRY, Difficulty.MEDIUM),
            q("spiral-matrix", "Spiral Matrix", Topic.MATH_AND_GEOMETRY, Difficulty.MEDIUM),
            q("set-zeroes-in-matrix", "Set Matrix Zeroes", Topic.MATH_AND_GEOMETRY, Difficulty.MEDIUM),
            q("non-cyclical-number", "Happy Number", Topic.MATH_AND_GEOMETRY, Difficulty.EASY),
            q("plus-one", "Plus One", Topic.MATH_AND_GEOMETRY, Difficulty.EASY),
            q("pow-x-n", "Pow(x, n)", Topic.MATH_AND_GEOMETRY, Difficulty.MEDIUM),
            // Bit Manipulation
            q("missing-number", "Missing Number", Topic.BIT_MANIPULATION, Difficulty.EASY),
        )

    private val bySlug: Map<String, Question> = questions.associateBy { it.slug }

    fun find(slug: String): Question? = bySlug[slug]
}

private fun q(
    slug: String,
    title: String,
    topic: Topic,
    difficulty: Difficulty,
) = Question(slug, title, topic, difficulty)
