package com.sphericalchickens.aoc2020gem.day02

import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.readInputLines
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2020, Day 2: Password Philosophy (Gemini Solution)
 *
 * Validates password database entries against two interpretations of `<first>-<second> <char>: <pw>`:
 * - **Part 1 (Sled Rental Policy):** `<char>` occurs between `first` and `second` times (inclusive).
 * - **Part 2 (Toboggan Corporate Policy):** `<char>` appears at **exactly one** of the 1-based
 *   positions `first` or `second`.
 */
fun main() {
    // --- Verification ---
    println("🧪 Running tests...")
    runTests()
    println("✅ Tests passed!")

    // --- Setup ---
    val puzzleInput = readInputLines("aoc2020/day02_input.txt")
    println("\n--- Advent of Code 2020, Day 2: Password Philosophy (Gemini Solution) ---")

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

private val ENTRY_REGEX = Regex("""^(\d+)-(\d+)\s+([a-z]):\s+(\S+)$""")

/**
 * A parsed password record pairing its numeric policy bounds/positions with the target [letter].
 */
private data class PasswordEntry(
    val first: Int,
    val second: Int,
    val letter: Char,
    val password: String,
) {
    /**
     * Part 1 rule: [letter] must appear between [first] and [second] times inclusive.
     */
    fun isValidByCount(): Boolean =
        password.count { it == letter } in first..second

    /**
     * Part 2 rule: [letter] must occupy exactly one of the 1-based indices [first] or [second].
     *
     * Bounds-checking via `getOrNull` prevents unexpected out-of-range crashes on malformed input,
     * while Kotlin's `xor` captures "exactly one" directly without nested conditionals.
     */
    fun isValidByPosition(): Boolean {
        val atFirst = password.getOrNull(first - 1) == letter
        val atSecond = password.getOrNull(second - 1) == letter
        return atFirst xor atSecond
    }

    companion object {
        fun parse(line: String): PasswordEntry {
            val match = ENTRY_REGEX.matchEntire(line.trim())
                ?: error("Invalid password policy line: '$line'")
            val (first, second, letter, password) = match.destructured
            return PasswordEntry(
                first = first.toInt(),
                second = second.toInt(),
                letter = letter[0],
                password = password,
            )
        }
    }
}

/**
 * Counts how many passwords satisfy the sled-rental character frequency policy.
 */
fun part1(input: List<String>): Int =
    input.asSequence().map(PasswordEntry::parse).count(PasswordEntry::isValidByCount)

/**
 * Counts how many passwords satisfy the Toboggan positional exclusive-OR policy.
 */
fun part2(input: List<String>): Int =
    input.asSequence().map(PasswordEntry::parse).count(PasswordEntry::isValidByPosition)

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Validates both policy interpretations against the problem statement examples.
 */
private fun runTests() {
    val exampleInput = """
        1-3 a: abcde
        1-3 b: cdefg
        2-9 c: ccccccccc
    """.trimIndent().lines()

    check("Part 1: example password list", 2, part1(exampleInput))
    check("Part 2: example password list", 1, part2(exampleInput))
}
