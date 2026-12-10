package com.sphericalchickens.aoc2026.day09

import com.sphericalchickens.utils.Heading
import com.sphericalchickens.utils.Vector
import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.readInputLines
import java.util.EnumSet
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2026, Day 9: Peaceful Parlor
 *
 * Repairs the damaged grid-aligned PCB mainboard traces of the ice cream parlor's
 * soft serve machine using edge-level constraint propagation (Part 1) combined with
 * Union-Find sub-loop elimination (Part 2).
 */
fun main() {
    // --- Verification ---
    println("🧪 Running tests...")
    runTests()
    println("✅ Tests passed!")

    // --- Setup ---
    val puzzleInput = readInputLines("aoc2026/day09_input.txt")
    println("\n--- Advent of Code 2026, Day 9: Peaceful Parlor ---")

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

private val scoringMap = mapOf(
    '|' to 2,
    '-' to 3,
    'F' to 5,
    '7' to 7,
    'L' to 11,
    'J' to 13,
)

private val symbolToHeadings: Map<Char, Set<Heading>> = mapOf(
    '|' to setOf(Heading.NORTH, Heading.SOUTH),
    '-' to setOf(Heading.EAST, Heading.WEST),
    'F' to setOf(Heading.EAST, Heading.SOUTH),
    '7' to setOf(Heading.SOUTH, Heading.WEST),
    'L' to setOf(Heading.NORTH, Heading.EAST),
    'J' to setOf(Heading.NORTH, Heading.WEST),
)

// Set equality is order-independent, so once a cell has 2 required headings
// we can resolve its exact trace symbol directly.
private val headingsToSymbol: Map<Set<Heading>, Char> =
    symbolToHeadings.entries.associate { (symbol, headings) -> headings to symbol }

private fun Vector.toPositionFactor(): Long = 1L + y.toLong() + (x * 1000L)

/**
 * Tracks connected components of confirmed trace segments so we can test in near-O(1) time
 * whether connecting two cells would close a premature sub-loop.
 */
private class DisjointSet(size: Int) {
    private val parent = IntArray(size) { it }
    private val componentSize = IntArray(size) { 1 }

    fun find(x: Int): Int {
        var root = x
        while (parent[root] != root) root = parent[root]

        // Iterative path compression keeps lookups flat without risking stack overflow.
        var curr = x
        while (curr != root) {
            val next = parent[curr]
            parent[curr] = root
            curr = next
        }
        return root
    }

    fun union(a: Int, b: Int) {
        var rootA = find(a)
        var rootB = find(b)
        if (rootA == rootB) return

        // Union by size keeps trees shallow.
        if (componentSize[rootA] < componentSize[rootB]) {
            val tmp = rootA
            rootA = rootB
            rootB = tmp
        }
        parent[rootB] = rootA
        componentSize[rootA] += componentSize[rootB]
    }

    fun sameComponent(a: Int, b: Int): Boolean = find(a) == find(b)
    fun sizeOf(x: Int): Int = componentSize[find(x)]
}

/**
 * Part 1: Deduce as many damaged traces as possible using only local degree-2 rules,
 * then return the total print time of all known traces.
 */
fun part1(input: List<String>): Long = solveMainboard(input, forbidSubloops = false)

/**
 * Part 2: Fully repair the mainboard by additionally forbidding any candidate edge
 * that would close a disconnected sub-loop smaller than the full trace circuit.
 */
fun part2(input: List<String>): Long = solveMainboard(input, forbidSubloops = true)

private fun solveMainboard(input: List<String>, forbidSubloops: Boolean): Long {
    if (input.isEmpty()) return 0L

    val height = input.size
    val width = input.first().length
    val cellCount = width * height

    val isObstruction = BooleanArray(cellCount) { idx ->
        input[idx / width][idx % width] == '#'
    }
    val targetSize = isObstruction.count { !it }

    // For every non-obstruction cell, each of the 4 orthogonal directions starts undecided
    // and eventually becomes either required (2) or forbidden (2).
    val required = Array(cellCount) { EnumSet.noneOf(Heading::class.java) }
    val forbidden = Array(cellCount) { EnumSet.noneOf(Heading::class.java) }
    val dsu = DisjointSet(cellCount)

    // Worklist of cells whose edge constraints changed and may now force further deductions.
    val worklist = ArrayDeque<Int>()
    val inWorklist = BooleanArray(cellCount)

    fun enqueue(idx: Int) {
        if (!isObstruction[idx] && !inWorklist[idx]) {
            inWorklist[idx] = true
            worklist.addLast(idx)
        }
    }

    fun neighborIndex(idx: Int, heading: Heading): Int {
        val nx = (idx % width) + heading.vector.x
        val ny = (idx / width) + heading.vector.y
        return if (nx in 0 until width && ny in 0 until height) ny * width + nx else -1
    }

    fun requireEdge(idx: Int, heading: Heading): Boolean {
        if (!required[idx].add(heading)) return false
        enqueue(idx)

        val neighbor = neighborIndex(idx, heading)
        if (neighbor != -1 && !isObstruction[neighbor]) {
            required[neighbor].add(heading.opposite())
            // Confirmed edges stitch cells into chains; unioning tracks chain length immediately.
            dsu.union(idx, neighbor)
            enqueue(neighbor)
        }
        return true
    }

    fun forbidEdge(idx: Int, heading: Heading): Boolean {
        if (!forbidden[idx].add(heading)) return false
        enqueue(idx)

        val neighbor = neighborIndex(idx, heading)
        if (neighbor != -1 && !isObstruction[neighbor]) {
            forbidden[neighbor].add(heading.opposite())
            enqueue(neighbor)
        }
        return true
    }

    // --- Seed initial constraints from board boundaries, obstructions, and undamaged traces ---
    for (idx in 0 until cellCount) {
        if (isObstruction[idx]) continue

        for (heading in Heading.entries) {
            val neighbor = neighborIndex(idx, heading)
            if (neighbor == -1 || isObstruction[neighbor]) {
                forbidEdge(idx, heading)
            }
        }

        val ch = input[idx / width][idx % width]
        symbolToHeadings[ch]?.let { connections ->
            for (heading in Heading.entries) {
                if (heading in connections) requireEdge(idx, heading) else forbidEdge(idx, heading)
            }
        }
    }

    // --- Rule 1: Local degree-2 propagation (Part 1 & Part 2) ---
    fun propagateLocal() {
        while (worklist.isNotEmpty()) {
            val idx = worklist.removeFirst()
            inWorklist[idx] = false

            when {
                // Once 2 edges are required, the remaining 2 directions cannot connect.
                required[idx].size == 2 && forbidden[idx].size < 2 -> {
                    for (heading in Heading.entries) {
                        if (heading !in required[idx]) forbidEdge(idx, heading)
                    }
                }
                // Once 2 edges are forbidden, the remaining 2 directions must connect.
                forbidden[idx].size == 2 && required[idx].size < 2 -> {
                    for (heading in Heading.entries) {
                        if (heading !in forbidden[idx]) requireEdge(idx, heading)
                    }
                }
            }
        }
    }

    // --- Convergence loop: alternate local propagation with Part 2's no-subloop rule ---
    var unresolved = (0 until cellCount).filter { !isObstruction[it] && required[it].size < 2 }

    while (true) {
        propagateLocal()
        unresolved = unresolved.filter { required[it].size < 2 }

        if (!forbidSubloops || unresolved.isEmpty()) break

        // Rule 2: Any undecided edge joining two cells already in the same trace component
        // would prematurely close a loop smaller than the entire board, so forbid it.
        var madeProgress = false
        for (idx in unresolved) {
            for (heading in Heading.entries) {
                if (heading in required[idx] || heading in forbidden[idx]) continue

                val neighbor = neighborIndex(idx, heading)
                if (neighbor != -1 &&
                    dsu.sameComponent(idx, neighbor) &&
                    dsu.sizeOf(idx) < targetSize
                ) {
                    if (forbidEdge(idx, heading)) {
                        madeProgress = true
                    }
                }
            }
        }
        if (!madeProgress) break
    }

    // --- Score all uniquely determined trace tiles ---
    return (0 until cellCount).sumOf { idx ->
        if (isObstruction[idx] || required[idx].size != 2) {
            0L
        } else {
            val symbol = headingsToSymbol.getValue(required[idx])
            val positionFactor = Vector(x = idx % width, y = idx / width).toPositionFactor()
            scoringMap.getValue(symbol) * positionFactor
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Executes checks to validate the core logic against the problem statement examples.
 */
private fun runTests() {
    val tinyInput = """
        F-7
        |#|
        L-J
    """.trimIndent().lines()

    val exampleInput = """
        ...#..
        ......
        F...F.
        L..7..
        ......
        ...#..
    """.trimIndent().lines()

    val largerInput = """
        ..........
        .|.F..|...
        ..|....-..
        ...L.F-..J
        L...#...-.
        .....-...|
        ..7#L..|..
        |.........
        ..||..-.-.
        ..........
    """.trimIndent().lines()

    check("Part 1 Tiny Example", 50_104L, part1(tinyInput))
    check("Part 1 Main Example", 290_521L, part1(exampleInput))
    check("Part 1 Larger Example", 1_853_455L, part1(largerInput))

    check("Part 2 Tiny Example", 50_104L, part2(tinyInput))
    check("Part 2 Main Example", 662_985L, part2(exampleInput))
    check("Part 2 Larger Example", 2_663_193L, part2(largerInput))
}
