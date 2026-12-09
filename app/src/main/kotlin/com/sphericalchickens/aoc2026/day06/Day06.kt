package com.sphericalchickens.aoc2026.day06

import com.sphericalchickens.utils.Vector
import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.pairwiseCombinations
import com.sphericalchickens.utils.println
import com.sphericalchickens.utils.readInputLines
import java.util.PriorityQueue
import kotlin.math.abs
import kotlin.math.sqrt
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2026, Day 6: Obscured Airfield
 *
 * Placeholder template for Day 6.
 */
fun main() {
    // --- Verification ---
//    println("🧪 Running tests...")
//    runTests()
//    println("✅ Tests passed!")

    // --- Setup ---
    val puzzleInput = readInputLines("aoc2026/day06_input.txt")
    println("\n--- Advent of Code 2026, Day 6: Obscured Airfield ---")

    // --- Part 1 ---
    val (part1Result, part1Duration) = measureTimedValue {
//        part1(puzzleInput)
    }
    println("🎁 Part 1: $part1Result")
    println("Part 1 runtime: ${formatDuration(part1Duration)}")

    listOf(1610, 910, 745, 452).forEach {
        part2(puzzleInput, puzzleFixedCoords, it)
    }

    // --- Part 2 ---
    val (part2Result, part2Duration) = measureTimedValue {
        part2(puzzleInput, puzzleFixedCoords, 2026)
    }
    println("🎀 Part 2: $part2Result (${part2Result.x},${part2Result.y})")
    println("Part 2 runtime: ${formatDuration(part2Duration)}")
}

// ---------------------------------------------------------------------------------------------
// Core Logic
// ---------------------------------------------------------------------------------------------

fun part1(input: List<String>): Int {
    // Creates the fully connected node map
    val connectionsMap = createConnectionsMap(input)

    val widthD = sqrt(connectionsMap.size.toDouble())
    val width = widthD.toInt()

    require(abs(width - widthD) < 0.00000001)

    require((width % 2) == 1)

    // Find the corners
    val corners = connectionsMap.filter { it.value.size == 2 }.map { it.key }

    // The Manhattan distance to the center is just the width
    val correctDistanceNodes = corners.map { corner ->
        findNodeManhattanDistanceAway(corner, width - 1, connectionsMap)
    }

    val intersection = correctDistanceNodes.pairwiseCombinations().first { (a, b) ->
        val intersection = a.intersect(b)
        intersection.size == 1
    }

    val (a, b) = intersection

    return a.intersect(b).first()
}

private fun createConnectionsMap(input: List<String>): MutableMap<Int, MutableSet<Int>> {
    val connectionsMap = mutableMapOf<Int, MutableSet<Int>>()

    input.forEach { line ->
        val (nodeString, others) = line.split("-")
        val nodes = others.split(",").map { it.trim().toInt() }
        val key = nodeString.trim().toInt()

        connectionsMap.getOrPut(key) { mutableSetOf() }.addAll(nodes)
        nodes.forEach { node ->
            connectionsMap.getOrPut(node) { mutableSetOf() }.add(key)
        }
    }
    return connectionsMap
}

data class PointCost(val id: Int, val cost: Int) : Comparable<PointCost> {
    override fun compareTo(other: PointCost): Int {
        return cost.compareTo(other.cost)
    }
}

fun findNodeManhattanDistanceAway(
    start: Int,
    targetDistance: Int,
    connectionsMap: MutableMap<Int, MutableSet<Int>>
): Set<Int> {
    val queue = PriorityQueue<PointCost>()
    queue.add(PointCost(start, 0))

    val visited = mutableSetOf<Int>()
    visited.add(start)

    val result = mutableSetOf<Int>()

    while (queue.isNotEmpty()) {
        val current = queue.poll()

        val node = current.id
        val nextCost = current.cost + 1

        connectionsMap[node]?.forEach { neighbor ->
            if (neighbor !in visited) {
                visited.add(neighbor)

                if (nextCost < targetDistance) {
                    queue.add(PointCost(neighbor, nextCost))
                }

                if (nextCost == targetDistance) {
                    result.add(neighbor)
                }
            }
        }
    }

    return result
}

fun findManhattanDistanceToNode(
    start: Int,
    target: Int,
    connectionsMap: MutableMap<Int, MutableSet<Int>>
) : Int {
    val queue = PriorityQueue<PointCost>()
    queue.add(PointCost(start, 0))

    val visited = mutableSetOf<Int>()
    visited.add(start)

    while (queue.isNotEmpty()) {
        val current = queue.poll()

        val node = current.id
        val nextCost = current.cost + 1

        connectionsMap[node]?.forEach { neighbor ->
            if (neighbor == target) {
                return nextCost
            }

            if (neighbor !in visited) {
                visited.add(neighbor)
                queue.add(PointCost(neighbor, nextCost))
            }
        }
    }

    error("finish me")
}

val testFixedCoords = listOf(
    1 to Vector(11, 20),
    2 to Vector(10, 22),
    3 to Vector(12, 20),
).toMap()

val puzzleFixedCoords = listOf(
    1 to Vector(47, 30),
    2 to Vector(29, 59),
    3 to Vector(56, 35),
).toMap()

