package com.sphericalchickens.aoc2020.day02

import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.readInputLines
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2020, Day 2: Password Philosophy
 *
 * Validates password database entries under sled-rental character-count rules (Part 1) and
 * Toboggan corporate 1-based positional rules (Part 2).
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
    return input.count { line ->
        line.validate()
    }
}

private fun String.validate() : Boolean {
    val (rule, password) = this.split(": ").map { it.trim() }
    val start = rule.substringBefore('-').toInt()
    val end = rule.substringAfter('-').substringBefore(' ').toInt()
    val letter = rule.last()

    val n = password.count { it == letter }
    return n in start..end
}

private fun String.validate2() : Boolean {
    val (rule, password) = this.split(": ").map { it.trim() }
    val start = rule.substringBefore('-').toInt()
    val end = rule.substringAfter('-').substringBefore(' ').toInt()
    val letter = rule.last()

    return (password[start - 1] == letter) xor (password[end - 1] == letter)
}

fun part2(input: List<String>): Int {
    return input.count { line ->
        line.validate2()
    }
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
