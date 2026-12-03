package com.sphericalchickens.aoc2026.day03

import com.sphericalchickens.utils.Vector
import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.readInputLines
import com.sphericalchickens.utils.toGrid
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2026, Day 3: Foggy Forest
 *
 * Given a grid map of trees (`#`) and ground (`.`), count how many times four trees occur
 * at the four corners of a grid-aligned square.
 */
fun main() {
    // --- Verification ---
    println("🧪 Running tests...")
    runTests()
    println("✅ Tests passed!")

    // --- Setup ---
    val puzzleInput = readInputLines("aoc2026/day03_input.txt")
    println("\n--- Advent of Code 2026, Day 3: Foggy Forest ---")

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

fun part1(input: List<String>): Int {
    val g = input.toGrid()
    val hashes = g.filter { it.value == '#' }.keys
    val rows = hashes.groupBy { it.y }

    return rows.map { (i, vectors) ->
        vectors.pairwiseCombinations().filter {(a, b) ->
            val delta = b.x - a.x
            val v1 = Vector(a.x, a.y + delta)
            val v2 = Vector(a.x + delta, a.y + delta)

            g[v1] == '#' && g[v2] == '#'
        }.count()
    }.sum()
}

fun <T> List<T>.pairwiseCombinations(): Sequence<Pair<T, T>> = sequence {
    for (i in 0 until size - 1) {
        for (j in i + 1 until size) {
            yield(this@pairwiseCombinations[i] to this@pairwiseCombinations[j])
        }
    }
}


fun part2(input: List<String>): Int {
    val g = input.toGrid()
    val hashes = g.filter { it.value == '#' }.keys

    return hashes.sumOf { location ->
        val candidates = hashes.filter { (x, y) -> x > location.x && y >= location.y }

        candidates.count { c ->
            val delta = c - location

            // Rotation around the second corner
            val r1 = Vector(-delta.y, delta.x)

            // Rotation around the third corner
            val r2 = Vector(-r1.y, r1.x)

            // Third corner
            val c3 = c + r1

            // Fourth corner
            val c4 = c3 + r2

            g[c3] == '#' && g[c4] == '#'
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Executes checks to validate the core logic against the problem statement's example maps.
 */
private fun runTests() {
    val oneSquareCorners = """
        #...#
        .....
        .....
        .....
        #...#
    """.trimIndent().lines()

    val oneSquareOffset = """
        .#..#
        .....
        .....
        .#..#
        .....
    """.trimIndent().lines()

    val oneSquareSmall = """
        .....
        .....
        .##..
        .##..
        .....
    """.trimIndent().lines()

    val oneSquareWithNoise = """
        #.###
        .##.#
        ##.##
        .#.#.
        .##.#
    """.trimIndent().lines()

    val twoSquaresConcentric = """
        #..#
        .##.
        .##.
        #..#
    """.trimIndent().lines()

    val twoSquaresSharedCorner = """
        #...#
        .....
        ..#.#
        .....
        #.#.#
    """.trimIndent().lines()

    val twoSquaresOverlapping = """
        #...#..
        .......
        ..#...#
        .......
        #...#..
        .......
        ..#...#
    """.trimIndent().lines()

    val twoSquaresMixed = """
        .##..
        .##.#
        .....
        #.##.
        ..##.
    """.trimIndent().lines()

    val fiveSquaresGrid = """
        #.#.#
        .....
        #.#.#
        .....
        #.#.#
    """.trimIndent().lines()

    val thirtySquaresFull = """
        #####
        #####
        #####
        #####
        #####
    """.trimIndent().lines()

    check("Part 1: 1 square (corners)", part1(oneSquareCorners) == 1)
    check("Part 1: 1 square (offset)", part1(oneSquareOffset) == 1)
    check("Part 1: 1 square (smal)", part1(oneSquareSmall) == 1)
    check("Part 1: 1 square (with noise)", part1(oneSquareWithNoise) == 1)
    check("Part 1: 2 squares (concentric)", part1(twoSquaresConcentric) == 2)
    check("Part 1: 2 squares (shared corner)", part1(twoSquaresSharedCorner) == 2)
    check("Part 1: 2 squares (overlapping)", part1(twoSquaresOverlapping) == 2)
    check("Part 1: 2 squares (mixed)", part1(twoSquaresMixed) == 2)
    check("Part 1: 5 squares (3x3 lattice)", part1(fiveSquaresGrid) == 5)
    check("Part 1: 30 squares (full 5x5)", part1(thirtySquaresFull) == 30)

    val part2OneSquareTilted1 = """
        .#...
        ....#
        .....
        #....
        ...#.
    """.trimIndent().lines()

    val part2OneSquareDiamond = """
        ..#..
        .....
        #...#
        .....
        ..#..
    """.trimIndent().lines()

    val part2OneSquareTilted2 = """
        ....#..
        .......
        #......
        .......
        ......#
        .......
        ..#....
    """.trimIndent().lines()

    val part2SixSquaresGrid = """
        #..#..#
        .......
        .......
        #..#..#
        .......
        .......
        #..#..#
    """.trimIndent().lines()

    val part2SixSquaresTilted = """
        ..#....
        ....#..
        .#....#
        ...#...
        #....#.
        ..#....
        ....#..
    """.trimIndent().lines()

    val part2Full7x7 = """
        #######
        #######
        #######
        #######
        #######
        #######
        #######
    """.trimIndent().lines()

    check("Part 2: 1 square (corners)", part2(oneSquareCorners) == 1)
    check("Part 2: 1 square (tilted 5x5)", part2(part2OneSquareTilted1) == 1)
    check("Part 2: 1 square (diamond)", part2(part2OneSquareDiamond) == 1)
    check("Part 2: 1 square (tilted 7x7)", part2(part2OneSquareTilted2) == 1)
    check("Part 2: 6 squares (3x3 lattice)", part2(part2SixSquaresGrid) == 6)
    check("Part 2: 6 squares (tilted lattice)", part2(part2SixSquaresTilted) == 6)
    check("Part 2: 5 squares (with noise)", part2(oneSquareWithNoise) == 5)
    check("Part 2: 196 squares (full 7x7)", part2(part2Full7x7) == 196)
}
