package com.sphericalchickens.aoc2026.day10

import com.sphericalchickens.utils.Heading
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
import java.util.PriorityQueue
import kotlin.math.max
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2026, Day 10: Icy Expanse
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

private class Chamber(
    val cellCount: Int,
    val startId: Int,
    val goalId: Int,
    val nextCell: IntArray, // [cellId * 4 + dir]
    val distToGoal: IntArray, // [cellId]
    val needDir: IntArray, // [cellId * 4 + dir]
    val signature: String,
)

private fun Heading.oppositeIndex(): Int = when (this) {
    Heading.NORTH -> Heading.SOUTH.ordinal
    Heading.SOUTH -> Heading.NORTH.ordinal
    Heading.EAST -> Heading.WEST.ordinal
    Heading.WEST -> Heading.EAST.ordinal
}

private fun extractChamber(start: Vector, grid: Map<Vector, Char>): Chamber {
    val cells = mutableListOf<Vector>()
    val idByPos = HashMap<Vector, Int>()
    val bfs = ArrayDeque<Vector>()
    bfs.add(start)
    idByPos[start] = 0
    cells.add(start)

    var directedEdges = 0
    var goalId = -1

    while (bfs.isNotEmpty()) {
        val pos = bfs.removeFirst()
        val id = idByPos.getValue(pos)
        if (grid[pos] == 'S') goalId = id

        for (heading in Heading.entries) {
            val next = pos.advance(heading)
            val ch = grid[next] ?: '#'
            if (ch != '#') {
                directedEdges++
                if (next !in idByPos) {
                    idByPos[next] = cells.size
                    cells.add(next)
                    bfs.add(next)
                }
            }
        }
    }

    require(goalId >= 0) { "No shelter found in chamber starting at $start" }

    val n = cells.size
    val isTree = (directedEdges / 2) == (n - 1)
    val nextCell = IntArray(n * 4)
    for (id in 0 until n) {
        val pos = cells[id]
        for (dir in 0 until 4) {
            val next = pos.advance(Heading.entries[dir])
            nextCell[id * 4 + dir] = idByPos[next] ?: id
        }
    }

    // Reverse BFS from goalId to compute exact single-robot distance & directional lower bounds
    val distToGoal = IntArray(n) { -1 }
    val needDir = IntArray(n * 4)
    val revQueue = IntArray(n)
    var head = 0
    var tail = 0
    distToGoal[goalId] = 0
    revQueue[tail++] = goalId

    while (head < tail) {
        val curr = revQueue[head++]
        val currPos = cells[curr]
        val nextDist = distToGoal[curr] + 1
        for (heading in Heading.entries) {
            val neighborId = idByPos[currPos.advance(heading)] ?: continue
            if (distToGoal[neighborId] == -1) {
                distToGoal[neighborId] = nextDist
                if (isTree) {
                    val baseCurr = curr * 4
                    val baseNbr = neighborId * 4
                    for (d in 0 until 4) {
                        needDir[baseNbr + d] = needDir[baseCurr + d]
                    }
                    // Moving from neighborId -> curr uses the opposite of heading
                    needDir[baseNbr + heading.oppositeIndex()]++
                }
                revQueue[tail++] = neighborId
            }
        }
    }

    if (!isTree) {
        val goalPos = cells[goalId]
        for (id in 0 until n) {
            val pos = cells[id]
            val dx = goalPos.x - pos.x
            val dy = goalPos.y - pos.y
            val base = id * 4
            if (dy < 0) needDir[base + Heading.NORTH.ordinal] = -dy
            if (dy > 0) needDir[base + Heading.SOUTH.ordinal] = dy
            if (dx > 0) needDir[base + Heading.EAST.ordinal] = dx
            if (dx < 0) needDir[base + Heading.WEST.ordinal] = -dx
        }
    }

    // Normalized chamber signature for deduplicating identical chambers
    val minX = cells.minOf { it.x }
    val minY = cells.minOf { it.y }
    val goalPos = cells[goalId]
    val normalizedCells = cells.map { (it.x - minX) to (it.y - minY) }.sortedWith(compareBy({ it.second }, { it.first }))
    val signature = buildString {
        append(start.x - minX).append(',').append(start.y - minY).append('|')
        append(goalPos.x - minX).append(',').append(goalPos.y - minY).append('|')
        for ((x, y) in normalizedCells) append(x).append(',').append(y).append(';')
    }

    return Chamber(
        cellCount = n,
        startId = 0,
        goalId = goalId,
        nextCell = nextCell,
        distToGoal = distToGoal,
        needDir = needDir,
        signature = signature,
    )
}

