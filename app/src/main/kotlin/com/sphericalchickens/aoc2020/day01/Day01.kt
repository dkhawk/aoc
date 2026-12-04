package com.sphericalchickens.aoc2020.day01

import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.readInputLines
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2020, Day 1: Report Repair
 *
 * Finds the two entries (Part 1) and three entries (Part 2) in an expense report that sum to 2020
 * and returns their product.
 */
fun main() {
    // --- Verification ---
    println("🧪 Running tests...")
    runTests()
    println("✅ Tests passed!")

    // --- Setup ---
    val puzzleInput = readInputLines("aoc2020/day01_input.txt")
    println("\n--- Advent of Code 2020, Day 1: Report Repair ---")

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

fun part1(input: List<String>): Long {
    val numbers = input.map { it.toInt() }.toSet()

    val target = 2020

    return findSumPair(numbers, target)!!.let { a -> a.toLong() * (target - a) }
}

private fun findSumPair(numbers: Set<Int>, target: Int): Int? {
    return numbers.firstOrNull() { n ->
        n != target / 2 && (target - n) in numbers
    }
}

fun part2(input: List<String>): Long {
    val numbers = input.map { it.toInt() }.toSet()

    for (a in numbers) {
        val t = 2020 - a

        val c = findSumPair(numbers, t)

        if (c != null) {
            val b = t - c
            return a.toLong() * b * c
        }
    }

    error("No solution found")
}

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Executes checks to validate the core logic against the problem statement examples.
 */
private fun runTests() {
    val exampleInput = """
        1721
        979
        366
        299
        675
        1456
    """.trimIndent().lines()

    // 1721 + 299 = 2020 -> 1721 * 299 = 514579
    check("Part 1: example expense report", 514579L, part1(exampleInput))

    // Edge case: 1010 appears only once and must not pair with itself; actual pair is 1000 + 1020.
    val halfTargetEdgeCase = listOf("1010", "1000", "1020")
    check("Part 1: ignores single half-target entry", 1020000L, part1(halfTargetEdgeCase))

    // 979 + 366 + 675 = 2020 -> 979 * 366 * 675 = 241861950
    check("Part 2: example expense report", 241861950L, part2(exampleInput))
}
