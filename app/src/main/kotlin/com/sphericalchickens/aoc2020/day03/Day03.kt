package com.sphericalchickens.aoc2020.day03

import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.readInputLines
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2020, Day 3: Toboggan Trajectory
 *
 * Placeholder template for Day 3.
 */
fun main() {
    // --- Verification ---
    println("🧪 Running tests...")
    runTests()
    println("✅ Tests passed!")

    // --- Setup ---
    val puzzleInput = readInputLines("aoc2020/day03_input.txt")
    println("\n--- Advent of Code 2020, Day 3: Toboggan Trajectory ---")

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
    // TODO: Implement Part 1 — count trees (#) encountered on slope (right 3, down 1).
    return 0L
}

fun part2(input: List<String>): Long {
    // TODO: Implement Part 2 — multiply tree counts across slopes (1,1), (3,1), (5,1), (7,1), (1,2).
    return 0L
}

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Executes checks to validate the core logic against the problem statement examples.
 */
private fun runTests() {
    val exampleMap = """
        ..##.......
        #...#...#..
        .#....#..#.
        ..#.#...#.#
        .#...##..#.
        ..#.##.....
        .#.#.#....#
        .#........#
        #.##...#...
        #...##....#
        .#..#...#.#
    """.trimIndent().lines()

    // Slope (3, 1) encounters 7 trees.
    check("Part 1: slope (3, 1)", 7L, part1(exampleMap))

    // Slopes (1,1), (3,1), (5,1), (7,1), (1,2) encounter 2, 7, 3, 4, and 2 trees -> product 336.
    check("Part 2: product of all five slopes", 336L, part2(exampleMap))
}
