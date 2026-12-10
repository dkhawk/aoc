package com.sphericalchickens.aoc2026.day10

import com.sphericalchickens.utils.Vector
import com.sphericalchickens.utils.buildGridNoFilter
import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.readInputText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.runBlocking
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2026, Day 10: Icy Expanse
 *
 * Placeholder template for Day 10.
 */
fun main() {
    // --- Verification ---
    println("🧪 Running tests...")
    runTests()
    println("✅ Tests passed!")

    // --- Setup ---
    // Regions are separated by blank lines, so read the full raw text.
    val puzzleInput = readInputText("aoc2026/day10_input.txt").lines()
    println("\n--- Advent of Code 2026, Day 10: Icy Expanse ---")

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

fun part1(input: List<String>): Long = runBlocking(Dispatchers.Default) {
    val sections = input.splitOnBlank()

    sections
        .map { region -> async { solveRegion(region).toLong() } }
        .awaitAll()
        .fold(1L) { acc, value -> acc * value }
}

suspend fun solveRegion(region: List<String>): Int = coroutineScope {
    val grid = buildGridNoFilter(region)
    val robots = grid.entries.filter { it.value == '@' }.map { it.key }

    robots
        .map { robot -> async { solve(robot, grid) } }
        .awaitAll()
        .sum()
}

suspend fun solveRegionBroadcast(region: List<String>): Int = coroutineScope {
    val grid = buildGridNoFilter(region)
    val starts = grid.entries.filter { it.value == '@' }.map { it.key }

    val queue = ArrayDeque<Pair<List<Vector>, Int>>()
    queue.add(starts to 0)
    val visited = mutableSetOf(starts)

    while (queue.isNotEmpty()) {
        val
    }

    0
}

fun solve(
    start: Vector,
    grid: Map<Vector, Char>
): Int {
    val visited = mutableSetOf(start)
    val queue = ArrayDeque<Pair<Vector, Int>>()
    queue.add(start to 0)

    while (queue.isNotEmpty()) {
        val (curr, cost) = queue.removeFirst()
        val nextCost = cost + 1

        val neighbors = curr.neighbors().map { it to grid[it]!! }

        if (neighbors.any { it.second == 'S' }) {
            return nextCost
        }

        neighbors
            .filter { it.second == '.' }
            .map { it.first }
            .forEach { nLocation ->
                if (visited.add(nLocation)) {
                    queue.add(nLocation to nextCost)
                }
            }
    }

    error("Unsolvable region")
}

fun part2(input: List<String>): Long = runBlocking(Dispatchers.Default) {
    val sections = input.splitOnBlank()

    sections
        .map { region -> async { solveRegion(region).toLong() } }
        .awaitAll()
        .fold(1L) { acc, value -> acc * value }
}

fun List<String>.splitOnBlank(): List<List<String>> =
    fold(mutableListOf(mutableListOf<String>())) { acc, line ->
        if (line.isBlank()) {
            if (acc.last().isNotEmpty()) acc.add(mutableListOf())
        } else {
            acc.last().add(line)
        }
        acc
    }.filter { it.isNotEmpty() }

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Executes checks to validate the core logic against the problem statement examples.
 */
private fun runTests() {
    val region1 = """
        ###################
        #@#...#@....#@....#
        #.#.#.#.###.#.#####
        #...#.#.#.#.#.#...#
        #.#####.#.#.#.#.#.#
        #....S#...#S#...#S#
        ###################
    """.trimIndent()

    val region2 = """
        #########################
        #@..#.#@....#@..#.#@....#
        #.###.#.#####.#.#.#####.#
        #.....#.#...#.#.#.#.#...#
        #####.#.#.###.###.#.#.###
        #....S#....S#....S#....S#
        #########################
    """.trimIndent()

    val region3 = """
        #########################
        #@..#...#@....#.#@......#
        #.#.#.#.#.#####.#.#.#####
        #.#...#.#.#.....#.#.....#
        #.#######.#.###.#.#####.#
        #...#...#.#...#.#.#...#.#
        #.#.#.###.###.#.#.###.#.#
        #.#....S#.....#S#...#..S#
        #########################
    """.trimIndent()

//    check("Part 1: Region 1 (3 robots)", 28L, part1(region1.lines()))
//    check("Part 1: Region 2 (4 robots)", 36L, part1(region2.lines()))
//    check("Part 1: Region 3 (3 robots)", 48L, part1(region3.lines()))

    val allRegions = listOf(region1, region2, region3).joinToString("\n\n")
    // 28 * 36 * 48 = 48384
//    check("Part 1: Combined product", 48384L, part1(allRegions.lines()))

    // Part 2 broadcast mode examples:
    // Region 1: 21 (e.g. RRRRDLLLLDDDDRRUURRDD)
    // Region 2: 16 (e.g. DDRRRRDDLLDRDRRR)
    // Region 3: 34 (e.g. RRRLDLLDDDDRRDDRRRRUULLLUURRRRDDDD)
    check("Part 2: Region 1 (broadcast, 3 robots)", 21L, part2(region1.lines()))
//    check("Part 2: Region 2 (broadcast, 4 robots)", 16L, part2(region2.lines()))
//    check("Part 2: Region 3 (broadcast, 3 robots)", 34L, part2(region3.lines()))

    // 21 * 16 * 34 = 11424
//    check("Part 2: Combined product", 11424L, part2(allRegions.lines()))
}
