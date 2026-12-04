package com.sphericalchickens.aoc2026.day04

import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.readInputLines
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2026, Day 4: Perilous Pier
 *
 * Finds the shortest repeating instruction sequence that reproduces damaged container barcodes
 * (with `?` wildcards)—first summing across individual lines (Part 1), then across the entire
 * concatenated document treated as a single barcode (Part 2).
 */
fun main() {
    // --- Verification ---
    println("🧪 Running tests...")
    runTests()
    println("✅ Tests passed!")

    // --- Setup ---
    val puzzleInput = readInputLines("aoc2026/day04_input.txt")
    println("\n--- Advent of Code 2026, Day 4: Perilous Pier ---")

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
    return input.sumOf { line ->
        shortestPattern(line)
    }
}


fun part2(input: List<String>): Int {
    val s = input.joinToString("")
    return shortestPattern(s)
}

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Executes checks to validate the core logic against the problem statement examples.
 */
private fun runTests() {
    // Individual Part 1 examples:
    // rgbrgbrgbr -> rgb (3)
    // ?rv        -> vr  (2)
    // o??v???y   -> ovyvo (5)
    // ??bg?v??   -> bvbg (4)
    // ??b?????   -> b (1)
    // ???        -> any 1 color (1)

    check("Shortest pattern: rgbrgbrgbr", 3, shortestPattern("rgbrgbrgbr"))
    check("Shortest pattern: \"?rv\"", 2, shortestPattern("?rv"))

    check("Part 1: rgbrgbrgbr", 3, part1(listOf("rgbrgbrgbr")))
    check("Part 1: ???", 1, part1(listOf("???")))
    check("Part 1: ?rv", 2, part1(listOf("?rv")))
    check("Part 1: o??v???y", 5, part1(listOf("o??v???y")))
    check("Part 1: ??bg?v??", 4, part1(listOf("??bg?v??")))
    check("Part 1: ??b?????", 1, part1(listOf("??b?????")))

    val exampleBarcodes = """
        rgbrgbrgbr
        ?rv
        o??v???y
        ??bg?v??
        ??b?????
        ???
    """.trimIndent().lines()

    // 3 + 2 + 5 + 4 + 1 + 1 = 16
    check("Part 1: combined example total", 16, part1(exampleBarcodes))

    val example2 = """
        rro??
        ?g
        ?g???
        ??r?????
        ??g?
        ??
        yy?v?o
        ???v
        b?g??
        ?y??v?or
        ????r?o
        ??
        ?????
        ?r??v?r
    """.trimIndent().lines()

    check("Part 2: combined example total", 16, part2(example2))
}

private fun shortestPattern(barcode: String): Int {
    return barcode.indices.first { idx ->
        (0..idx).all { offset ->
            var target: Char? = null

            (offset..barcode.lastIndex step (idx + 1)).all { x ->
                val c = barcode[x]
                when {
                    c == '?' -> true
                    target == null -> { target = c; true }
                    else -> { target == barcode[x] }
                }
            }
        }
    } + 1
}

//private fun shortestPattern(barcode: String): Int {
//    return barcode.indices.first { idx ->
//        (0..idx).all { offset ->
//            val indices = offset..barcode.lastIndex step (idx + 1)
//            val target = indices.firstOrNull { barcode[it] != '?' }?.let(barcode::get)
//
//            target == null || indices.all { barcode[it] == '?' || barcode[it] == target }
//        }
//    } + 1
//}

//private fun shortestPattern(barcode: String): Int {
//    return barcode.indices.first { idx ->
//        (0..idx).all { offset ->
//            (offset..barcode.lastIndex step (idx + 1))
//                .map { barcode[it] }
//                .filter { it != '?' }
//                .zipWithNext()
//                .all { (a, b) -> a == b }
//        }
//    } + 1
//}
