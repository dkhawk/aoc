package com.sphericalchickens.aoc2026.day08

import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.printAsLines
import com.sphericalchickens.utils.println
import com.sphericalchickens.utils.readInputLines
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2026, Day 8: Word Pass
 *
 * Placeholder template for Day 8.
 */
fun main() {
    // --- Verification ---
    println("🧪 Running tests...")
    runTests()
    println("✅ Tests passed!")

    return

    // --- Setup ---
    val puzzleInput = readInputLines("aoc2026/day08_input.txt")
    println("\n--- Advent of Code 2026, Day 8: Word Pass ---")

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

fun part1(input: List<String>): String {
    val seed = input.first().substringAfter(": ")
    val start = input[1].substringAfter(": ").toInt()
    val length = input[2].substringAfter(": ").toInt()
    val targetLength = start + length

    val passBuilder = StringBuilder(seed)

    var n = 1
    while (passBuilder.length < targetLength) {
        passBuilder.append(passBuilder.substring(n - 1, (n - 1) + n).reversed())
        n++
    }

    return passBuilder.toString().substring(start - 1, (start - 1) + length)
}

fun part2(input: List<String>): String {
    // TODO: Implement Part 2
    // 100000000000000

    val seed = input.first().substringAfter(": ")
    val start = input[1].substringAfter(": ").toInt() + 10000
    val length = input[2].substringAfter(": ").toInt()
    val targetLength = start + length

    val passBuilder = StringBuilder(seed)

    var n = 1
    while (passBuilder.length < targetLength) {
        passBuilder.append(passBuilder.substring(n - 1, (n - 1) + n).reversed())
        n++
    }

    val ss = passBuilder.toString()

//    for (i in ss.indices) {
//        println("$i: ${ss[i]} ${ss[i] - 'a'}")
//    }

//    ss.withIndex().groupBy { it.value }.map { (key, value) -> key to value.map { it.index } }.printAsLines()

    ss.withIndex().groupBy { it.value }
        .map { (key, value) ->
            key to value.map { it.index }.zipWithNext { a, b -> b - a }
        }.printAsLines()

    passBuilder.toString().substring(0, 120).println()

    return passBuilder.toString().substring(start - 1, (start - 1) + (length * 10)).also { it.println() }
}

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Executes checks to validate the core logic against the problem statement examples.
 */
private fun runTests() {
    val testInput = """
        Seed: abcde
        Password start: 60
        Password length: 8
    """.trimIndent().lines()

    // Part 1 example: 8-letter password starting at the 60th letter = dceacbed
//    check("Part 1 Example", "dceacbed", part1(testInput))

    part2(testInput)

    // TODO: Add Part 2 example check once Part 2 is unlocked
//    check("Part 2 Stub", "", part2(testInput))
}
