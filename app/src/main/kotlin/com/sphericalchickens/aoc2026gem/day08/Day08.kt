package com.sphericalchickens.aoc2026gem.day08

import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.readInputLines
import kotlin.math.sqrt
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2026, Day 8: Word Pass (Gemini Solution)
 *
 * Extracts an arbitrary substring from the self-extending Word Pass sequence without ever
 * materializing the string—even at index `10^14` in Part 2—by tracing each requested character
 * backward through the triangular-block expansion until it lands inside the initial seed.
 *
 * ## Literate Walkthrough
 *
 * ### 1. Block Structure via Triangular Numbers
 * Let the initial seed have length $L$, occupying 0-based indices `0 until L`.
 * Step $n \ge 1$ appends exactly $n$ characters, so the cumulative number of appended characters
 * after step $n$ is the $n$-th triangular number:
 *
 * $$T(n) = \frac{n(n + 1)}{2}$$
 *
 * Consequently, any 0-based index $k \ge L$ sits at offset $m = k - L$ past the seed, which falls
 * inside the unique step $n \ge 1$ satisfying:
 *
 * $$T(n - 1) \le m < T(n)$$
 *
 * ### 2. Inverting Step $n$ in Closed Form
 * Step $n$ copies the $n$-character slice starting at 0-based index $n - 1$—that is, indices
 * $[n - 1,\, 2n - 2]$—in **reverse** order. Therefore, the character at offset
 * $r = m - T(n - 1) \in [0, n - 1]$ inside step $n$'s appended block is identical to the character
 * at the earlier source index:
 *
 * $$k' = (2n - 2) - r$$
 *
 * ### 3. Doubly-Logarithmic Convergence (`O(log log k)` Hops!)
 * Because $n \approx \sqrt{2k}$, each backward hop replaces $k$ with $k' \le 2n \approx \sqrt{8k}$,
 * taking the **square root** of the index on every iteration:
 *
 * $$10^{14} \to \sim 2.8 \times 10^7 \to \sim 1.5 \times 10^4 \to \sim 350 \to \sim 52 \to \sim 19 \to \text{seed}$$
 *
 * Starting from $10^{14}$, a character lands inside the seed in at most **7–8 loop iterations**.
 * Tracing each password character independently with a non-recursive `while` loop therefore avoids
 * recursion, range-splitting, reversal bookkeeping, `Pair` boxing, and `BigInteger` altogether.
 */
fun main() {
    // --- Verification ---
    println("🧪 Running tests...")
    runTests()
    println("✅ Tests passed!")

    // --- Setup ---
    val puzzleInput = readInputLines("aoc2026/day08_input.txt")
    println("\n--- Advent of Code 2026, Day 8: Word Pass (Gemini Solution) ---")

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

private const val PART2_START_OFFSET = 100_000_000_000_000L

/**
 * Parsed password generation parameters from the puzzle input.
 *
 * @property seed Initial seed string (0-based indices `0 until seed.length`).
 * @property startZeroBased 0-based starting index of the password in the extended sequence.
 * @property length Number of characters to extract.
 */
data class WordPassSpec(
    val seed: String,
    val startZeroBased: Long,
    val length: Int,
) {
    init {
        require(seed.isNotEmpty()) { "Seed must not be empty" }
        require(startZeroBased >= 0L) { "Start index must be non-negative, got $startZeroBased" }
        require(length >= 0) { "Password length must be non-negative, got $length" }
    }

    /**
     * Extracts [length] characters starting at `startZeroBased + extraOffset`.
     */
    fun extractPassword(extraOffset: Long = 0L): String {
        val base = startZeroBased + extraOffset
        return CharArray(length) { i -> charAt(base + i) }.concatToString()
    }

    /**
     * Returns the character at 0-based [index] in the infinitely extended sequence via iterative
     * backward projection into [seed].
     */
    fun charAt(index: Long): Char {
        require(index >= 0L) { "Index must be non-negative, got $index" }
        val seedLen = seed.length.toLong()
        var current = index

        while (current >= seedLen) {
            val extendedOffset = current - seedLen
            val step = stepForOffset(extendedOffset)
            val offsetInStep = extendedOffset - triangular(step - 1L)
            current = (2L * step - 2L) - offsetInStep
        }

        return seed[current.toInt()]
    }

    companion object {
        fun parse(lines: List<String>): WordPassSpec {
            require(lines.size >= 3) { "Expected 3 specification lines, got ${lines.size}" }
            val seed = lines[0].substringAfter(": ").trim()
            val oneBasedStart = lines[1].substringAfter(": ").trim().toLong()
            val length = lines[2].substringAfter(": ").trim().toInt()
            return WordPassSpec(
                seed = seed,
                startZeroBased = oneBasedStart - 1L,
                length = length,
            )
        }
    }
}

/**
 * Returns the $n$-th triangular number $n(n + 1)/2$ without intermediate overflow for all
 * $n \le 4.29 \times 10^9$.
 */
private fun triangular(n: Long): Long =
    if ((n and 1L) == 0L) (n ushr 1) * (n + 1L) else n * ((n + 1L) ushr 1)

/**
 * Finds the unique 1-based step $n \ge 1$ such that $T(n - 1) \le \text{offset} < T(n)$.
 *
 * Uses `sqrt(2.0 * offset)` directly—avoiding any `8 * offset` multiplication or `BigInteger`—and
 * corrects any floating-point rounding drift with exact integer triangular comparisons.
 */
private fun stepForOffset(offset: Long): Long {
    var step = sqrt(2.0 * offset.toDouble()).toLong() + 1L
    while (step > 1L && triangular(step - 1L) > offset) step--
    while (triangular(step) <= offset) step++
    return step
}

fun part1(input: List<String>): String = WordPassSpec.parse(input).extractPassword()

fun part2(input: List<String>): String =
    WordPassSpec.parse(input).extractPassword(extraOffset = PART2_START_OFFSET)

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Executes checks against the specification examples, prefix verification against brute-force
 * expansion, and boundary cases.
 */
private fun runTests() {
    val testInput = """
        Seed: abcde
        Password start: 60
        Password length: 8
    """.trimIndent().lines()

    // Verify the first 71 characters against direct brute-force expansion from the problem statement
    val expectedPrefix = "abcdeacbedccaedebcaecdebcaaccdebcdeaccdebbedeaccdeacbedeaccdceacbedeacc"
    val prefixSpec = WordPassSpec(seed = "abcde", startZeroBased = 0L, length = expectedPrefix.length)
    check("Full 71-char prefix matches brute force", expectedPrefix, prefixSpec.extractPassword())

    // Boundary checks: directly inside seed and exact step-block boundaries
    check("Index 0 inside seed", "a", WordPassSpec("abcde", 0L, 1).extractPassword())
    check("Step 1 single char at index 5", "a", WordPassSpec("abcde", 5L, 1).extractPassword())
    check("Step 2 block at indices 6..7", "cb", WordPassSpec("abcde", 6L, 2).extractPassword())

    // Official Part 1 & Part 2 examples
    check("Part 1 Example", "dceacbed", part1(testInput))
    check("Part 2 Example", "edebcaac", part2(testInput))
}