fun part2(input: List<String>, fixedCoords: Map<Int, Vector>, target: Int): Vector {
    // Creates the fully connected node map
    val connectionsMap = createConnectionsMap(input)

//    connectionsMap[target].println()

    val distancesToSeven = fixedCoords.map { (start, startLocation) ->
        val targetDistance = findManhattanDistanceToNode(
            start,
            target,
            connectionsMap
        )

        println("191: $start $startLocation -> $targetDistance")

        buildSet {
            for (dx in (-targetDistance)..targetDistance) {
                val dy = targetDistance - abs(dx)
                add(startLocation + Vector(dx, dy))
                add(startLocation + Vector(dx, -dy))
            }
        }
    }

    distancesToSeven.forEach { distances ->
        println(distances.size)
    }

//    val x = distancesToSeven[0].intersect(distancesToSeven[1]).intersect(distancesToSeven[2])
//
//    println("xxxxxxxx")
//    x.println()
//    println("^^^^^^^")

    val answer = distancesToSeven.reduce { acc, vector ->
        acc.intersect(vector)
    }.also { it.println() }

//    check(answer.size == 1)

    return answer.first()
}

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Executes checks to validate the core logic against known test cases.
 */
private fun runTests() {
    val testInput = """
        7-8
        6-9,8
        1-4,6
        5-7,6,2
        9-2,4
        3-1
        8-3
    """.trimIndent().lines()

    // Part 1 example: middle light ID in the unfolded 3x3 grid = 6
//    check("Part 1 Example", 6, part1(testInput))

    // TODO: Add Part 2 example check once Part 2 is unlocked
    check("Part 2 Example", Vector(12, 22), part2(testInput, testFixedCoords, 7))
}

class BiMap<K, V> {
    val forward = mutableMapOf<K, V>()
    val backward = mutableMapOf<V, K>()

    val inverse: Map<V, K> get() = backward
    val size: Int get() = forward.size

    operator fun get(key: K): V? = forward[key]
    fun getKey(value: V): K? = backward[value]

    // Throws an exception if the value already exists under a different key
    fun put(key: K, value: V) {
        require(value !in backward || backward[value] == key) {
            "Value '$value' is already mapped to key '${backward[value]}'"
        }
        forward[key]?.let { oldVal -> backward.remove(oldVal) }
        forward[key] = value
        backward[value] = key
    }

    // Overwrites any existing key or value collisions
    fun forcePut(key: K, value: V) {
        forward.remove(key)?.let { oldVal -> backward.remove(oldVal) }
        backward.remove(value)?.let { oldKey -> forward.remove(oldKey) }
        forward[key] = value
        backward[value] = key
    }

    fun removeByKey(key: K): V? = forward.remove(key)?.also { backward.remove(it) }
    fun removeByValue(value: V): K? = backward.remove(value)?.also { forward.remove(it) }
    fun forwardKeys(): Set<K> {
        return forward.keys
    }

    fun backwardKeys(): MutableSet<V> {
        return backward.keys
    }
}

/*
    // These are the "solved" locations
    val grid = BiMap<Int, Vector>()

    // These are the next work units
    val queue = mutableListOf<Int>()

    // Pick a random corner to place at the origin
    // We pick a corner because we cannot mess up the relative connectedness of the neighbors.
    val start = connectionsMap.keys.first { connectionsMap[it]!!.size == 2 }
    grid.put(start, Vector())

    // A little more bootstrapping
    // We know that these are going to be 90° apart.  The orientation should not matter.
    val locationGen = listOf(Vector(0, 1), Vector(1, 0)).iterator()
    connectionsMap[start]!!.forEach { node ->
        val location = locationGen.next()
        grid.put(node, location)
        connectionsMap[node]!!.filter { it !in grid.forward }.forEach {
            if (it !in queue) queue.add(it)
        }
    }

    val visited = mutableSetOf<Int>()
    visited.add(start)

    while (queue.isNotEmpty()) {
        val node = queue.removeFirst()
        visited.add(node)
        val neighbours = connectionsMap[node]!!

        // If two neighbors are in the grid, we should be able to determine our location
        val locatedNeighbors = neighbours.mapNotNull {
            val v = grid[it]
            if (v != null) {
                it to v
            } else {
                null
            }
        }

        if (locatedNeighbors.size >= 2) {
            val collinearPair = locatedNeighbors.pairwiseCombinations().firstNotNullOfOrNull { (a, b) ->
                if (a.second.x == b.second.x || a.second.y == b.second.y) {
                    a to b
                } else {
                    null
                }
            }

            if (collinearPair != null) {
                val (n1, n2) = collinearPair
                val v = Vector((n1.second.x + n2.second.x) / 2, (n1.second.y + n2.second.y) / 2)
                grid.put(node, v)
            } else {
                val (n1, n2) = locatedNeighbors
                val v = Vector((n1.second.x + n2.second.x) / 2, (n1.second.y + n2.second.y) / 2)
                val v2 = v + Vector(1, 1)

                check("One of these should not be in the grid", v !in grid.backwardKeys() || v2 !in grid.backwardKeys())

                if (v !in grid.backwardKeys()) {
                    grid.put(node, v)
                } else if (v2 !in grid.backwardKeys()) {
                    grid.put(node, v2)
                } else {
                    error("Maybe I don't know what I am doing!")
                }
            }

            neighbours.forEach { neighbor ->
                if (neighbor !in grid.forwardKeys() && neighbor !in queue) {
                    queue.add(neighbor)
                }
            }
        } else {
            // Let's just put this one back for now
            // queue.addLast(node)
            // Need more thinking here...
            // If any of our neighers are in the queue, then we are one step removed
        }
    }

    val g = grid.backward.map { (k, v) -> k to v.toAlpha() }.toMap()
    g.printGrid()

    val bounds = g.getBounds()

    val center = (bounds.min + bounds.max) / 2

    return grid.getKey(center)!!
 */