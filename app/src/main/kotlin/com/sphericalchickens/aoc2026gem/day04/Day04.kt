package com.sphericalchickens.aoc2026gem.day04

import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.readInputLines
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2026, Day 4: Perilous Pier (Gemini Solution)
 *
 * Determines the fewest repeating color instructions required to reproduce damaged shipping
 * container barcodes containing illegible wildcard slots (`?`)—first summing across individual
 * barcodes (Part 1), then across the entire document concatenated into one barcode (Part 2).
 *
 * ## Literate Walkthrough
 *
 * ### 1. Residue-Class Compatibility Invariant
 * A repeating instruction sequence of length `period` can produce a barcode if and only if
 * every index sharing the same remainder modulo `period` agrees on its color—ignoring `?`
 * wildcards, which may take any color.
 *
 * Equivalently, for each starting column `offset` in `0 until period`, walking the strided
 * positions `offset, offset + period, offset + 2 * period, ...` must encounter **at most one**
 * distinct non-wildcard color.
 *
 * ### 2. Why Adjacent Comparisons Fail Under Wildcards
 * Unlike standard periodic string matching (where KMP prefix functions apply in `O(n)`),
 * wildcards break transitivity: in `"r?g"`, index `0` (`r`) matches index `1` (`?`) and
 * index `1` (`?`) matches index `2` (`g`), yet period `1` is invalid because index `0` and
 * index `2` conflict. Tracking the single committed color across the entire strided column
 * catches non-adjacent conflicts immediately without losing wildcard flexibility.
 *
 * ### 3. Zero-Allocation Column-Major Short-Circuiting
 * Rather than slicing the string into chunked substrings (`windowed`/`chunked`) and building
 * intermediate lists and sets per column, [Barcode] indexes directly into the backing `String`
 * using primitive `Int` strides and a single unboxed sentinel `Char` (`WILDCARD`).
 *
 * Checking column-major (`offset = 0`, then `1`, ...) means typical invalid periods fail within
 * the first handful of reads in column `0` with **zero heap allocations** (`O(1)` extra space).
 */
fun main() {
    // --- Verification ---
    println("🧪 Running tests...")
    runTests()
    println("✅ Tests passed!")

    // --- Setup ---
    val puzzleInput = readInputLines("aoc2026/day04_input.txt")
    println("\n--- Advent of Code 2026, Day 4: Perilous Pier (Gemini Solution) ---")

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
 * Zero-overhead domain wrapper around a damaged barcode string (`r`, `o`, `y`, `g`, `b`, `v`, `?`).
 */
@JvmInline
value class Barcode(val pattern: String) {
    /**
     * Returns the smallest repeating instruction length that reproduces [pattern],
     * or `0` for an empty barcode.
     */
    fun shortestPeriod(): Int {
        if (pattern.isEmpty()) return 0
        // Every non-empty barcode is trivially reproducible with period == pattern.length,
        // so searching 1..pattern.length is guaranteed to terminate without an extra fallback.
        return (1..pattern.length).first { period -> hasValidPeriod(period) }
    }

    /**
     * Returns `true` when every residue class `offset (mod period)` is free of color conflicts.
     */
    private fun hasValidPeriod(period: Int): Boolean =
        (0 until period).all { offset -> isColumnConsistent(offset, period) }

    /**
     * Walks positions `offset, offset + period, ...` directly on [pattern] with zero allocations.
     *
     * Uses [WILDCARD] as an unboxed sentinel meaning "no color constrained yet" rather than a
     * nullable `Char?`, avoiding primitive boxing inside the innermost loop.
     */
    private fun isColumnConsistent(offset: Int, period: Int): Boolean {
        var requiredColor = WILDCARD
        var index = offset
        while (index < pattern.length) {
            val current = pattern[index]
            if (current != WILDCARD) {
                if (requiredColor == WILDCARD) {
                    requiredColor = current
                } else if (current != requiredColor) {
                    return false
                }
            }
            index += period
        }
        return true
    }

    companion object {
        private const val WILDCARD = '?'
    }
}

/**
 * Sums the shortest repeating instruction length across each individual container barcode.
 */
fun part1(input: List<String>): Int =
    input.sumOf { line -> Barcode(line.trim()).shortestPeriod() }

/**
 * Concatenates all lines into one continuous barcode and returns its shortest instruction length.
 */
fun part2(input: List<String>): Int =
    Barcode(input.joinToString(separator = "") { it.trim() }).shortestPeriod()

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Executes checks covering every official specification example plus wildcard edge cases.
 */
private fun runTests() {
    // Individual Part 1 examples
    check("Part 1: rgbrgbrgbr -> 3", 3, Barcode("rgbrgbrgbr").shortestPeriod())
    check("Part 1: ?rv -> 2", 2, Barcode("?rv").shortestPeriod())
    check("Part 1: o??v???y -> 5", 5, Barcode("o??v???y").shortestPeriod())
    check("Part 1: ??bg?v?? -> 4", 4, Barcode("??bg?v??").shortestPeriod())
    check("Part 1: ??b????? -> 1", 1, Barcode("??b?????").shortestPeriod())
    check("Part 1: ??? -> 1", 1, Barcode("???").shortestPeriod())

    val exampleBarcodes = """
        rgbrgbrgbr
        ?rv
        o??v???y
        ??bg?v??
        ??b?????
        ???
    """.trimIndent().lines()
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

    // Edge cases: empty input, single character, and non-transitive wildcard conflict ("r?g")
    check("Edge case: empty barcode -> 0", 0, Barcode("").shortestPeriod())
    check("Edge case: single color -> 1", 1, Barcode("r").shortestPeriod())
    check("Edge case: single wildcard -> 1", 1, Barcode("?").shortestPeriod())
    check("Edge case: non-adjacent wildcard conflict r?g -> 3", 3, Barcode("r?g").shortestPeriod())
    check("Edge case: prime conflict gap r????g -> 2", 2, Barcode("r????g").shortestPeriod())
}
