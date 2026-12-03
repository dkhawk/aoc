package com.sphericalchickens.aoc2026gem.day03

import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.readInputLines
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2026, Day 3: Foggy Forest (Gemini Solution)
 *
 * Counts sets of four trees (`#`) on a 2D forest map that form the corners of a square—first
 * restricting to grid-aligned squares (Part 1), then counting squares at any rotation (Part 2).
 *
 * ## Literate Walkthrough
 *
 * ### 1. Flat Cache-Friendly Representation ([ForestMap])
 * Representing a dense grid with a `Map<Vector, Char>` incurs hash computation and object
 * allocation on every corner lookup. Instead, [ForestMap] parses the input once into:
 * - A flat row-major [BooleanArray] (`occupancy`), turning every membership test `hasTree(x, y)`
 *   into a single bounds check and array read with zero allocations.
 * - Row-grouped sorted `x` coordinates (`treeXsByRow`) for Part 1.
 * - Parallel row-major coordinate arrays (`treeXs`, `treeYs`) for Part 2.
 *
 * ### 2. Canonical Edge Selection Prevents Double-Counting
 * Every square has four directed clockwise edges that are 90° rotations of one another:
 * `(dx, dy)`, `(-dy, dx)`, `(-dx, -dy)`, and `(dy, -dx)`.
 *
 * Partitioning the non-zero plane into four mutually exclusive half-open quadrants guarantees
 * that **exactly one** of a square's four edges satisfies `dx > 0 && dy >= 0`:
 * - For axis-aligned squares (Part 1), `dy == 0 && dx > 0` selects the unique **top edge**.
 * - For arbitrary rotations (Part 2), `dx > 0 && dy >= 0` selects the unique edge pointing
 *   strictly right and downward-or-horizontal.
 *
 * From a canonical edge `(x1, y1) -> (x2, y2)` with `dx = x2 - x1` and `dy = y2 - y1`, rotating
 * clockwise in screen coordinates (`x` right, `y` down) gives the remaining two corners directly:
 *
 *     c3 = (x2 - dy, y2 + dx)
 *     c4 = (x1 - dy, y1 + dx)
 *
 * ### 3. Monotonicity & Early Bounds Pruning
 * Storing trees in row-major order (`y` ascending, then `x` ascending) yields two free speedups:
 * - Any second corner satisfying `dx > 0 && dy >= 0` is guaranteed to appear at a strictly higher
 *   index `j > i` in `(treeXs, treeYs)`, so we never re-scan earlier rows or allocate filtered
 *   candidate lists.
 * - Because `dy = treeYs[j] - y1` increases monotonically with `j`, the moment `dy > x1`, the
 *   fourth corner's `x` coordinate (`x1 - dy`) is guaranteed negative for `j` and every later
 *   tree, letting the inner loop `break` early. Similarly, Part 1 breaks once `y + side >= height`.
 */