private fun buildPairDistances(a: Chamber, b: Chamber): IntArray {
    val na = a.cellCount
    val nb = b.cellCount

    // Build reverse transition lists: rev[to * 4 + dir] = array of fromCells
    fun buildRev(c: Chamber): Array<IntArray> {
        val counts = IntArray(c.cellCount * 4)
        for (from in 0 until c.cellCount) {
            val base = from * 4
            for (d in 0 until 4) {
                counts[c.nextCell[base + d] * 4 + d]++
            }
        }
        val rev = Array(c.cellCount * 4) { IntArray(counts[it]) }
        val pos = IntArray(c.cellCount * 4)
        for (from in 0 until c.cellCount) {
            val base = from * 4
            for (d in 0 until 4) {
                val idx = c.nextCell[base + d] * 4 + d
                rev[idx][pos[idx]++] = from
            }
        }
        return rev
    }

    val revA = buildRev(a)
    val revB = buildRev(b)
    val dist = IntArray(na * nb) { -1 }
    val queue = IntArray(na * nb)
    var head = 0
    var tail = 0

    val goalIdx = a.goalId * nb + b.goalId
    dist[goalIdx] = 0
    queue[tail++] = goalIdx

    while (head < tail) {
        val state = queue[head++]
        val u = state / nb
        val v = state % nb
        val nextDist = dist[state] + 1
        for (d in 0 until 4) {
            val prevAs = revA[u * 4 + d]
            val prevBs = revB[v * 4 + d]
            for (pa in prevAs) {
                val rowBase = pa * nb
                for (pb in prevBs) {
                    val prevState = rowBase + pb
                    if (dist[prevState] == -1) {
                        dist[prevState] = nextDist
                        queue[tail++] = prevState
                    }
                }
            }
        }
    }

    return dist
}

private class AStarNode(val state: Long, val g: Int, val f: Int) : Comparable<AStarNode> {
    override fun compareTo(other: AStarNode): Int {
        val cmp = f.compareTo(other.f)
        // Prefer deeper g (smaller remaining h) on ties to plunge straight toward the goal
        return if (cmp != 0) cmp else other.g.compareTo(g)
    }
}

