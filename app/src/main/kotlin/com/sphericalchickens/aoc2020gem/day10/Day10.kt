package com.sphericalchickens.aoc2020gem.day10

import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.readInputLines
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2020, Day 10: Adapter Array (Gemini Solution)
 *
 * Chains joltage adapters from the wall outlet (`0`) to the device's built-in adapter (`max + 3`),
 * where each step may increase joltage by `1`, `2`, or `3`:
 * - **Part 1:** Use every adapter and multiply the count of 1-jolt gaps by the count of 3-jolt gaps.
 * - **Part 2:** Count all distinct valid adapter subsets connecting `0` to `max + 3`.
 */
fun main() {
    // --- Verification ---
    println("🧪 Running tests...")
    runTests()
    println("✅ Tests passed!")

    // --- Setup ---
    val puzzleInput = readInputLines("aoc2020/day10_input.txt")
    println("\n--- Advent of Code 2020, Day 10: Adapter Array (Gemini Solution) ---")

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

private const val MAX_JOLT_STEP = 3

/**
 * Connects every adapter in ascending order and returns `(1-jolt differences) * (3-jolt differences)`.
 */
fun part1(input: List<String>): Int {
    val chain = buildSortedChain(input)
    var oneJoltDiffs = 0
    var threeJoltDiffs = 0

    for (i in 1 until chain.size) {
        when (val diff = chain[i] - chain[i - 1]) {
            1 -> oneJoltDiffs++
            3 -> threeJoltDiffs++
            2 -> Unit // Valid gap, not tallied in the Part 1 product.
            else -> error("Invalid joltage jump of $diff between ${chain[i - 1]} and ${chain[i]}")
        }
    }

    return oneJoltDiffs * threeJoltDiffs
}

/**
 * Counts the total number of distinct valid adapter arrangements using bottom-up dynamic programming.
 *
 * Because joltage strictly increases along the sorted chain, the adapters form a DAG where
 * `ways[i]` equals the sum of `ways[j]` for all preceding adapters `j < i` within [MAX_JOLT_STEP]
 * jolts. At most 3 predecessors can qualify per adapter, so the DP phase runs in `O(n)` time and
 * `O(n)` space using `Long` to hold multi-trillion arrangement counts safely.
 */
fun part2(input: List<String>): Long {
    val chain = buildSortedChain(input)
    val ways = LongArray(chain.size)
    ways[0] = 1L

    for (i in 1 until chain.size) {
        var total = 0L
        var prev = i - 1
        while (prev >= 0 && chain[i] - chain[prev] <= MAX_JOLT_STEP) {
            total += ways[prev]
            prev--
        }
        ways[i] = total
    }

    return ways.last()
}

/**
 * Returns the sorted adapter chain bracketed by the charging outlet (`0`) and built-in device
 * adapter (`max + 3`).
 */
private fun buildSortedChain(input: List<String>): IntArray {
    val adapters = input.map { it.trim().toInt() }.sorted()
    val deviceRating = (adapters.lastOrNull() ?: 0) + MAX_JOLT_STEP
    return IntArray(adapters.size + 2) { index ->
        when (index) {
            0 -> 0
            adapters.size + 1 -> deviceRating
            else -> adapters[index - 1]
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Validates both gap distributions and arrangement counts against both official examples.
 */
private fun runTests() {
    val smallExample = """
        16
        10
        15
        5
        1
        11
        7
        19
        6
        12
        4
    """.trimIndent().lines()

    val largerExample = """
        28
        33
        18
        42
        31
        14
        46
        20
        48
        47
        24
        23
        49
        45
        19
        38
        39
        11
        1
        32
        25
        35
        8
        17
        7
        9
        4
        2
        34
        10
        3
    """.trimIndent().lines()

    check("Part 1: small example (7 * 5)", 35, part1(smallExample))
    check("Part 1: larger example (22 * 10)", 220, part1(largerExample))
    check("Part 2: small example arrangements", 8L, part2(smallExample))
    check("Part 2: larger example arrangements", 19208L, part2(largerExample))
}
