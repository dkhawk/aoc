package com.sphericalchickens.aoc2020.day06

import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.readInputText
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2020, Day 6: Custom Customs
 *
 * Placeholder template for Day 6.
 */
fun main() {
    // --- Verification ---
    println("🧪 Running tests...")
    runTests()
    println("✅ Tests passed!")

    // --- Setup ---
    // Groups are separated by blank lines, so read the full raw text.
    val puzzleInput = readInputText("aoc2020/day06_input.txt")
    println("\n--- Advent of Code 2020, Day 6: Custom Customs ---")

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

fun part1(input: String): Int {
    // TODO: Implement Part 1 — sum questions per group to which ANYONE answered yes.
    return 0
}

fun part2(input: String): Int {
    // TODO: Implement Part 2 — sum questions per group to which EVERYONE answered yes.
    return 0
}

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Executes checks to validate the core logic against the problem statement examples.
 */
private fun runTests() {
    val singleGroup = """
        abcx
        abcy
        abcz
    """.trimIndent()

    val fiveGroups = """
        abc

        a
        b
        c

        ab
        ac

        a
        a
        a
        a

        b
    """.trimIndent()

    check("Part 1: single group union", 6, part1(singleGroup))
    // 3 + 3 + 3 + 1 + 1 = 11
    check("Part 1: five groups union sum", 11, part1(fiveGroups))
    // 3 + 0 + 1 + 1 + 1 = 6
    check("Part 2: five groups intersection sum", 6, part2(fiveGroups))
}
