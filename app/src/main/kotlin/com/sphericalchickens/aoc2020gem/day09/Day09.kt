package com.sphericalchickens.aoc2020gem.day09

import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.readInputLines
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2020, Day 9: Encoding Error (Gemini Solution)
 *
 * Exploits the XMAS cipher weakness:
 * - **Part 1:** Find the first number after the preamble that is not the sum of two distinct
 *   values in the immediately preceding window.
 * - **Part 2:** Find a contiguous range (length >= 2) summing to that invalid number and return
 *   `min + max` of that range.
 */
fun main() {
    // --- Verification ---
    println("🧪 Running tests...")
    runTests()
    println("✅ Tests passed!")

    // --- Setup ---
    val puzzleInput = readInputLines("aoc2020/day09_input.txt")
    println("\n--- Advent of Code 2020, Day 9: Encoding Error (Gemini Solution) ---")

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

private const val DEFAULT_PREAMBLE_SIZE = 25

/**
 * Finds the first number after the initial [preambleSize] values that cannot be formed by
 * adding two different values from the preceding [preambleSize]-element sliding window.
 */
fun part1(input: List<String>, preambleSize: Int = DEFAULT_PREAMBLE_SIZE): Long {
    val numbers = parseNumbers(input)
    return findFirstInvalid(numbers, preambleSize)
}

/**
 * Locates the contiguous subrange (at least two numbers) summing to the invalid Part 1 number
 * and returns the sum of its smallest and largest elements.
 *
 * Because all XMAS values are positive, a two-pointer sliding window adjusts the running sum
 * monotonically in `O(n)` time and `O(1)` extra space.
 */
fun part2(input: List<String>, preambleSize: Int = DEFAULT_PREAMBLE_SIZE): Long {
    val numbers = parseNumbers(input)
    val target = findFirstInvalid(numbers, preambleSize)

    var left = 0
    var windowSum = 0L

    for (right in numbers.indices) {
        windowSum += numbers[right]

        // Shrink from the left whenever the running sum overshoots the target.
        while (windowSum > target && left < right) {
            windowSum -= numbers[left]
            left++
        }

        if (windowSum == target && right - left >= 1) {
            var minVal = numbers[left]
            var maxVal = numbers[left]
            for (i in left + 1..right) {
                val value = numbers[i]
                if (value < minVal) minVal = value
                if (value > maxVal) maxVal = value
            }
            return minVal + maxVal
        }
    }

    error("No contiguous subrange sums to $target")
}

private fun findFirstInvalid(numbers: List<Long>, preambleSize: Int): Long {
    // Track frequencies inside the sliding window so lookup is O(preambleSize) with O(1) slide.
    val windowCounts = HashMap<Long, Int>(preambleSize * 2)
    for (i in 0 until preambleSize) {
        windowCounts.merge(numbers[i], 1, Int::plus)
    }

    for (i in preambleSize until numbers.size) {
        val candidate = numbers[i]
        val hasValidPair = windowCounts.keys.any { first ->
            val second = candidate - first
            // Specification requires two *different* values from the preamble window.
            second != first && second in windowCounts
        }
        if (!hasValidPair) return candidate

        // Slide the window forward by one position.
        val outgoing = numbers[i - preambleSize]
        val remaining = windowCounts.getValue(outgoing) - 1
        if (remaining == 0) {
            windowCounts.remove(outgoing)
        } else {
            windowCounts[outgoing] = remaining
        }
        windowCounts.merge(candidate, 1, Int::plus)
    }

    error("Every number after the preamble satisfied the XMAS pair-sum rule")
}

private fun parseNumbers(input: List<String>): List<Long> =
    input.map { it.trim().toLong() }

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Validates both XMAS weakness steps against the problem statement's 5-number preamble example.
 */
private fun runTests() {
    val exampleInput = """
        35
        20
        15
        25
        47
        40
        62
        55
        65
        95
        102
        117
        150
        182
        127
        219
        299
        277
        309
        576
    """.trimIndent().lines()

    check("Part 1: first invalid number (preamble 5)", 127L, part1(exampleInput, preambleSize = 5))
    check("Part 2: encryption weakness (preamble 5)", 62L, part2(exampleInput, preambleSize = 5))
}
