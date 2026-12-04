package com.sphericalchickens.aoc2020.day08

import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.readInputLines
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2020, Day 8: Handheld Halting
 *
 * Placeholder template for Day 8.
 */
fun main() {
    // --- Verification ---
    println("🧪 Running tests...")
    runTests()
    println("✅ Tests passed!")

    // --- Setup ---
    val puzzleInput = readInputLines("aoc2020/day08_input.txt")
    println("\n--- Advent of Code 2020, Day 8: Handheld Halting ---")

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
    // TODO: Implement Part 1 — return accumulator immediately before any instruction runs a second time.
    return 0
}

fun part2(input: List<String>): Int {
    // TODO: Implement Part 2 — flip one jmp<->nop so the program terminates past the last instruction.
    return 0
}

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Executes checks to validate the core logic against the problem statement examples.
 */
private fun runTests() {
    val exampleProgram = """
        nop +0
        acc +1
        jmp +4
        acc +3
        jmp -3
        acc -99
        acc +1
        jmp -4
        acc +6
    """.trimIndent().lines()

    check("Part 1: accumulator before loop", 5, part1(exampleProgram))
    check("Part 2: accumulator after repair", 8, part2(exampleProgram))
}
