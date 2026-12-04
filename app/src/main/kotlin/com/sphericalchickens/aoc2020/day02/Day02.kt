package com.sphericalchickens.aoc2020.day02

import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.readInputLines
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2020, Day 2: Password Philosophy
 *
 * Placeholder template for Day 2.
 */
fun main() {
    // --- Verification ---
    println("🧪 Running tests...")
    runTests()
    println("✅ Tests passed!")

    // --- Setup ---
    val puzzleInput = readInputLines("aoc2020/day02_input.txt")
    println("\n--- Advent of Code 2020, Day 2: Password Philosophy ---")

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
    // TODO: Implement Part 1 — count passwords where the policy letter occurs within min..max times.
    return 0
}

fun part2(input: List<String>): Int {
    // TODO: Implement Part 2 — count passwords where the policy letter occurs at exactly one of the two 1-based positions.
    return 0
}

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Executes checks to validate the core logic against the problem statement examples.
 */
private fun runTests() {
    val exampleInput = """
        1-3 a: abcde
        1-3 b: cdefg
        2-9 c: ccccccccc
    """.trimIndent().lines()

    // Valid in Part 1: abcde (1 'a'), ccccccccc (9 'c')
    check("Part 1: example password list", 2, part1(exampleInput))

    // Valid in Part 2: only abcde (pos 1 is 'a', pos 3 is 'c')
    check("Part 2: example password list", 1, part2(exampleInput))
}
