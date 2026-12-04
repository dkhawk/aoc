package com.sphericalchickens.aoc2020.day10

import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.readInputLines
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2020, Day 10: Adapter Array
 *
 * Placeholder template for Day 10.
 */
fun main() {
    // --- Verification ---
    println("🧪 Running tests...")
    runTests()
    println("✅ Tests passed!")

    // --- Setup ---
    val puzzleInput = readInputLines("aoc2020/day10_input.txt")
    println("\n--- Advent of Code 2020, Day 10: Adapter Array ---")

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

fun part1(input: List<String>): Int {
    // TODO: Implement Part 1 — chain all adapters (0 .. max+3) and return (1-jolt diffs) * (3-jolt diffs).
    return 0
}

fun part2(input: List<String>): Long {
    // TODO: Implement Part 2 — count all distinct valid adapter arrangements connecting 0 to max+3.
    return 0L
}

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Executes checks to validate the core logic against the problem statement examples.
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

    // Small: 7 one-jolt * 5 three-jolt = 35; Larger: 22 * 10 = 220
    check("Part 1: small example (7 * 5)", 35, part1(smallExample))
    check("Part 1: larger example (22 * 10)", 220, part1(largerExample))

    check("Part 2: small example arrangements", 8L, part2(smallExample))
    check("Part 2: larger example arrangements", 19208L, part2(largerExample))
}
