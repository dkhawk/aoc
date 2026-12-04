package com.sphericalchickens.aoc2020gem.day03

import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.readInputLines
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2020, Day 3: Toboggan Trajectory (Gemini Solution)
 *
 * Counts trees (`#`) encountered while tobogganing down a horizontally repeating forest map
 * along fixed rational slopes `(right, down)`.
 */
fun main() {
    // --- Verification ---
    println("🧪 Running tests...")
    runTests()
    println("✅ Tests passed!")

    // --- Setup ---
    val puzzleInput = readInputLines("aoc2020/day03_input.txt")
    println("\n--- Advent of Code 2020, Day 3: Toboggan Trajectory (Gemini Solution) ---")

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

private const val TREE = '#'

/**
 * A discrete toboggan trajectory moving [right] columns for every [down] rows descended.
 */
private data class Slope(val right: Int, val down: Int)

private val PART_2_SLOPES = listOf(
    Slope(right = 1, down = 1),
    Slope(right = 3, down = 1),
    Slope(right = 5, down = 1),
    Slope(right = 7, down = 1),
    Slope(right = 1, down = 2),
)

/**
 * Counts trees encountered on the default slope of right 3, down 1.
 */
fun part1(input: List<String>): Long =
    countTrees(input, Slope(right = 3, down = 1))

/**
 * Multiplies the tree counts encountered across all five candidate slopes.
 *
 * Uses `Long` arithmetic because the product of five three-digit tree counts easily overflows
 * a signed 32-bit `Int`.
 */
fun part2(input: List<String>): Long =
    PART_2_SLOPES.fold(1L) { product, slope -> product * countTrees(input, slope) }

/**
 * Simulates descending [grid] from `(0, 0)` along [slope].
 *
 * Because the map repeats infinitely to the right, modulo arithmetic on the column coordinate
 * avoids expanding or copying any rows (`O(height / down)` time, `O(1)` extra space).
 */
private fun countTrees(grid: List<String>, slope: Slope): Long {
    var trees = 0L
    var col = 0
    for (row in grid.indices step slope.down) {
        val line = grid[row]
        if (line[col % line.length] == TREE) {
            trees++
        }
        col += slope.right
    }
    return trees
}

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Validates individual slope counts and both parts against the problem statement's example forest.
 */
private fun runTests() {
    val exampleMap = """
        ..##.......
        #...#...#..
        .#....#..#.
        ..#.#...#.#
        .#...##..#.
        ..#.##.....
        .#.#.#....#
        .#........#
        #.##...#...
        #...##....#
        .#..#...#.#
    """.trimIndent().lines()

    check("Part 1: slope (3, 1)", 7L, part1(exampleMap))
    check("Part 2: slope (1, 1)", 2L, countTrees(exampleMap, Slope(1, 1)))
    check("Part 2: slope (5, 1)", 3L, countTrees(exampleMap, Slope(5, 1)))
    check("Part 2: slope (7, 1)", 4L, countTrees(exampleMap, Slope(7, 1)))
    check("Part 2: slope (1, 2)", 2L, countTrees(exampleMap, Slope(1, 2)))
    check("Part 2: product of all five slopes", 336L, part2(exampleMap))
}
