package com.sphericalchickens.aoc2026gem.day05

import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.readInputText
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2026, Day 5: Rhythmic Factory (Gemini Solution)
 *
 * Models the Elves' "fancy microwave" as a directed graph over integer display states where each
 * button is a deterministic transition function `Int -> Int`, then answers two reachability
 * queries starting from `0`:
 *
 * - **Part 1:** Sum of all distinct values reachable in **at most 3** button presses.
 * - **Part 2:** Sum of all distinct values reachable in **any number** of button presses when the
 *   4-digit display (`0..9999`) silently ignores any press that would overflow four digits.
 *
 * ## Literate Walkthrough
 *
 * ### 1. Modeling Buttons as Pure `Int -> Int` Transitions
 * Every button on the microwave transforms a non-negative integer display value into another
 * non-negative integer. Representing buttons as a `sealed interface` ([Button]) with an
 * `operator fun invoke(display: Int): Int` lets call sites invoke `button(state)` directly
 * without wrapper allocations, while exhaustive `sealed` typing keeps the six button families
 * explicit and self-documenting.
 *
 * ### 2. Zero-Allocation Arithmetic for String-Like Operations
 * Three buttons—[Button.Digit], [Button.Replace], and [Button.Oct]—are described in the problem
 * statement in terms of decimal or octal digit strings. Naively calling `toString()`, `replace()`,
 * and `toInt()` inside a graph search allocates multiple temporary `String` objects on every edge
 * transition. Instead:
 * - **[Button.Digit]** precomputes the smallest power of 10 greater than `value` (so even
 *   multi-digit append buttons like `[12]` work without string concatenation).
 * - **[Button.Replace]** performs single-digit substitution directly in base 10 via `% 10` and
 *   `/ 10`, falling back to precomputed `String` operands only if multi-digit replacements appear.
 * - **[Button.Oct]** extracts base-8 digits with `and 7` and `ushr 3`, reassembling them in
 *   base 10 without touching `String` at all.
 *
 * ### 3. Exact Bounded-Depth Wave BFS (Part 1) vs. Primitive-Array BFS (Part 2)
 * - **Part 1** asks for all values reachable in **at most** `3` presses. A naive triple nested
 *   loop only visits states reached in *exactly* 3 presses, which works only when the button set
 *   happens to include a no-op on `0` (such as `[bksp]` or `[*A]`). Running 3 waves of
 *   frontier-based BFS from `0` is exact for *any* button set—including sets with no identity
 *   button on `0`—and avoids re-expanding states already discovered at an earlier depth.
 * - **Part 2** clamps the state space to the 4-digit domain `0 until 10_000`. Because the vertex
 *   set is a dense integer range, replacing `MutableSet<Int>` with a primitive `BooleanArray` for
 *   visited tracking (marked immediately on enqueue) and a fixed `IntArray` queue eliminates all
 *   `Int` boxing and hash-table overhead, running in sub-millisecond time.
 */
