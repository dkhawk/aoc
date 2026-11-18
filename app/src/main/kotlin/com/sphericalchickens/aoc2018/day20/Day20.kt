package com.sphericalchickens.aoc2018.day20

import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.println
import com.sphericalchickens.utils.readInputText
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2018, Day 20: A Regular Map
 *
 * Placeholder template for Day 20.
 */
fun main() {
    // --- Verification ---
    println("🧪 Running tests...")
    runTests()
    println("✅ Tests passed!")

    // --- Setup ---
    val puzzleInput = readInputText("aoc2018/day20_input.txt")
    println("\n--- Advent of Code 2018, Day 20: A Regular Map ---")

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

fun part1(input: String): Int {
    return 0

    val r = input.trim().drop(1).dropLast(1)
    val m = r.toMap()

    println("Part 1 m done!")

    return bfs(m)
}

fun part2(input: String): Int {
    // TODO: Implement Part 2
    return 0
}

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Executes checks to validate the core logic against known test cases.
 */
private fun runTests() {
//    run {
//        val testInput = """^WNE$"""
//        val r = testInput.trim().drop(1).dropLast(1)
//        val g = toRegexGraph(r)
//        printGraph(g)
//        val m = convertToMap(g)
//        printMap(m)
//    }

//    run {
//        val testInput = "^N(E|W)S$"
//        val r = testInput.trim().drop(1).dropLast(1)
//        val g = toRegexGraph(r)
//        printGraph(g)
//        val m = convertToMap(g)
//        printMap(m)
//    }

//    run {
//        val testInput = "^NSW(SEW(WW|EE)WES)EEE"
//        val r = testInput.trim().drop(1).dropLast(1)
//        val g = toRegexGraph(r)
//        printGraph(g)
//        val m = convertToMap(g)
//        printMap(m)
//    }

    run {
//        val testInput = "^ENWWW(NEEE|SSE)$"
//        val testInput = "^ENWWW(NEEE|SSE(EE|N))$"
//        val testInput = "^W(N|S(E|N))$"
        val testInput = "^W(N|S(E))$"
        val r = testInput.trim().drop(1).dropLast(1)

        val g = toRegexGraph(r)
        printGraph(g)
        val m = convertToMap(g)
        printMap(m)
    }

    return

    run {
        val testInput = """^ENWWW(NEEE|SSE(EE|N))$"""
//        val testInput = """^NEEE|SSE(EE|N)$"""

        /*
        ###########
        #.|.#.|.#.#
        #-###-#-#-#
        #.|.|.#.#.#
        #-#####-#-#
        #.#.#X|.#.#
        #-#-#####-#
        #.#.|.|.|.#
        #-###-###-#
        #.|.|.#.|.#
        ###########
         */

        val r = testInput.trim().drop(1).dropLast(1)

        val g = toRegexGraph(r)
        printGraph(g)
        val m = convertToMap(g)
        printMap(m)

//        val g = toRegexGraph(r)
//        printGraph(g)
//        val m = convertToMap(g)
//        printMap(m)
//        printGraph(g)

//        val m = createMap(r, 0)
//
//        printMap(m)
//
//        val cost = bfs(m)
//        check("cost $testInput", cost == 3)

//        val m = r.toMap()
//
//        val cost = bfs(m)
//        check("cost $testInput", cost == 10)

//        val newCost = expandBfs(r)
//        check("newCost $testInput", newCost == 10)
    }

    return

    run {
        val testInput = """^ENNWSWW(NEWS|)SSSEEN(WNSE|)EE(SWEN|)NNN$"""
        val r = testInput.trim().drop(1).dropLast(1)
        val m = r.toMap()

        val cost = bfs(m)
        check("cost $testInput", cost == 18)
    }

    run {
        val testInput = """^ESSWWN(E|NNENN(EESS(WNSE|)SSS|WWWSSSSE(SW|NNNE)))$"""
        val r = testInput.trim().drop(1).dropLast(1)
        val m = r.toMap()

        val cost = bfs(m)
        check("cost $testInput", cost == 23)
    }

    run {
        val testInput = """^WSSEESWWWNW(S|NENNEEEENN(ESSSSW(NWSW|SSEN)|WSWWN(E|WWS(E|SS))))$"""
        val r = testInput.trim().drop(1).dropLast(1)
        val m = r.toMap()

        val cost = bfs(m)
        check("cost $testInput", cost == 31)
    }
}

fun printGraph(node: Node, indent: String = "") {
    var n: Node? = node

    while (n != null) {
        when (n) {
            is Leaf -> {
                print(indent)
                print(n)
                println()
            }
            is Group -> {
                val newIndent = "$indent  "
                n.branches.forEach { printGraph(it, newIndent) }
            }
        }
        n = n.next
    }
}

fun convertToMap(root: Node, next: Node? = null): Map<Vector, Char> {
    // converts from here to the end of the graph to a map centered around the origin
    return when (root) {
        is Leaf -> convertLeafToMap(root, next)
        is Group -> convertGroupToMap(root, next)
    }
}

fun convertGroupToMap(group: Group, next: Node? = null): Map<Vector, Char> {
    print("Converting group to Map: ")
    printGraph(group)

    val existingMap = group.existingMap
    if (existingMap != null) {
        return existingMap
    }

    val map = mutableMapOf<Vector, Char>()

    group.branches.forEach { branch ->
        val branchMap = convertToMap(branch, group.next)
        branchMap.forEach { (vector, ch) ->
            map[vector] = ch
        }

        println("Newly combined map:")
        printMap(map)
        println()
    }

    println("Group as map: $group")
    printMap(map)

    return map
}

fun convertLeafToMap(leaf: Leaf, next: Node? = null): Map<Vector, Char> {
    println("Converting Leaf to Map: $leaf")

    val existingMap = leaf.existingMap
    if (existingMap != null) {
        return existingMap
    }

    val map = mutableMapOf<Vector, Char>()
    var location = origin

    map[location] = '.'

    for (c in leaf.value) {
        val heading = headingMap.getValue(c)
        val door = location + heading
        val room = door + heading
        map[door] = if (c == 'N' || c == 'S') '-' else '|'
        map[room] = '.'
        location = room
    }

    println("Leaf as map: $leaf")
    printMap(map)

    (next ?: leaf.next)?.let { next ->
        val nextMap = convertToMap(next)

        println("nextMap")
        printMap(nextMap)

        nextMap.forEach { (vector, ch) ->
            val offsetLocation = location + vector
            map[offsetLocation] = ch
        }

        println("combined map")
        printMap(nextMap)
    }

    println()

    println("Leaf with next: $leaf")
    printMap(map)

    println()

    return map
}

sealed interface Node {
    var next: Node?
    var existingMap: MutableMap<Vector, Char>?
}

class Leaf(val value: String, override var next: Node? = null): Node {
    override var existingMap: MutableMap<Vector, Char>? = null

    override fun toString(): String {
        return "L: $value"
    }
}

class Group(val branches: List<Node>): Node {
    override var existingMap: MutableMap<Vector, Char>? = null
    override var next: Node? = null
}

fun toRegexGraph(r: String): Node {
    r.println()
    val sb = StringBuilder()
    val nodes = mutableListOf<Node>()

    var index = 0
    while (index < r.length) {
        val c = r[index]
        if (c == '(') {
            var endOfGroup = index
            var parenCount = 1
            // We know the input is valid!
            while (parenCount > 0) {
                endOfGroup++
                when (r[endOfGroup]) {
                    ')' -> parenCount--
                    '(' -> parenCount++
                }
            }

            val groupNode = toRegexGraph(r.substring(index + 1, endOfGroup))
            val rest = toRegexGraph(r.substring(endOfGroup + 1))

            var n = groupNode
            while (n.next != null) {
                n = n.next!!
            }

            n.next = rest

            if (nodes.isNotEmpty()) {
                nodes.last().next = Leaf(sb.toString(), groupNode)
                return nodes.first()
            } else {
                return Leaf(sb.toString(), groupNode)
            }
        }

        if (c == ')') {
            error("I am pretty sure we should never get here!")
        }

        if (c == '|') {
            nodes.add(Leaf(sb.toString()))
            sb.clear()
        }

        if (c in headingMap) {
            sb.append(c)
        }
        index++
    }

    return if (nodes.isNotEmpty()) {
        nodes.add(Leaf(sb.toString()))
        Group(nodes)
    } else {
        Leaf(sb.toString())
    }
}

fun parseGroup(substring: String): Group {
    TODO("Not yet implemented")
}

private val maps = mutableMapOf<Int, Map<Vector, Char>>()

fun createMap(regString: String, startIndex: Int): Map<Vector, Char> {
    // Do we have a map for this?
    if (startIndex in maps) {
        return maps.getValue(startIndex)
    }

    val map = mutableMapOf<Vector, Char>()

    // Each map should start at the origin
    var current = origin

    var index = startIndex
    while (index < regString.length) {
        val c = regString[index]

        if (c == '(') {
            val childMap = createMap(regString, index + 1)
        }



        val v = headingMap[c]
        if (v == null) {
            error("Sorry, you have not implemented $c, yet!")
        } else {
            // Add a door!
            val door = current + v
            val room = door + v
            map[room] = '.'
            map[door] = if (c == 'N' || c == 'S') '-' else '|'
            current = room
        }
        index++
    }

    return map
}

class RegTreeNode(val value: String) {
    val children = mutableListOf<RegTreeNode>()
}

private val origin = Vector(0, 0)

private fun expandBfs(input: String): Int {
    val queue = ArrayDeque<Pair<Vector, Int>>()
    val visited = mutableSetOf<Pair<Vector, Int>>()
    queue.add(origin to 0)
    val costMap = mutableMapOf(origin to 0)
    visited.add(origin to 0)

    val backStack = ArrayDeque<Pair<Vector, Int>>()

    while (queue.isNotEmpty()) {
        var (location, regIndex) = queue.removeFirst()
        visited.add(location to regIndex)

        var costToNext = costMap.getValue(location) + 1

        var nextChar: Char? = input[regIndex]
        var nextRegIndex = regIndex + 1

        when (nextChar) {
            '(' -> {
                // Remember our location in the backStack
                backStack.addLast(location to costToNext)
            }
            ')' -> {
                backStack.removeLast()
            }
            '|' -> {
                val (a, b) = backStack.last()
            }
        }

        if (nextChar == null) {
            break
        }

        // Where do we go from here?
        val heading = headingMap[nextChar]!!
        val nextRoom = location + heading

        // Have we been here before?
        if (nextRoom in costMap) {
            // We found a cheaper path.  That's fine!
            if (costToNext < costMap[nextRoom]!!) {
                costMap[nextRoom] = costToNext
            }
        } else {
            if (nextRegIndex <= input.lastIndex) {
                queue.add(nextRoom to nextRegIndex)
            }
            costMap[nextRoom] = costToNext
        }
    }

    return costMap.maxBy { it.value }.value
}

private fun bfs(map: Map<Vector, Char>): Int {
    // find the highest cost room

    val m2 = map.withDefault { '#' }
    //    val undiscoveredRooms = map.entries.filter { it.value == '.' }.map { it.key }.toMutableSet()
    val roomCosts = mutableMapOf<Vector, Int>()

    val queue = ArrayDeque<Vector>()
    queue.add(Vector(0, 0))
    val visitedDoors = mutableSetOf<Vector>()
    roomCosts[Vector(0, 0)] = 0

    while (queue.isNotEmpty()) {
        val current = queue.removeFirst()
        val costForNext = roomCosts.getValue(current) + 1

        headingMap.forEach { (_, heading) ->
            val door = current + heading
            if (m2.getValue(door).isDoor() && door !in visitedDoors) {
                visitedDoors.add(door)
                val room = current + (heading * 2)
                if (room !in roomCosts) {
                    roomCosts[room] = costForNext
                    queue.add(room)
                }
            }
        }
    }

    return roomCosts.maxBy { it.value }.value
}

private fun Char.isDoor() = (this == '-' || this == '|')

private fun printMap(map: Map<Vector, Char>) {
    val m2 = map.withDefault { '#' }
    val maxX = map.entries.maxBy { it.key.x }.key.x + 1
    val maxY = map.entries.maxBy { it.key.y }.key.y + 1

    val minX = map.entries.minBy { it.key.x }.key.x - 1
    val minY = map.entries.minBy { it.key.y }.key.y - 1

    val sb = StringBuilder()
    for (y in minY..maxY) {
        for (x in minX..maxX) {
            val l = Vector(x, y)
            if (l == origin) {
                sb.append('+')
            } else {
                sb.append(m2.getValue(Vector(x, y)))
            }
        }
        sb.append('\n')
    }
    println(sb.toString())
}

data class Vector(val x: Int, val y: Int) {
    operator fun plus(v: Vector) = Vector(x + v.x, y + v.y)
    operator fun minus(v: Vector) = Vector(x - v.x, y - v.y)
    operator fun times(scaler: Int) = Vector(x * scaler, y * scaler)
}

val headingMap = mapOf(
    'N' to Vector(0, -1),
    'S' to Vector(0, 1),
    'E' to Vector(1, 0),
    'W' to Vector(-1, 0),
)

private fun String.toMap(location : Vector = Vector(0, 0)): Map<Vector, Char> {
    val map = mutableMapOf<Vector, Char>()

    var current = location

    map[current] = '.'

    var index = 0
    while (index < length) {
        if (this[index] == '(') {
            // Split by '|'?
            // first, we need to find the end of this set
            var pCount = 1
            var index2 = index

            // Should guard against running past the end of the array, but...
            val bounds = mutableListOf(index + 1)

            while (pCount != 0) {
                index2++
                val c = this[index2]
                if (c == ')') pCount--
                if (c == '(') pCount++
                if (c == '|' && pCount == 1) {
                    bounds.add(index2)
                }
            }

            bounds.add(index2)

            val beginnings = bounds.windowed(2, 1).map {
                this.substring(it[0], it[1]).trim('|')
            }

//            beginnings.joinToString(separator = ", ", prefix = "[", postfix = "]").println()
            val rest = this.substring(index2 + 1)

            val submaps = beginnings.map {
                (it + rest).toMap(current)
            }

            submaps.forEach { submap ->
                map += submap
            }

            break
        } else {
            val v = headingMap[this[index]]
            if (v == null) {
                error("Sorry, you have not this[index], yet!")
            } else {
                // Add a door!
                val door = current + v
                val room = door + v
                map[room] = '.'
                map[door] = if (this[index] == 'N' || this[index] == 'S') '-' else '|'
                current = room
            }
            index++
        }
    }

    return map
}
