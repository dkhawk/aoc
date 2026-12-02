package com.sphericalchickens.aoc2026.day02

import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.readInputText
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2026, Day 2: Fulminating Farmland
 *
 * Starting at a red (`r`) waypoint along the repeating six-color sequence `roygbv...`,
 * calculate the total distance the farm robot travels while executing its waypoint program.
 */
fun main() {
    // --- Verification ---
    println("🧪 Running tests...")
    runTests()
    println("✅ Tests passed!")

    // --- Setup ---
    val puzzleInput = readInputText("aoc2026/day02_input.txt").trim()
    println("\n--- Advent of Code 2026, Day 2: Fulminating Farmland ---")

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

private const val STARTING_WAYPOINT = 'r'
private const val WAYPOINT_CYCLE = "roygbv"

/**
 * Duplicating the cycle lets us measure any wrap-around jump (including jumping from a color
 * to the next occurrence of the same color, distance 6) with simple forward substring slicing.
 */
private const val DOUBLED_WAYPOINT_CYCLE = WAYPOINT_CYCLE + WAYPOINT_CYCLE

/**
 * Greedy color ordering for Part 2.
 *
 * Starting from `r`, repeating the current color always yields the maximum jump (6). Once a
 * color is exhausted, the next-furthest waypoint is the color immediately preceding it in
 * `roygbv` (distance 5), which walks the cycle in reverse: `r -> v -> b -> g -> y -> o`.
 */
private const val MAX_DISTANCE_ORDER = "rvbgyo"

private val cachedDistances = mutableMapOf<Pair<Char, Char>, Int>()

/**
 * Computes the forward distance from [from] to the very next [to] waypoint in [WAYPOINT_CYCLE].
 */
private fun distanceBetween(from: Char, to: Char): Int {
    return cachedDistances.getOrPut(from to to) {
        DOUBLED_WAYPOINT_CYCLE
            .substringAfter(from)
            .substringBefore(to).length + 1
    }
}

/**
 * Simulates the robot executing [input] in order, starting at [STARTING_WAYPOINT],
 * and returns the total distance traveled.
 */
fun part1(input: String): Int {
    val (_, totalDistance) = input.fold(STARTING_WAYPOINT to 0) { (currentColor, distanceSoFar), nextColor ->
        val stepDistance = distanceBetween(from = currentColor, to = nextColor)
        nextColor to (distanceSoFar + stepDistance)
    }

    return totalDistance
}

/**
 * Rearranges the instructions in [input] into [MAX_DISTANCE_ORDER] so each move maximizes
 * travel distance, then returns the resulting total distance.
 */
fun part2(input: String): Int {
    val colorCounts = input.groupingBy { it }.eachCount()

    val rearrangedProgram = buildString {
        for (color in MAX_DISTANCE_ORDER) {
            val count = colorCounts[color] ?: 0
            repeat(count) { append(color) }
        }
    }

    return part1(rearrangedProgram)
}

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Executes checks to validate the core logic against the problem statement's example programs.
 */
private fun runTests() {
    check("Part 1: obbvb", part1("obbvb") == 16)
    check("Part 1: roygbv", part1("roygbv") == 11)
    check("Part 1: vbgyor", part1("vbgyor") == 30)
    check("Part 1: vvvvvv", part1("vvvvvv") == 35)

    check("Part 2: rybryb", part2("rybryb") == 32)
    check("Part 2: groovyyoyo", part2("groovyyoyo") == 55)
    check("Part 2: roygbvroygbvroygbv", part2("roygbvroygbvroygbv") == 103)
}
