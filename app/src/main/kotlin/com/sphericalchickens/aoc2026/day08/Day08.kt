package com.sphericalchickens.aoc2026.day08

import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.readInputLines
import java.math.BigInteger
import kotlin.math.sqrt
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2026, Day 8: Word Pass
 */
fun main() {
    // --- Verification ---
    println("🧪 Running tests...")
    runTests()
    println("✅ Tests passed!")

    // --- Setup ---
    val puzzleInput = readInputLines("aoc2026/day08_input.txt")
    println("\n--- Advent of Code 2026, Day 8: Word Pass ---")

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

private data class PasswordConfig(val seed: String, val start: Long, val length: Int)

private fun parseConfig(input: List<String>): PasswordConfig = PasswordConfig(
    seed = input[0].substringAfter(": ").trim(),
    start = input[1].substringAfter(": ").trim().toLong() - 1L,
    length = input[2].substringAfter(": ").trim().toInt(),
)

fun part1(input: List<String>): String {
    val config = parseConfig(input)
    return sliceSequence(
        startK = config.start,
        length = config.length,
        seed = config.seed,
    )
}

fun part2(input: List<String>): String {
    val config = parseConfig(input)
    return sliceSequence(
        startK = config.start + PART2_START_OFFSET,
        length = config.length,
        seed = config.seed,
    )
}

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Executes checks to validate the core logic against the problem statement examples.
 */
private fun runTests() {
    val testInput = """
        Seed: abcde
        Password start: 60
        Password length: 8
    """.trimIndent().lines()

    // Part 1 example: 8-letter password starting at the 60th letter = dceacbed
    check(
        "Part 1 sliceSequence",
        "dceacbed",
        sliceSequence(startK = 59L, length = 8, seed = "abcde"),
    )
    check("Part 1 Example", "dceacbed", part1(testInput))

    // Part 2 example: 8-letter password starting at 100000000000060 = edebcaac
    check("Part 2 Example", "edebcaac", part2(testInput))
}

fun sliceSequence(startK: Long, length: Int, seed: String = "abcde"): String {
    require(startK >= 0L) { "startK must be >= 0" }
    require(length >= 0) { "length must be >= 0" }
    require(seed.isNotEmpty()) { "seed must not be empty" }
    if (length == 0) return ""

    val seedLen = seed.length.toLong()
    val out = StringBuilder(length)

    fun decode(idx: Long): Pair<Long, Long> {
        val m = idx - 1L
        val root = if (m <= (Long.MAX_VALUE - 1L) / 8L) {
            isqrtLong(1L + 8L * m)
        } else {
            BigInteger.valueOf(m)
                .shiftLeft(3)
                .add(BigInteger.ONE)
                .sqrt()
                .longValueExact()
        }
        val n = (1L + root) ushr 1
        val start = triangular(n - 1L) + 1L
        return n to (idx - start)
    }

    fun appendRange(a: Long, b: Long, reversed: Boolean) {
        if (b < seedLen) {
            if (!reversed) {
                for (i in a.toInt()..b.toInt()) out.append(seed[i])
            } else {
                for (i in b.toInt() downTo a.toInt()) out.append(seed[i])
            }
            return
        }
        if (a < seedLen) {
            if (!reversed) {
                appendRange(a, seedLen - 1L, false)
                appendRange(seedLen, b, false)
            } else {
                appendRange(seedLen, b, true)
                appendRange(a, seedLen - 1L, true)
            }
            return
        }

        val (nA, offA) = decode(a - seedLen + 1L)
        val (nB, offB) = decode(b - seedLen + 1L)

        if (nA == nB) {
            val base = 2L * nA - 2L
            appendRange(base - offB, base - offA, !reversed)
        } else {
            val kSplit = seedLen + triangular(nA) - 1L
            if (!reversed) {
                appendRange(a, kSplit, false)
                appendRange(kSplit + 1L, b, false)
            } else {
                appendRange(kSplit + 1L, b, true)
                appendRange(a, kSplit, true)
            }
        }
    }

    appendRange(startK, startK + length - 1L, reversed = false)
    return out.toString()
}

private fun triangular(n: Long): Long =
    if ((n and 1L) == 0L) (n ushr 1) * (n + 1L) else n * ((n + 1L) ushr 1)

private fun isqrtLong(x: Long): Long {
    if (x < 2L) return x
    var r = sqrt(x.toDouble()).toLong()
    while (r > x / r) r--
    while ((r + 1L) <= x / (r + 1L)) r++
    return r
}
