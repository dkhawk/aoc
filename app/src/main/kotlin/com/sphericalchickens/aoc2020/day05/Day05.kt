package com.sphericalchickens.aoc2020.day05

import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.readInputLines
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2020, Day 5: Binary Boarding
 *
 * Placeholder template for Day 5.
 */
fun main() {
    // --- Verification ---
    println("🧪 Running tests...")
    runTests()
    println("✅ Tests passed!")

    // --- Setup ---
    val puzzleInput = readInputLines("aoc2020/day05_input.txt")
    println("\n--- Advent of Code 2020, Day 5: Binary Boarding ---")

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
    // TODO: Implement Part 1 — decode each BSP boarding pass (row * 8 + col) and return the max ID.
    return 0
}

fun part2(input: List<String>): Int {
    // TODO: Implement Part 2 — find the single missing seat ID whose +1 and -1 neighbors exist.
    return 0
}

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Executes checks to validate the core logic against the problem statement examples.
 */
private fun runTests() {
    // Individual boarding pass seat ID examples:
    // FBFBBFFRLR -> row 44, col 5 -> 357
    // BFFFBBFRRR -> row 70, col 7 -> 567
    // FFFBBBFRRR -> row 14, col 7 -> 119
    // BBFFBBFRLL -> row 102, col 4 -> 820
    check("Part 1: single pass FBFBBFFRLR", 357, part1(listOf("FBFBBFFRLR")))
    check("Part 1: single pass BFFFBBFRRR", 567, part1(listOf("BFFFBBFRRR")))
    check("Part 1: single pass FFFBBBFRRR", 119, part1(listOf("FFFBBBFRRR")))
    check("Part 1: single pass BBFFBBFRLL", 820, part1(listOf("BBFFBBFRLL")))

    val samplePasses = listOf("FBFBBFFRLR", "BFFFBBFRRR", "FFFBBBFRRR", "BBFFBBFRLL")
    check("Part 1: max seat ID across examples", 820, part1(samplePasses))

    // Consecutive seat IDs 8, 9, [10 missing], 11, 12
    val gapPasses = listOf(
        "FFFFFFBLLL", // 8  (row 1, col 0)
        "FFFFFFBLLR", // 9  (row 1, col 1)
        "FFFFFFBLRR", // 11 (row 1, col 3)
        "FFFFFFBRLL", // 12 (row 1, col 4)
    )
    check("Part 2: detects missing interior seat 10", 10, part2(gapPasses))
}