fun main() {
    // --- Verification ---
    println("🧪 Running tests...")
    runTests()
    println("✅ Tests passed!")

    // --- Setup ---
    val puzzleInput = readInputText("aoc2026/day05_input.txt").trim()
    println("\n--- Advent of Code 2026, Day 5: Rhythmic Factory (Gemini Solution) ---")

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

private const val PART1_MAX_PRESSES = 3
private const val DISPLAY_LIMIT = 10_000

/**
 * A single button on the Elves' fancy microwave, transforming a displayed integer into its next
 * value.
 */
sealed interface Button {
    operator fun invoke(display: Int): Int

    /**
     * `[A]`: Appends the decimal digits of [value] to the current display (replacing `0`).
     */
    data class Digit(val value: Int) : Button {
        private val shift: Int = generateSequence(10) { it * 10 }.first { it > value }

        override fun invoke(display: Int): Int =
            if (display == 0) value else display * shift + value
    }

    /**
     * `[*A]`: Multiplies the displayed value by [factor].
     */
    data class Multiply(val factor: Int) : Button {
        override fun invoke(display: Int): Int = display * factor
    }

    /**
     * `[/A]`: Performs integer floor division of the displayed value by [divisor].
     */
    data class Divide(val divisor: Int) : Button {
        init {
            require(divisor > 0) { "Divisor must be positive, got $divisor" }
        }

        override fun invoke(display: Int): Int = display / divisor
    }

    /**
     * `[A->B]`: Replaces every occurrence of [from] in the displayed digits with [to].
     *
     * Uses a zero-allocation arithmetic loop when both [from] and [to] are single digits (`0..9`),
     * and falls back to string replacement for multi-digit operands.
     */
    data class Replace(val from: Int, val to: Int) : Button {
        private val isSingleDigit = from in 0..9 && to in 0..9
        private val fromText = from.toString()
        private val toText = to.toString()

        override fun invoke(display: Int): Int {
            if (!isSingleDigit) {
                return display.toString().replace(fromText, toText).toInt()
            }
            if (display == 0) return if (from == 0) to else 0

            var remaining = display
            var result = 0
            var place = 1
            while (remaining > 0) {
                val digit = remaining % 10
                result += (if (digit == from) to else digit) * place
                remaining /= 10
                place *= 10
            }
            return result
        }
    }

    /**
     * `[oct]`: Rewrites the displayed value as the base-10 integer formed by its octal digits.
     *
     * Extracts octal digits via bit-masking (`and 7`) and shifting (`ushr 3`) to avoid temporary
     * string allocations.
     */
    data object Oct : Button {
        override fun invoke(display: Int): Int {
            var remaining = display
            var result = 0
            var place = 1
            while (remaining > 0) {
                result += (remaining and 7) * place
                remaining = remaining ushr 3
                place *= 10
            }
            return result
        }
    }

    /**
     * `[bksp]`: Drops the rightmost decimal digit (single-digit values become `0`).
     */
    data object Backspace : Button {
        override fun invoke(display: Int): Int = display / 10
    }

    companion object {
        private val WHITESPACE = Regex("""\s+""")

        /**
         * Parses a whitespace-separated sequence of bracketed button labels into [Button] instances.
         */
        fun parseAll(input: String): List<Button> =
            input.trim()
                .takeIf { it.isNotEmpty() }
                ?.split(WHITESPACE)
                ?.map(::parse)
                .orEmpty()

        /**
         * Parses a single bracketed button token such as `[9]`, `[*11]`, `[/7]`, `[1->9]`, `[oct]`,
         * or `[bksp]`.
         */
        fun parse(token: String): Button {
            require(token.startsWith('[') && token.endsWith(']')) {
                "Invalid button token (missing brackets): '$token'"
            }
            val body = token.substring(1, token.lastIndex)
            return when {
                body == "oct" -> Oct
                body == "bksp" -> Backspace
                body.startsWith('*') -> Multiply(parseNonNegativeInt(body.drop(1), token))
                body.startsWith('/') -> Divide(parseNonNegativeInt(body.drop(1), token))
                "->" in body -> {
                    val parts = body.split("->")
                    require(parts.size == 2) { "Invalid replace button token: '$token'" }
                    Replace(
                        from = parseNonNegativeInt(parts[0], token),
                        to = parseNonNegativeInt(parts[1], token),
                    )
                }
                else -> Digit(parseNonNegativeInt(body, token))
            }
        }

        private fun parseNonNegativeInt(raw: String, token: String): Int =
            raw.toIntOrNull()?.takeIf { it >= 0 }
                ?: throw IllegalArgumentException("Invalid numeric operand '$raw' in button '$token'")
    }
}

/**
 * Returns the sum of every distinct display value reachable from `0` in at most
 * [PART1_MAX_PRESSES] button presses via wave-by-wave BFS.
 */
fun part1(input: String): Int {
    val buttons = Button.parseAll(input)
    val visited = mutableSetOf(0)
    var frontier = listOf(0)

    repeat(PART1_MAX_PRESSES) {
        if (frontier.isEmpty()) return@repeat
        val nextFrontier = mutableListOf<Int>()
        for (current in frontier) {
            for (button in buttons) {
                val next = button(current)
                if (visited.add(next)) {
                    nextFrontier.add(next)
                }
            }
        }
        frontier = nextFrontier
    }

    return visited.sum()
}

/**
 * Returns the sum of every distinct 4-digit display value (`0..9999`) reachable from `0` in any
 * number of button presses using a zero-boxing primitive-array BFS.
 */
fun part2(input: String): Long {
    val buttons = Button.parseAll(input)
    val visited = BooleanArray(DISPLAY_LIMIT)
    val queue = IntArray(DISPLAY_LIMIT)

    visited[0] = true
    queue[0] = 0
    var head = 0
    var tail = 1
    var sum = 0L

    while (head < tail) {
        val current = queue[head++]
        sum += current

        for (button in buttons) {
            val next = button(current)
            if (next in 0 until DISPLAY_LIMIT && !visited[next]) {
                visited[next] = true
                queue[tail++] = next
            }
        }
    }

    return sum
}

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Executes checks covering every button operation, parser edge cases, and official examples.
 */
private fun runTests() {
    val testInput = "[9] [*9] [/2] [1->9] [oct] [bksp]"

    // Parser check
    check(
        "Button parser",
        expected = listOf(
            Button.Digit(9),
            Button.Multiply(9),
            Button.Divide(2),
            Button.Replace(1, 9),
            Button.Oct,
            Button.Backspace,
        ),
        actual = Button.parseAll(testInput),
    )

    // Individual button specification checks (including multi-digit operands)
    check("Digit: 0 -> [3] -> 3", 3, Button.Digit(3)(0))
    check("Digit: 3 -> [3] -> 33", 33, Button.Digit(3)(3))
    check("Digit multi-digit: 5 -> [12] -> 512", 512, Button.Digit(12)(5))
    check("Multiply: 0 -> [*11] -> 0", 0, Button.Multiply(11)(0))
    check("Multiply: 123 -> [*11] -> 1353", 1353, Button.Multiply(11)(123))
    check("Divide: 118 -> [/7] -> 16", 16, Button.Divide(7)(118))
    check("Divide: 16 -> [/7] -> 2", 2, Button.Divide(7)(16))
    check("Replace: 101 -> [1->8] -> 808", 808, Button.Replace(1, 8)(101))
    check("Replace: 0 -> [0->8] -> 8", 8, Button.Replace(0, 8)(0))
    check("Replace leading zero: 105 -> [1->0] -> 5", 5, Button.Replace(1, 0)(105))
    check("Oct: 123 -> [oct] -> 173", 173, Button.Oct(123))
    check("Oct: 173 -> [oct] -> 255", 255, Button.Oct(173))
    check("Oct: 0 -> [oct] -> 0", 0, Button.Oct(0))
    check("Backspace: 26 -> [bksp] -> 2", 2, Button.Backspace(26))
    check("Backspace: 2 -> [bksp] -> 0", 0, Button.Backspace(2))
    check("Backspace: 0 -> [bksp] -> 0", 0, Button.Backspace(0))

    // Edge case: Part 1 with no no-op button on 0 must still count 0, 1, 2, and 3 presses
    // Reachable from 0 with only [3]: {0, 3, 33, 333} -> sum = 369
    check("Part 1 edge case: no identity button on 0", 369, part1("[3]"))

    // Official Part 1 & Part 2 examples
    check("Part 1 Example", 4268, part1(testInput))
    check("Part 2 Example", 35332647L, part2(testInput))
}