fun main() {
    // --- Verification ---
    println("🧪 Running tests...")
    runTests()
    println("✅ Tests passed!")

    // --- Setup ---
    val puzzleInput = readInputLines("aoc2026/day03_input.txt")
    println("\n--- Advent of Code 2026, Day 3: Foggy Forest (Gemini Solution) ---")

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

private const val TREE_CHAR = '#'

/**
 * Immutable spatial index of tree positions in a 2D forest grid.
 *
 * Combines an `O(1)` flat occupancy bitmap with row-major coordinate arrays so both parts can
 * enumerate canonical square edges without per-pair object allocations.
 */
private class ForestMap private constructor(
    private val width: Int,
    private val height: Int,
    private val occupancy: BooleanArray,
    private val treeXsByRow: Array<IntArray>,
    private val treeXs: IntArray,
    private val treeYs: IntArray,
) {
    /**
     * Returns `true` if `(x, y)` lies inside the map bounds and contains a tree.
     */
    fun hasTree(x: Int, y: Int): Boolean =
        x in 0 until width && y in 0 until height && occupancy[y * width + x]

    /**
     * Counts all grid-aligned squares with trees at all four corners.
     *
     * Pairs of trees `(x1, y)` and `(x2, y)` on the same row uniquely specify each square's
     * top edge. Because each row's `x` array is sorted ascending, `side = x2 - x1` grows
     * monotonically, allowing an early exit once the bottom edge would fall below the grid.
     */
    fun countAxisAlignedSquares(): Int {
        var squares = 0

        for (y in 0 until height) {
            val rowXs = treeXsByRow[y]
            val rowCount = rowXs.size
            val maxSide = height - 1 - y

            for (i in 0 until rowCount - 1) {
                val x1 = rowXs[i]
                for (j in i + 1 until rowCount) {
                    val x2 = rowXs[j]
                    val side = x2 - x1
                    if (side > maxSide) break

                    val bottomY = y + side
                    if (hasTree(x1, bottomY) && hasTree(x2, bottomY)) {
                        squares++
                    }
                }
            }
        }

        return squares
    }

    /**
     * Counts all squares at any rotation whose four corners all contain trees.
     *
     * Scans row-major pairs `(i, j)` with `j > i` and `dx > 0` (implicitly `dy >= 0`), visiting
     * each square's unique canonical edge exactly once. Because `dy` is non-decreasing in `j`,
     * once `dy > x1` the fourth corner `x1 - dy` is permanently out of bounds to the left.
     */
    fun countAllSquares(): Int {
        var squares = 0
        val totalTrees = treeXs.size

        for (i in 0 until totalTrees - 1) {
            val x1 = treeXs[i]
            val y1 = treeYs[i]

            for (j in i + 1 until totalTrees) {
                val y2 = treeYs[j]
                val dy = y2 - y1
                if (dy > x1) break

                val x2 = treeXs[j]
                val dx = x2 - x1
                if (dx <= 0) continue

                // Rotate (dx, dy) 90° clockwise in screen coordinates to find corners 3 and 4.
                val c3x = x2 - dy
                val c3y = y2 + dx
                val c4x = x1 - dy
                val c4y = y1 + dx

                if (hasTree(c3x, c3y) && hasTree(c4x, c4y)) {
                    squares++
                }
            }
        }

        return squares
    }

    companion object {
        /**
         * Parses raw grid lines into a [ForestMap].
         *
         * Handles empty input gracefully and tolerates varying line lengths by taking the
         * maximum row width.
         */
        fun fromLines(lines: List<String>): ForestMap {
            val height = lines.size
            val width = lines.maxOfOrNull(String::length) ?: 0
            val occupancy = BooleanArray(width * height)

            val allXs = mutableListOf<Int>()
            val allYs = mutableListOf<Int>()

            val treeXsByRow = Array(height) { y ->
                val line = lines[y]
                val rowXs = mutableListOf<Int>()
                val rowOffset = y * width

                for (x in line.indices) {
                    if (line[x] == TREE_CHAR) {
                        occupancy[rowOffset + x] = true
                        rowXs.add(x)
                        allXs.add(x)
                        allYs.add(y)
                    }
                }
                rowXs.toIntArray()
            }

            return ForestMap(
                width = width,
                height = height,
                occupancy = occupancy,
                treeXsByRow = treeXsByRow,
                treeXs = allXs.toIntArray(),
                treeYs = allYs.toIntArray(),
            )
        }
    }
}

/**
 * Counts grid-aligned squares formed by four trees (`#`) in [input].
 */
fun part1(input: List<String>): Int = ForestMap.fromLines(input).countAxisAlignedSquares()

/**
 * Counts all squares (axis-aligned and rotated) formed by four trees (`#`) in [input].
 */
fun part2(input: List<String>): Int = ForestMap.fromLines(input).countAllSquares()

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Executes checks to validate both parts against all problem statement examples and edge cases.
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

    // Part 1 examples
    check("Part 1: 1 square (corners)", part1(oneSquareCorners) == 1)
    check("Part 1: 1 square (offset)", part1(oneSquareOffset) == 1)
    check("Part 1: 1 square (small)", part1(oneSquareSmall) == 1)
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

    // Part 2 examples
    check("Part 2: 1 square (corners)", part2(oneSquareCorners) == 1)
    check("Part 2: 1 square (tilted 5x5)", part2(part2OneSquareTilted1) == 1)
    check("Part 2: 1 square (diamond)", part2(part2OneSquareDiamond) == 1)
    check("Part 2: 1 square (tilted 7x7)", part2(part2OneSquareTilted2) == 1)
    check("Part 2: 6 squares (3x3 lattice)", part2(part2SixSquaresGrid) == 6)
    check("Part 2: 6 squares (tilted lattice)", part2(part2SixSquaresTilted) == 6)
    check("Part 2: 5 squares (with noise)", part2(oneSquareWithNoise) == 5)
    check("Part 2: 196 squares (full 7x7)", part2(part2Full7x7) == 196)

    // Edge cases: empty input, non-square rectangle, and 3-tree near-miss
    val rectangleOnly = """
        #...#
        .....
        #...#
    """.trimIndent().lines()

    val threeTreesOnly = """
        ##
        #.
    """.trimIndent().lines()

    check("Part 1: empty input", part1(emptyList()) == 0)
    check("Part 2: empty input", part2(emptyList()) == 0)
    check("Part 1: non-square rectangle", part1(rectangleOnly) == 0)
    check("Part 2: non-square rectangle", part2(rectangleOnly) == 0)
    check("Part 1: 3 trees only", part1(threeTreesOnly) == 0)
    check("Part 2: 3 trees only", part2(threeTreesOnly) == 0)
}
