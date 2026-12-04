package com.sphericalchickens.aoc2020.day09

import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.readInputLines
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2020, Day 9: Encoding Error
 *
 * Placeholder template for Day 9.
 */
fun main() {
    // --- Verification ---
    println("🧪 Running tests...")
    runTests()
    println("✅ Tests passed!")

    // --- Setup ---
    val puzzleInput = readInputLines("aoc2020/day09_input.txt")
    println("\n--- Advent of Code 2020, Day 9: Encoding Error ---")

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

fun part1(input: List<String>, preambleSize: Int = 25): Long {
    // TODO: Implement Part 1 — find the first number not expressible as the sum of two distinct numbers in the prior window.
    return 0L
}

fun part2(input: List<String>, preambleSize: Int = 25): Long {
    // TODO: Implement Part 2 — find a contiguous range (>= 2 numbers) summing to Part 1's answer and return min + max.
    return 0L
}

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Executes checks to validate the core logic against the problem statement examples.
 */
private fun runTests() {
    val exampleInput = """
        35
        20
        15
        25
        47
        40
        62
        55
        65
        95
        102
        117
        150
        182
        127
        219
        299
        277
        309
        576
    """.trimIndent().lines()

    // With preamble size 5, 127 is the first invalid number; 15..40 sums to 127 -> 15 + 47 = 62.
    check("Part 1: first invalid number (preamble 5)", 127L, part1(exampleInput, preambleSize = 5))
    check("Part 2: encryption weakness (preamble 5)", 62L, part2(exampleInput, preambleSize = 5))
}
