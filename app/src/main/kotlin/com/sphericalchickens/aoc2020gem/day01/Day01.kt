package com.sphericalchickens.aoc2020gem.day01

import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.readInputLines
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2020, Day 1: Report Repair (Gemini Solution)
 *
 * Given an expense report of integers, find the two entries (Part 1) and three entries (Part 2)
 * that sum to `2020`, and return their product.
 */
fun main() {
    // --- Verification ---
    println("🧪 Running tests...")
    runTests()
    println("✅ Tests passed!")

    // --- Setup ---
    val puzzleInput = readInputLines("aoc2020/day01_input.txt")
    println("\n--- Advent of Code 2020, Day 1: Report Repair (Gemini Solution) ---")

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

private const val TARGET_SUM = 2020L

/**
 * Finds two distinct entries in [input] that sum to [TARGET_SUM] and returns their product.
 */
fun part1(input: List<String>): Long {
    val expenses = parseExpenses(input)
    return findPairProduct(expenses, startIndex = 0, target = TARGET_SUM)
        ?: error("No pair of expenses sums to $TARGET_SUM")
}

/**
 * Finds three distinct entries in [input] that sum to [TARGET_SUM] and returns their product.
 *
 * Sorting first allows a classic two-pointer sweep for each fixed first element, keeping
 * the search at `O(n^2)` time with `O(1)` extra space beyond the sorted array.
 */
fun part2(input: List<String>): Long {
    val expenses = parseExpenses(input).sorted()

    for (i in 0 until expenses.size - 2) {
        val first = expenses[i]
        // Because the list is sorted, if the smallest remaining triple already exceeds the target,
        // no later index can succeed either.
        if (first + expenses[i + 1] + expenses[i + 2] > TARGET_SUM) break

        var left = i + 1
        var right = expenses.lastIndex
        val needed = TARGET_SUM - first

        while (left < right) {
            val pairSum = expenses[left] + expenses[right]
            when {
                pairSum == needed -> return first * expenses[left] * expenses[right]
                pairSum < needed -> left++
                else -> right--
            }
        }
    }

    error("No triple of expenses sums to $TARGET_SUM")
}

/**
 * Performs a single-pass complement lookup from [startIndex] onward in `O(n)` time.
 *
 * Checking `seen` before inserting the current entry guarantees an element is never paired
 * with itself (even when `entry * 2 == target`), while still allowing genuine duplicates.
 */
private fun findPairProduct(expenses: List<Long>, startIndex: Int, target: Long): Long? {
    val seen = HashSet<Long>(expenses.size)
    for (i in startIndex until expenses.size) {
        val value = expenses[i]
        val complement = target - value
        if (complement in seen) {
            return value * complement
        }
        seen.add(value)
    }
    return null
}

private fun parseExpenses(input: List<String>): List<Long> =
    input.map { it.trim().toLong() }

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Validates both parts against the problem statement's example report and edge cases.
 */
private fun runTests() {
    val exampleInput = """
        1721
        979
        366
        299
        675
        1456
    """.trimIndent().lines()

    check("Part 1: example expense report", 514579L, part1(exampleInput))
    check("Part 2: example expense report", 241861950L, part2(exampleInput))

    // Edge case: 1010 appears once and must not pair with itself; actual pair is 1000 + 1020.
    val halfTargetEdgeCase = listOf("1010", "1000", "1020")
    check("Part 1: ignores single half-target entry", 1020000L, part1(halfTargetEdgeCase))
}