fun solveRegionBroadcast(region: List<String>): Int {
    val grid = buildGridNoFilter(region)
    val starts = grid.entries.filter { it.value == '@' }.map { it.key }

    // Extract chambers and deduplicate any with identical normalized wall/start/goal layouts
    val chambers = starts
        .map { extractChamber(it, grid) }
        .distinctBy { it.signature }

    val m = chambers.size
    if (m == 1) return chambers[0].distToGoal[chambers[0].startId]

    // Pack all robot cell IDs into a single Long key
    val shifts = IntArray(m)
    val masks = LongArray(m)
    var totalBits = 0
    for (i in 0 until m) {
        val bits = (32 - (chambers[i].cellCount - 1).countLeadingZeroBits()).coerceAtLeast(1)
        shifts[i] = totalBits
        masks[i] = (1L shl bits) - 1L
        totalBits += bits
    }
    require(totalBits <= 63) { "State requires $totalBits bits (> 63)" }

    var startState = 0L
    var goalState = 0L
    for (i in 0 until m) {
        startState = startState or (chambers[i].startId.toLong() shl shifts[i])
        goalState = goalState or (chambers[i].goalId.toLong() shl shifts[i])
    }

    // Build exact pairwise broadcast pattern database when 3+ compact chambers are present
    val maxCells = chambers.maxOf { it.cellCount }
    val pairDists: Array<Array<IntArray?>>? = if (m >= 3 && maxCells <= 150) {
        Array(m) { i ->
            Array(m) { j ->
                if (j > i) buildPairDistances(chambers[i], chambers[j]) else null
            }
        }
    } else {
        null
    }

    val positions = IntArray(m)
    fun heuristic(state: Long): Int {
        var maxDist = 0
        var maxN = 0
        var maxS = 0
        var maxE = 0
        var maxW = 0

        for (i in 0 until m) {
            val cId = ((state ushr shifts[i]) and masks[i]).toInt()
            positions[i] = cId
            val ch = chambers[i]
            val d = ch.distToGoal[cId]
            if (d > maxDist) maxDist = d
            val base = cId * 4
            val n = ch.needDir[base]
            val s = ch.needDir[base + 1]
            val e = ch.needDir[base + 2]
            val w = ch.needDir[base + 3]
            if (n > maxN) maxN = n
            if (s > maxS) maxS = s
            if (e > maxE) maxE = e
            if (w > maxW) maxW = w
        }

        var h = max(maxDist, maxN + maxS + maxE + maxW)

        if (pairDists != null) {
            for (i in 0 until m) {
                val pi = positions[i]
                val row = pairDists[i]
                for (j in i + 1 until m) {
                    val pd = row[j]!![pi * chambers[j].cellCount + positions[j]]
                    if (pd > h) h = pd
                }
            }
        }
        return h
    }

    val bestG = HashMap<Long, Int>(4096)
    val open = PriorityQueue<AStarNode>()
    bestG[startState] = 0
    open.add(AStarNode(startState, 0, heuristic(startState)))

    while (open.isNotEmpty()) {
        val curr = open.poll()
        if (curr.state == goalState) return curr.g
        if (curr.g > bestG.getOrDefault(curr.state, Int.MAX_VALUE)) continue

        val nextG = curr.g + 1
        for (dir in 0 until 4) {
            var nextState = 0L
            for (i in 0 until m) {
                val cId = ((curr.state ushr shifts[i]) and masks[i]).toInt()
                val nextId = chambers[i].nextCell[cId * 4 + dir]
                nextState = nextState or (nextId.toLong() shl shifts[i])
            }
            if (nextState == curr.state) continue
            val prevG = bestG[nextState]
            if (prevG == null || nextG < prevG) {
                bestG[nextState] = nextG
                open.add(AStarNode(nextState, nextG, nextG + heuristic(nextState)))
            }
        }
    }

    error("Unsolvable broadcast region")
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

//    sections.map { section -> solveRegionBroadcast(section) }

    sections
        .map { region -> async { solveRegionBroadcast(region).toLong() } }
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

    check("Part 1: Region 1 (3 robots)", 28L, part1(region1.lines()))
    check("Part 1: Region 2 (4 robots)", 36L, part1(region2.lines()))
    check("Part 1: Region 3 (3 robots)", 48L, part1(region3.lines()))

    val allRegions = listOf(region1, region2, region3).joinToString("\n\n")
    // 28 * 36 * 48 = 48384
    check("Part 1: Combined product", 48384L, part1(allRegions.lines()))

    // Part 2 broadcast mode examples:
    // Region 1: 21 (e.g. RRRRDLLLLDDDDRRUURRDD)
    // Region 2: 16 (e.g. DDRRRRDDLLDRDRRR)
    // Region 3: 34 (e.g. RRRLDLLDDDDRRDDRRRRUULLLUURRRRDDDD)
    check("Part 2: Region 1 (broadcast, 3 robots)", 21L, part2(region1.lines()))
    check("Part 2: Region 2 (broadcast, 4 robots)", 16L, part2(region2.lines()))
    check("Part 2: Region 3 (broadcast, 3 robots)", 34L, part2(region3.lines()))

    // 21 * 16 * 34 = 11424
    check("Part 2: Combined product", 11424L, part2(allRegions.lines()))
}
