package com.sphericalchickens.aoc2020.day05

import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.readInputLines
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2020, Day 5: Binary Boarding
 */
fun main() {
    // --- Verification ---
    println("🧪 Running tests...")
    runTests()
    println("✅ Tests passed!")

    // --- Setup ---
    val puzzleInput = readInputLines("aoc2020/day05_input.txt")
    println("\n--- Advent of Code 2020, Day 5: Binary Boarding ---")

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
    return input.maxOf { decodeId(it) }
}

private fun decodeId(pass: String): Int {
    val row = decodeRow(pass.take(7))
    val col = decodeColumn(pass.takeLast(3))
    val id = row * 8 + col
    return id
}

/*
Start by considering the whole range, columns 0 through 7.

R means to take the upper half, keeping columns 4 through 7.

L means to take the lower half, keeping columns 4 through 5.

The final R keeps the upper of the two, column 5.
*/
fun decodeColumn(input: String) : Int {
    return input.replace("R", "1").replace("L", "0").toInt(2)
}

/*
For example, consider just the first seven characters of FBFBBFFRLR:

Start by considering the whole range, rows 0 through 127.
F means to take the lower half, keeping rows 0 through 63.
B means to take the upper half, keeping rows 32 through 63.
F means to take the lower half, keeping rows 32 through 47.
B means to take the upper half, keeping rows 40 through 47.
B keeps rows 44 through 47.
F keeps rows 44 through 45.
The final F keeps the lower of the two, row 44.
 */
fun decodeRow(input: String): Int {
    return input.replace("F", "0").replace("B", "1").toInt(2)
}

fun part2(input: List<String>): Int {
    val decoded = input.map { decodeRow(it.take(7)) to decodeColumn(it.takeLast(3)) }

    val rows: Map<Int, List<Int>> = decoded.groupBy(
        keySelector = { it.first },
        valueTransform = { it.second }
    )

    val full = setOf(0, 1, 2, 3, 4, 5, 6, 7)

    val row = rows.keys.sorted().drop(1).dropLast(1).first { row ->
        (full - rows[row]!!.toSet()).size == 1
    }

    val seat = full - rows[row]!!.toSet()
    val seatNumber = seat.first()
    return (row * 8) + seatNumber
}

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Executes checks to validate the core logic against the problem statement examples.
 */
private fun runTests() {
    // Individual boarding pass seat ID examples:
    // FBFBBFFRLR -> row 44, col 5 -> 357
    // BFFFBBFRRR -> row 70, col 7 -> 567
    // FFFBBBFRRR -> row 14, col 7 -> 119
    // BBFFBBFRLL -> row 102, col 4 -> 820

    check("FBFBBFFRLR", 44, decodeRow("FBFBBFFRLR".take(7)))
    check("FBFBBFFRLR", 5, decodeColumn("FBFBBFFRLR".takeLast(3)))

    check("Part 1: single pass FBFBBFFRLR", 357, part1(listOf("FBFBBFFRLR")))
    check("Part 1: single pass BFFFBBFRRR", 567, part1(listOf("BFFFBBFRRR")))
    check("Part 1: single pass FFFBBBFRRR", 119, part1(listOf("FFFBBBFRRR")))
    check("Part 1: single pass BBFFBBFRLL", 820, part1(listOf("BBFFBBFRLL")))

    val samplePasses = listOf("FBFBBFFRLR", "BFFFBBFRRR", "FFFBBBFRRR", "BBFFBBFRLL")
    check("Part 1: max seat ID across examples", 820, part1(samplePasses))
}
