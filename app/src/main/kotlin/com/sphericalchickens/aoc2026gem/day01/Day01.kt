package com.sphericalchickens.aoc2026gem.day01

import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.readInputLines
import java.util.PriorityQueue
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2026, Day 1: Dusty Shed (Gemini Solution)
 *
 * Identifies the three most common container IDs (Part 1) and the three least common container IDs
 * (Part 2) from the shed's inventory list and returns the product of each trio.
 *
 * ## Literate Walkthrough
 *
 * ### 1. Streaming Frequency Counting
 * Rather than allocating intermediate lists for trimming, filtering, and integer conversion before
 * manually mutating a map, [countContainerIds] processes the input lazily via [Sequence.groupingBy]
 * and [Grouping.eachCount]. Every line is parsed once directly into an immutable `Map<Long, Int>`
 * mapping container IDs to their occurrence counts.
 *
 * ### 2. Bounded Selection Instead of Full Sorting
 * Both parts only need the extreme `k = 3` IDs out of `u` unique container IDs. Sorting all `u`
 * entries costs `O(u log u)` time and allocates a full sorted copy of the entry set. Instead,
 * [selectExtremeIds] maintains a tiny bounded [PriorityQueue] of size `k` (`3`), evicting the
 * least-desirable candidate whenever the heap grows to `k + 1`. Because `k` is a small constant,
 * selecting the top or bottom `k` entries runs in `O(u log k) = O(u)` time and `O(k) = O(1)`
 * auxiliary space beyond the frequency map.
 *
 * ### 3. Self-Documenting Selection Policy
 * Passing a raw comparator to a min-heap can easily invert the reader's intuition (keeping the
 * largest elements requires evicting the smallest). Encapsulating the eviction policy inside
 * [FrequencyOrder] makes the call sites in [part1] and [part2] read directly as domain intent:
 * `MOST_COMMON` vs. `LEAST_COMMON`.
 */
fun main() {
    // --- Verification ---
    println("🧪 Running tests...")
    runTests()
    println("✅ Tests passed!")

    // --- Setup ---
    val puzzleInput = readInputLines("aoc2026/day01_input.txt")
    println("\n--- Advent of Code 2026, Day 1: Dusty Shed (Gemini Solution) ---")

    // --- Part 1 ---
    val (part1Result, part1Duration) = measureTimedValue {
        part1(puzzleInput)
    }
    println("🎁 Part 1: $part1Result")
    println("Part 1 runtime: ${formatDuration(part1Duration)}")

    // --- Part 2 ---
    val (part2Result, part2Duration) = measureTimedValue {
        part2(puzzleInput)
    }
    println("🎀 Part 2: $part2Result")
    println("Part 2 runtime: ${formatDuration(part2Duration)}")
}

// ---------------------------------------------------------------------------------------------
// Core Logic
// ---------------------------------------------------------------------------------------------

private const val TARGET_ID_COUNT = 3

/**
 * Defines which extreme of the frequency distribution to retain in a bounded heap.
 *
 * A Java/Kotlin [PriorityQueue] always removes its *minimum* element according to its comparator.
 * Naming the property [evictionOrder] makes it explicit that retaining the highest-frequency IDs
 * requires evicting the lowest frequency first, and vice versa.
 */
private enum class FrequencyOrder(val evictionOrder: Comparator<Map.Entry<Long, Int>>) {
    /** Keeps the most frequent container IDs by evicting the lowest count whenever the heap overflows. */
    MOST_COMMON(compareBy { it.value }),

    /** Keeps the least frequent container IDs by evicting the highest count whenever the heap overflows. */
    LEAST_COMMON(compareByDescending { it.value }),
}

/**
 * Computes the product of the [TARGET_ID_COUNT] most frequent container IDs in [input].
 */
fun part1(input: List<String>): Long =
    productOfExtremeIds(countContainerIds(input), TARGET_ID_COUNT, FrequencyOrder.MOST_COMMON)

/**
 * Computes the product of the [TARGET_ID_COUNT] least frequent container IDs in [input].
 */
fun part2(input: List<String>): Long =
    productOfExtremeIds(countContainerIds(input), TARGET_ID_COUNT, FrequencyOrder.LEAST_COMMON)

/**
 * Parses non-blank numeric lines lazily and counts how many times each container ID appears.
 *
 * Parsing directly into [Long] avoids repeated `Int`-to-`Long` widening during multiplication
 * and protects against 32-bit overflow if IDs are large.
 */
private fun countContainerIds(input: List<String>): Map<Long, Int> =
    input.asSequence()
        .map(String::trim)
        .filter(String::isNotEmpty)
        .map { line ->
            line.toLongOrNull() ?: throw IllegalArgumentException("Invalid container ID: '$line'")
        }
        .groupingBy { it }
        .eachCount()

/**
 * Selects [count] IDs according to [order] and multiplies them together.
 */
private fun productOfExtremeIds(
    frequencies: Map<Long, Int>,
    count: Int,
    order: FrequencyOrder,
): Long = selectExtremeIds(frequencies, count, order)
    .fold(1L) { product, id -> product * id }

/**
 * Selects the [count] container IDs matching [order] in `O(u log count)` time and `O(count)`
 * extra space, where `u` is the number of distinct IDs in [frequencies].
 */
private fun selectExtremeIds(
    frequencies: Map<Long, Int>,
    count: Int,
    order: FrequencyOrder,
): List<Long> {
    require(count > 0) { "Selection count must be positive, got $count." }
    require(frequencies.size >= count) {
        "Expected at least $count distinct container IDs, but found ${frequencies.size}."
    }

    // Reserve capacity `count + 1` so inserting before polling never triggers an internal resize.
    val boundedHeap = PriorityQueue(count + 1, order.evictionOrder)
    for (entry in frequencies.entries) {
        boundedHeap.add(entry)
        if (boundedHeap.size > count) {
            boundedHeap.poll()
        }
    }

    return boundedHeap.map { it.key }
}

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Executes checks to validate the core logic against the problem statement examples and edge cases.
 */
private fun runTests() {
    val exampleInput = """
        57
        57
        55
        57
        76
        78
        57
        45
        43
        78
        43
        76
        43
        78
        57
        45
        57
        76
        43
        43
        76
    """.trimIndent().lines()

    check("Part 1 example (76 * 57 * 43)", part1(exampleInput) == 186276L)
    check("Part 2 example (45 * 78 * 55)", part2(exampleInput) == 193050L)

    // Exact minimum distinct IDs (k = 3): both parts must multiply all three IDs.
    val minimalInput = listOf("2", "3", "3", "5", "5", "5")
    check("Part 1 minimal distinct set", part1(minimalInput) == 30L)
    check("Part 2 minimal distinct set", part2(minimalInput) == 30L)
}
