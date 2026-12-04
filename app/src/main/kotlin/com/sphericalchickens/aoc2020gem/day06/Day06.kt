package com.sphericalchickens.aoc2020gem.day06

import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.readInputText
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2020, Day 6: Custom Customs (Gemini Solution)
 *
 * Aggregates customs declaration forms (`a`–`z` yes answers) grouped by blank lines:
 * - **Part 1:** Count questions to which **anyone** in each group answered yes (set union).
 * - **Part 2:** Count questions to which **everyone** in each group answered yes (set intersection).
 */
fun main() {
    // --- Verification ---
    println("🧪 Running tests...")
    runTests()
    println("✅ Tests passed!")

    // --- Setup ---
    // Preserve blank lines that separate passenger groups.
    val puzzleInput = readInputText("aoc2020/day06_input.txt")
    println("\n--- Advent of Code 2020, Day 6: Custom Customs (Gemini Solution) ---")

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

private val BLANK_LINE_REGEX = Regex("""\r?\n\r?\n""")

/**
 * Sums the per-group union counts (questions answered yes by at least one person in a group).
 */
fun part1(input: String): Int =
    parseGroups(input).sumOf { groupMasks ->
        groupMasks.reduce(Int::or).countOneBits()
    }

/**
 * Sums the per-group intersection counts (questions answered yes by every person in a group).
 */
fun part2(input: String): Int =
    parseGroups(input).sumOf { groupMasks ->
        groupMasks.reduce(Int::and).countOneBits()
    }

/**
 * Encodes each person's `a`–`z` answers into a 26-bit integer mask.
 *
 * Representing a 26-question set in a single primitive `Int` avoids allocating `HashSet<Char>`
 * instances per passenger and reduces group union/intersection to single-cycle `or`/`and` ops.
 */
private fun parseGroups(input: String): List<List<Int>> =
    input.trim()
        .split(BLANK_LINE_REGEX)
        .filter(String::isNotBlank)
        .map { block ->
            block.lines()
                .filter(String::isNotBlank)
                .map(::toAnswerMask)
        }

private fun toAnswerMask(answers: String): Int {
    var mask = 0
    for (ch in answers.trim()) {
        require(ch in 'a'..'z') { "Unexpected question character '$ch' in '$answers'" }
        mask = mask or (1 shl (ch - 'a'))
    }
    return mask
}

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Validates both union and intersection counts against the problem statement examples.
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
    check("Part 1: five groups union sum", 11, part1(fiveGroups))
    check("Part 2: five groups intersection sum", 6, part2(fiveGroups))
}
