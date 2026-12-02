package com.sphericalchickens.aoc2026gem.day02

import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.readInputText
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2026, Day 2: Fulminating Farmland (Gemini Solution)
 *
 * Computes the total distance a farm robot travels across a repeating 6-color waypoint track
 * (`roygbv...`), both for the given program (Part 1) and after greedily rearranging its
 * instructions to maximize every jump (Part 2).
 *
 * ## Literate Walkthrough
 *
 * ### 1. Waypoints as a Cyclic Group (`Z_6`)
 * Because the waypoint colors repeat every six positions (`r, o, y, g, b, v`), modeling them as
 * an `enum class` [Waypoint] lets each color's [Enum.ordinal] serve directly as its ring index
 * `0..5`. The forward distance from color `a` to the *next* occurrence of color `b` is strictly
 * in `1..6` (never `0`, since jumping to the same color wraps a full cycle of `6`). Using
 * Kotlin's Euclidean [Int.mod]:
 *
 *     distance(a, b) = (b - a - 1).mod(6) + 1
 *
 * This replaces per-step substring slicing with a single branchless `O(1)` arithmetic expression
 * and zero temporary string allocations.
 *
 * ### 2. Unified State Transition via [RobotState]
 * Both Part 1 and Part 2 advance an immutable [RobotState] consisting of `(current, totalDistance)`.
 * Extending [RobotState.moveTo] with an optional `repetitions` count lets Part 2 score an entire
 * run of `c` identical instructions in `O(1)` arithmetic: the first instruction moves from
 * `current` to `next`, and the remaining `c - 1` instructions each traverse a full cycle of `6`.
 *
 * ### 3. Zero-Reconstruction Part 2 in `O(n)` Time and `O(1)` Space
 * To maximize distance at every move, the robot should always exhaust all remaining copies of its
 * current color (distance `6`), then jump to the immediately preceding color in `roygbv` (distance
 * `5`). Starting from [Waypoint.RED], this greedy order is fixed: `r -> v -> b -> g -> y -> o`.
 * Counting instruction frequencies into a 6-element [IntArray] and folding across those six colors
 * computes the exact Part 2 distance without ever materializing the rearranged program string.
 */
fun main() {
    // --- Verification ---
    println("🧪 Running tests...")
    runTests()
    println("✅ Tests passed!")

    // --- Setup ---
    val puzzleInput = readInputText("aoc2026/day02_input.txt").trim()
    println("\n--- Advent of Code 2026, Day 2: Fulminating Farmland (Gemini Solution) ---")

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
 * The six repeating waypoint colors in track order (`roygbv`).
 *
 * Declaration order is load-bearing: each entry's [ordinal] is its coordinate in `Z_6`.
 */
private enum class Waypoint(val code: Char) {
    RED('r'),
    ORANGE('o'),
    YELLOW('y'),
    GREEN('g'),
    BLUE('b'),
    VIOLET('v');

    /**
     * Returns the forward distance (`1..6`) from this waypoint to the very next [target] waypoint.
     *
     * Subtracting 1 before applying Euclidean modulo shifts the `0..5` remainder range onto `1..6`,
     * so `target == this` naturally evaluates to `(-1).mod(6) + 1 = 6`.
     */
    fun distanceTo(target: Waypoint): Int =
        (target.ordinal - ordinal - 1).mod(CYCLE_LENGTH) + 1

    companion object {
        val CYCLE_LENGTH: Int = entries.size

        /**
         * Reverse-cyclic greedy order starting at [RED]: `r -> v -> b -> g -> y -> o`.
         */
        val MAX_DISTANCE_ORDER: List<Waypoint> = listOf(RED, VIOLET, BLUE, GREEN, YELLOW, ORANGE)

        /**
         * Translates a single program character into its [Waypoint], failing fast on invalid input.
         */
        fun fromCode(code: Char): Waypoint = when (code) {
            'r' -> RED
            'o' -> ORANGE
            'y' -> YELLOW
            'g' -> GREEN
            'b' -> BLUE
            'v' -> VIOLET
            else -> throw IllegalArgumentException("Unknown waypoint color code: '$code'")
        }
    }
}

/**
 * Immutable snapshot of the robot's current waypoint and cumulative distance traveled.
 */
private data class RobotState(
    val current: Waypoint = Waypoint.RED,
    val totalDistance: Long = 0L,
) {
    /**
     * Advances the robot to [next] [repetitions] consecutive times.
     *
     * The first move covers `current.distanceTo(next)`, while each subsequent move to the same
     * color travels one full [Waypoint.CYCLE_LENGTH] (`6`).
     */
    fun moveTo(next: Waypoint, repetitions: Int = 1): RobotState {
        require(repetitions > 0) { "Repetitions must be positive, got $repetitions." }
        val firstJump = current.distanceTo(next).toLong()
        val repeatedJumps = (repetitions - 1).toLong() * Waypoint.CYCLE_LENGTH
        return RobotState(
            current = next,
            totalDistance = totalDistance + firstJump + repeatedJumps,
        )
    }
}

/**
 * Simulates the robot executing [input] in its original order starting from [Waypoint.RED]
 * and returns the total distance traveled.
 */
fun part1(input: String): Long =
    input.trim()
        .fold(RobotState()) { state, code ->
            state.moveTo(Waypoint.fromCode(code))
        }
        .totalDistance

/**
 * Rearranges [input] conceptually into [Waypoint.MAX_DISTANCE_ORDER] and computes the resulting
 * maximum travel distance directly from color counts without reconstructing the program string.
 */
fun part2(input: String): Long {
    val counts = countWaypoints(input.trim())

    return Waypoint.MAX_DISTANCE_ORDER
        .fold(RobotState()) { state, waypoint ->
            val count = counts[waypoint.ordinal]
            if (count > 0) state.moveTo(waypoint, repetitions = count) else state
        }
        .totalDistance
}

/**
 * Tallies occurrences of each [Waypoint] in a single pass using a fixed 6-slot primitive array.
 */
private fun countWaypoints(program: String): IntArray =
    IntArray(Waypoint.CYCLE_LENGTH).apply {
        for (code in program) {
            this[Waypoint.fromCode(code).ordinal]++
        }
    }

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Executes checks to validate both parts against all problem statement examples and edge cases.
 */
private fun runTests() {
    // Part 1 examples
    check("Part 1: obbvb", part1("obbvb") == 16L)
    check("Part 1: roygbv", part1("roygbv") == 11L)
    check("Part 1: vbgyor", part1("vbgyor") == 30L)
    check("Part 1: vvvvvv", part1("vvvvvv") == 35L)

    // Part 2 examples
    check("Part 2: rybryb", part2("rybryb") == 32L)
    check("Part 2: vrvbvg", part2("vrvbvg") == 33L)
    check("Part 2: groovyyoyo", part2("groovyyoyo") == 55L)
    check("Part 2: roygbvroygbvroygbv", part2("roygbvroygbvroygbv") == 103L)

    // Edge cases: empty program and single full-cycle jump from RED to RED
    check("Part 1: empty program", part1("") == 0L)
    check("Part 2: empty program", part2("") == 0L)
    check("Part 1: single red wrap", part1("r") == 6L)
    check("Part 2: single red wrap", part2("r") == 6L)
}
