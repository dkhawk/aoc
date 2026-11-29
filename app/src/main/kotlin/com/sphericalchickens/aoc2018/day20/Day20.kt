package com.sphericalchickens.aoc2018.day20

import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.readInputText
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2018, Day 20: A Regular Map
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
    val m = regMap(input)

    val cost = bfs(m)

    return cost
}

fun part2(input: String): Int {
    val m = regMap(input)

    return expensiveRooms(m, threshold = 1000)
}

/**
 * Executes checks to validate the core logic against known test cases.
 */
private fun runTests() {
    run {
        val testInput = """^WNE$"""

        val expected = """
            #####
            #.|.#
            #-###
            #.|X#
            #####
        """.trimIndent().trim()

        val m = mapToString(regMap(testInput)).trim()
        check("map $testInput", expected == m)
    }

    run {
        val testInput = "^N(E|W)S$"

        val expected = """
            #######
            #.|.|.#
            #-#-#-#
            #.#X#.#
            #######
        """.trimIndent().trim()

        val m = mapToString(regMap(testInput)).trim()
        check("map $testInput", expected == m)
    }

    run {
        val testInput = "^ENWWW(NEEE|SSE(EE|N))$"

        val expected = """
            #########
            #.|.|.|.#
            #-#######
            #.|.|.|.#
            #-#####-#
            #.#.#X|.#
            #-#-#####
            #.|.|.|.#
            #########
        """.trimIndent().trim()

        val m = mapToString(regMap(testInput)).trim()
        check("map $testInput", expected == m)
    }

    run {
        val testInput = """^ENWWW(NEEE|SSE(EE|N))$"""

        val expected = """
            #########
            #.|.|.|.#
            #-#######
            #.|.|.|.#
            #-#####-#
            #.#.#X|.#
            #-#-#####
            #.|.|.|.#
            #########
        """.trimIndent().trim()

        val m = mapToString(regMap(testInput)).trim()
        check("map $testInput", expected == m)
    }

    run {
        val testInput = """^ENNWSWW(NEWS|)SSSEEN(WNSE|)EE(SWEN|)NNN$"""

        val expected = """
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
        """.trimIndent().trim()

        val m = mapToString(regMap(testInput)).trim()
        check("map $testInput", expected == m)
    }

    run {
        val testInput = """^ESSWWN(E|NNENN(EESS(WNSE|)SSS|WWWSSSSE(SW|NNNE)))$"""

        val m = regMap(testInput)

        val cost = bfs(m)
        check("cost $testInput", cost == 23)
    }

    run {
        val testInput = """^WSSEESWWWNW(S|NENNEEEENN(ESSSSW(NWSW|SSEN)|WSWWN(E|WWS(E|SS))))$"""

        val m = regMap(testInput)

        val cost = bfs(m)
        check("cost $testInput", cost == 31)
    }
}

data class Vector(val x: Int, val y: Int) {
    operator fun plus(v: Vector) = Vector(x + v.x, y + v.y)
    operator fun minus(v: Vector) = Vector(x - v.x, y - v.y)
    operator fun times(scaler: Int) = Vector(x * scaler, y * scaler)
}

private val origin = Vector(0, 0)

val headingMap = mapOf(
    'N' to Vector(0, -1),
    'S' to Vector(0, 1),
    'E' to Vector(1, 0),
    'W' to Vector(-1, 0),
)

val doorChar = mapOf(
    'N' to '-',
    'S' to '-',
    'E' to '|',
    'W' to '|',
)

data class Frame(
    val starts: Set<Vector>,
    val ends: MutableSet<Vector>
)

fun regMap(input: String): Map<Vector, Char> {
    val map = mutableMapOf(origin to '.')

    var current: Set<Vector> = setOf(origin)
    val stack = ArrayDeque<Frame>()

    /*
      Handle each character in a when (c):

  • '(': Push a new frame with starts = current and an empty ends. (current stays as-is so the first branch starts
  from there.)
  • '|': Add all of current into stack.last().ends, then reset current = stack.last().starts.
  • ')': Pop the top frame (stack.removeLast()), add all of current into its ends, and set current = frame.ends.
  • in headingMap: For every position in current, record the door and next room in map
  (the exact + heading / + heading * 2 logic you already wrote at
  app/src/main/kotlin/com/sphericalchickens/aoc2018/day20/Day20.kt:302-305), and replace current with the set of newly
  reached rooms.
  • '^', '$': Ignore (or keep stripping them with drop(1).dropLast(1)).

     */

    for (c in input) {
        when (c) {
            '(' -> {
                stack.add(Frame(current, mutableSetOf()))
            }
            '|' -> {
                stack.last().ends += current
                current = stack.last().starts
            }
            ')' -> {
                val e = stack.removeLast().also { it.ends += current }
                current = e.ends
            }
            in headingMap -> {
                val h = headingMap[c]!!
                val h2 = h * 2
                val dc = doorChar[c]!!
                current = current.map { l ->
                    map[l + h] = dc
                    (l + h2).also {
                        map[it] = '.'
                    }
                }.toSet()
            }
            '^', '$' -> {}
            else -> {
                println("Unexpected character (${c.code}) `$c`")
            }
        }
    }

    return map
}

private fun mapToString(map: Map<Vector, Char>): String {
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
                sb.append('X')
            } else {
                sb.append(m2.getValue(Vector(x, y)))
            }
        }
        sb.append('\n')
    }
    return sb.toString()
}

private fun bfs(map: Map<Vector, Char>): Int {
    // find the highest cost room
    return bfsCosts(map).maxBy { it.value }.value
}

private fun expensiveRooms(map: Map<Vector, Char>, threshold: Int): Int {
    return bfsCosts(map).filter { it.value >= threshold }.count()
}

private fun bfsCosts(map: Map<Vector, Char>): MutableMap<Vector, Int> {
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

    return roomCosts
}

private fun Char.isDoor() = (this == '-' || this == '|')
