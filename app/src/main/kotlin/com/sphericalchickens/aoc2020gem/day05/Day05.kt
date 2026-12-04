package com.sphericalchickens.aoc2020gem.day05

import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.readInputLines
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2020, Day 5: Binary Boarding (Gemini Solution)
 *
 * Decodes 10-character binary space partitioning (BSP) boarding passes (`F`/`B` for rows,
 * `L`/`R` for columns) into unique seat IDs to find the highest seat ID (Part 1) and the single
 * unoccupied interior seat ID (Part 2).
 */
fun main() {
    // --- Verification ---
    println("🧪 Running tests...")
    runTests()
    println("✅ Tests passed!")

    // --- Setup ---
    val puzzleInput = readInputLines("aoc2020/day05_input.txt")
    println("\n--- Advent of Code 2020, Day 5: Binary Boarding (Gemini Solution) ---")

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

/**
 * Decodes a 10-character BSP boarding pass directly into its seat ID (`row * 8 + column`).
 *
 * Because `row * 8 + col == (row shl 3) or col`, the 7 row bits (`F`=0, `B`=1) immediately
 * followed by the 3 column bits (`L`=0, `R`=1) form the exact 10-bit binary representation
 * of the seat ID itself—eliminating separate row/column partitioning loops and string copies.
 */
fun decodeSeatId(boardingPass: String): Int {
    var seatId = 0
    for (ch in boardingPass.trim()) {
        seatId = (seatId shl 1) or when (ch) {
            'B', 'R' -> 1
            'F', 'L' -> 0
            else -> error("Unexpected boarding pass character '$ch' in '$boardingPass'")
        }
    }
    return seatId
}

/**
 * Returns the maximum seat ID present among all scanned boarding passes.
 */
fun part1(input: List<String>): Int =
    input.maxOf(::decodeSeatId)

/**
 * Finds the single missing interior seat ID in `O(n)` time and `O(1)` extra space.
 *
 * Since every integer in `minId..maxId` except our seat appears exactly once, the missing ID
 * is the arithmetic series sum `(minId + maxId) * count / 2` minus the observed sum.
 */
fun part2(input: List<String>): Int {
    var minId = Int.MAX_VALUE
    var maxId = Int.MIN_VALUE
    var actualSum = 0L

    for (line in input) {
        val id = decodeSeatId(line)
        if (id < minId) minId = id
        if (id > maxId) maxId = id
        actualSum += id
    }

    val totalSeatsInSpan = (maxId - minId + 1).toLong()
    val expectedSum = totalSeatsInSpan * (minId + maxId) / 2L
    return (expectedSum - actualSum).toInt()
}

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Validates boarding pass decoding and missing-seat detection against the problem examples.
 */
private fun runTests() {
    check("Decode FBFBBFFRLR -> 357", 357, decodeSeatId("FBFBBFFRLR"))
    check("Decode BFFFBBFRRR -> 567", 567, decodeSeatId("BFFFBBFRRR"))
    check("Decode FFFBBBFRRR -> 119", 119, decodeSeatId("FFFBBBFRRR"))
    check("Decode BBFFBBFRLL -> 820", 820, decodeSeatId("BBFFBBFRLL"))

    val samplePasses = listOf("FBFBBFFRLR", "BFFFBBFRRR", "FFFBBBFRRR", "BBFFBBFRLL")
    check("Part 1: max seat ID", 820, part1(samplePasses))

    // Consecutive seat IDs 8, 9, [10 missing], 11, 12
    val validGapPasses = listOf(
        "FFFFFFBLLL", // 8  (0000001_000)
        "FFFFFFBLLR", // 9  (0000001_001)
        "FFFFFFBLRR", // 11 (0000001_011)
        "FFFFFFBRLL", // 12 (0000001_100)
    )
    check("Part 2: detects missing interior seat 10", 10, part2(validGapPasses))
}
