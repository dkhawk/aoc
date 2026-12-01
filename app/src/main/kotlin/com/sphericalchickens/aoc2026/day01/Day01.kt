package com.sphericalchickens.aoc2026.day01

import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.readInputLines
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2026, Day 1: Dusty Shed
 */
fun main() {
    // --- Verification ---
    println("🧪 Running tests...")
    runTests()
    println("✅ Tests passed!")

    // --- Setup ---
    val puzzleInput = readInputLines("aoc2026/day01_input.txt")
    println("\n--- Advent of Code 2026, Day 1: Dusty Shed ---")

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
    val m = buildFrequencyMap(input)
    return m.entries.sortedBy { it.value }.takeLast(3).fold(1L) { acc, i -> acc * i.key }
}

private fun buildFrequencyMap(input: List<String>): MutableMap<Int, Int> {
    val m = mutableMapOf<Int, Int>()

    for (line in input) {
        val i = line.trim().toInt()

        val v = m.getOrPut(i, { 0 })
        m[i] = 1 + v
    }
    return m
}

fun part2(input: List<String>): Long {
    val m = buildFrequencyMap(input)
    return m.entries.sortedBy { it.value }.take(3).fold(1L) { acc, i -> acc * i.key }
}

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Executes checks to validate the core logic against known test cases.
 */
private fun runTests() {
    val testInput = """
        57
        57
        55
        57
        76
        78
        57
        45
        43
        78
        43
        76
        43
        78
        57
        45
        57
        76
        43
        43
        76
    """.trimIndent().lines()

    check("Part 1 check", part1(testInput) == 186276L)
    check("Part 2 check", part2(testInput) == 193050L)
}
