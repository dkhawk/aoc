package com.sphericalchickens.aoc2020.day03

import com.sphericalchickens.utils.Vector
import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.getBounds
import com.sphericalchickens.utils.readInputLines
import com.sphericalchickens.utils.toGrid
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2020, Day 3: Toboggan Trajectory
 *
 * Counts trees (`#`) encountered while tobogganing down a horizontally repeating forest map
 * along fixed slopes `(right, down)`.
 */
fun main() {
    // --- Verification ---
    println("🧪 Running tests...")
    runTests()
    println("✅ Tests passed!")

    // --- Setup ---
    val puzzleInput = readInputLines("aoc2020/day03_input.txt")
    println("\n--- Advent of Code 2020, Day 3: Toboggan Trajectory ---")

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

fun part1(input: List<String>): Int {
    val slope = Vector(3, 1)

    val grid = input.toGrid()
    return findTreesFromSlop(grid, slope)
}

private fun findTreesFromSlop(
    grid: Map<Vector, Char>,
    slope: Vector
): Int {
    val maxPoint = grid.getBounds().max
    val width = maxPoint.x + 1

    var current = Vector.Origin

    var sum = 0
    while (current.y <= maxPoint.y) {
        val c = Vector(current.x % width, current.y)
        sum += if (grid[c] == '#') 1 else 0
        current += slope
    }

    return sum
}

fun part2(input: List<String>): Long {
//    Right 1, down 1.
//    Right 3, down 1. (This is the slope you already checked.)
//    Right 5, down 1.
//    Right 7, down 1.
//    Right 1, down 2.

    val grid = input.toGrid()

    return listOf(
        Vector(1, 1),
        Vector(3, 1),
        Vector(5, 1),
        Vector(7, 1),
        Vector(1, 2),
    ).fold(1L) { acc, slope ->
        acc * findTreesFromSlop(grid, slope)
    }
}

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Executes checks to validate the core logic against the problem statement examples.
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

    // Slope (3, 1) encounters 7 trees.
    check("Part 1: slope (3, 1)", 7, part1(exampleMap))

    // Slopes (1,1), (3,1), (5,1), (7,1), (1,2) encounter 2, 7, 3, 4, and 2 trees -> product 336.
    check("Part 2: product of all five slopes", 336L, part2(exampleMap))
}
