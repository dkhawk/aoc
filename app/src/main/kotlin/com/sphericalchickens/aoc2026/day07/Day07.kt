package com.sphericalchickens.aoc2026.day07

import com.sphericalchickens.utils.Vector
import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.printAsLines
import com.sphericalchickens.utils.println
import com.sphericalchickens.utils.readInputLines
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2026, Day 7: Lava Flows
 *
 * Placeholder template for Day 7.
 */
fun main() {
    // --- Verification ---
//    println("🧪 Running tests...")
//    runTests()
//    println("✅ Tests passed!")
//
//    // --- Setup ---
    val puzzleInput = readInputLines("aoc2026/day07_input.txt")
    println("\n--- Advent of Code 2026, Day 7: Lava Flows ---")

//    // --- Part 1 ---
//    val (part1Result, part1Duration) = measureTimedValue {
//        part1(puzzleInput)
//    }
//    println("🎁 Part 1: $part1Result")
//    println("Part 1 runtime: ${formatDuration(part1Duration)}")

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

private const val part1Target = "SHOVEL"

fun part1(input: List<String>): String {
    val clues = input.map { parseClue(it) }.associateBy { it.label }

    val toResolve = ArrayDeque<String>()
    toResolve.addLast(part1Target)

    val knownLocations = mutableMapOf<String, Vector>()

    while (toResolve.isNotEmpty()) {
        val label = toResolve.removeLast()
        val clue = clues[label]!!

        when (clue) {
            is LocationClue -> {
                knownLocations[clue.label] = clue.location
            }
            is RelativeClue -> {
                if (knownLocations.containsKey(clue.other)) {
                    knownLocations[clue.label] = knownLocations[clue.other]!! + clue.delta
                } else {
                    toResolve.addLast(clue.label)
                    toResolve.addLast(clue.other)
                }
            }
            is BetweenClue -> {
                val other1 = clue.other1
                val other2 = clue.other2

                if (knownLocations.containsKey(other1) && knownLocations.containsKey(other2)) {
                    val location = (knownLocations[other1]!! + knownLocations[other2]!!) / 2
                    knownLocations[clue.label] = location
                } else {
                    toResolve.addLast(clue.label)
                    if (other1 !in knownLocations) {
                        toResolve.addLast(other1)
                    }
                    if (other2 !in knownLocations) {
                        toResolve.addLast(other2)
                    }
                }
            }

//            is ProjectionClue -> error("Projection clue not supported for part 1")
        }
    }

    val shovelLocation = knownLocations[part1Target]!!

    return "${shovelLocation.x},${shovelLocation.y}"
}

private const val part2Target = "X"

sealed class Dependency

data class LabelDependency(val label: String) : Dependency()

data class LocationDependency(val location: Vector) : Dependency()

fun part2(input: List<String>): String {
    val clues = input.map { parseClue(it) }.withIndex().associateBy({ it.index }, { it.value }).toMutableMap()

    val oneDep = clues.filter { (key, value) -> value.getDependencies().size == 1 }
    val twoDep = clues.filter { (key, value) -> value.getDependencies().size == 1 }
    val threeDep = clues.filter { (key, value) -> value.getDependencies().size == 1 }


    val cluesByLabel = mutableMapOf<String, MutableList<Int>>()
    val labelsByClues = mutableMapOf<Int, MutableList<Dependency>>()

    clues.forEach { (key, clue) ->
        clue.getDependencies().forEach { dep ->
            cluesByLabel.getOrPut(dep) { mutableListOf() }.add(key)
            labelsByClues.getOrPut(key) { mutableListOf() }.add(LabelDependency(dep))
        }
    }

//    println("-------")
//    cluesByLabel.entries.take(10).printAsLines()
//    println("=======")
//    labelsByClues.entries.take(10).printAsLines()
//    println("=======")

    val knownLocations = mutableMapOf<String, Vector>()

    val workQueue = ArrayDeque<Int>()

    // Let's simply fix up the Location clues
    clues.filter {
        it.value is LocationClue
    }.forEach { (key, value) ->
        val clue = value as LocationClue
        knownLocations[clue.label] = clue.location
        val cluesToReduce = cluesByLabel[clue.label]!!
        cluesToReduce.forEach { clueId ->
            val depList = labelsByClues[clueId]!!
            depList.remove(LabelDependency(clue.label))
            depList.add(LocationDependency(clue.location))
            if (depList.all { it is LocationDependency}) {
                workQueue.add(clueId)
            }
        }
    }

    println("work queue:")
    workQueue.printAsLines()
    println("+++++++++++")

    while ("X" !in knownLocations && workQueue.isNotEmpty()) {
        val next = workQueue.removeFirst()
        val clue = clues.remove(next)!!
        labelsByClues.remove(next)

        val newlySolved = clue.solve(clue.getDependencies().mapNotNull { dep ->
            knownLocations[dep]?.let { location ->
                dep to location
            }
        })

        TODO("not finished")
    }

    TODO("not finished")
//    val clues = input.flatMap {
//        parseClue(it).expandClue()
//    }.groupBy { it.label }
//
//    val unresolved = clues.keys.toMutableSet()
//
//
//    val toRemove
//
//    clues.forEach { (_, clues) ->
//        clues.firstOrNull { it is LocationClue }?.let { clue ->
//            knownLocations[clue.label] = (clue as LocationClue).location
//            unresolved.remove(clue.label)
//        }
//    }
//
//
//
//    return ""
//
//    val toResolve = ArrayDeque<String>()
//    toResolve.addLast(part2Target)
//
//
//    while (toResolve.isNotEmpty()) {
//        val label = toResolve.removeLast()
//        val clues = clues[label]!!
//
//        val clue = clues.first()
//
//        when (clue) {
//            is LocationClue -> {
//                knownLocations[clue.label] = clue.location
//            }
//            is RelativeClue -> {
//                if (knownLocations.containsKey(clue.other)) {
//                    knownLocations[clue.label] = knownLocations[clue.other]!! + clue.delta
//                } else {
//                    toResolve.addLast(clue.label)
//                    if (clue.other in toResolve) {
//                        error("Circular dependency for ${clue.label} to ${clue.other}")
//                    }
//                    toResolve.addLast(clue.other)
//                }
//            }
//            is BetweenClue -> {
//                val other1 = clue.other1
//                val other2 = clue.other2
//
//                if (knownLocations.containsKey(other1) && knownLocations.containsKey(other2)) {
//                    val location = (knownLocations[other1]!! + knownLocations[other2]!!) / 2
//                    knownLocations[clue.label] = location
//                } else {
//                    toResolve.addLast(clue.label)
//                    if (other1 !in knownLocations) {
//                        if (clue.other1 in toResolve) {
//                            error("Circular dependency for ${clue.label} to ${clue.other1}")
//                        }
//                        toResolve.addLast(other1)
//                    }
//                    if (other2 !in knownLocations) {
//                        if (clue.other2 in toResolve) {
//                            error("Circular dependency for ${clue.label} to ${clue.other2}")
//                        }
//                        toResolve.addLast(other2)
//                    }
//                }
//            }
//
//            is ProjectionClue -> {
//                val other1 = clue.other1
//                val other2 = clue.other2
//
//                if (knownLocations.containsKey(other1) && knownLocations.containsKey(other2)) {
//                    val l1 = knownLocations[other1]!!
//                    val l2 = knownLocations[other2]!!
//                    knownLocations[clue.label] = l2 + (l2 - l1)
//                } else {
//                    toResolve.addLast(clue.label)
//                    if (other1 !in knownLocations) {
//                        if (clue.other1 in toResolve) {
//                            error("Circular dependency for ${clue.label} to ${clue.other1}")
//                        }
//                        toResolve.addLast(other1)
//                    }
//                    if (other2 !in knownLocations) {
//                        if (clue.other2 in toResolve) {
//                            error("Circular dependency for ${clue.label} to ${clue.other2}")
//                        }
//                        toResolve.addLast(other2)
//                    }
//                }
//            }
//        }
//    }
//
//    val shovelLocation = knownLocations[part2Target]!!
//
//    return "${shovelLocation.x},${shovelLocation.y}"
}

/*
fun part2old(input: List<String>): String {
    val clues = input.flatMap {
        parseClue(it).expandClue()
    }.groupBy { it.label }

    val toResolve = ArrayDeque<String>()
    toResolve.addLast(part2Target)

    val knownLocations = mutableMapOf<String, Vector>()

    while (toResolve.isNotEmpty()) {
        val label = toResolve.removeLast()
        val clues = clues[label]!!

        val clue = clues.first()

        when (clue) {
            is LocationClue -> {
                knownLocations[clue.label] = clue.location
            }
            is RelativeClue -> {
                if (knownLocations.containsKey(clue.other)) {
                    knownLocations[clue.label] = knownLocations[clue.other]!! + clue.delta
                } else {
                    toResolve.addLast(clue.label)
                    if (clue.other in toResolve) {
                        error("Circular dependency for ${clue.label} to ${clue.other}")
                    }
                    toResolve.addLast(clue.other)
                }
            }
            is BetweenClue -> {
                val other1 = clue.other1
                val other2 = clue.other2

                if (knownLocations.containsKey(other1) && knownLocations.containsKey(other2)) {
                    val location = (knownLocations[other1]!! + knownLocations[other2]!!) / 2
                    knownLocations[clue.label] = location
                } else {
                    toResolve.addLast(clue.label)
                    if (other1 !in knownLocations) {
                        if (clue.other1 in toResolve) {
                            error("Circular dependency for ${clue.label} to ${clue.other1}")
                        }
                        toResolve.addLast(other1)
                    }
                    if (other2 !in knownLocations) {
                        if (clue.other2 in toResolve) {
                            error("Circular dependency for ${clue.label} to ${clue.other2}")
                        }
                        toResolve.addLast(other2)
                    }
                }
            }

            is ProjectionClue -> {
                val other1 = clue.other1
                val other2 = clue.other2

                if (knownLocations.containsKey(other1) && knownLocations.containsKey(other2)) {
                    val l1 = knownLocations[other1]!!
                    val l2 = knownLocations[other2]!!
                    knownLocations[clue.label] = l2 + (l2 - l1)
                } else {
                    toResolve.addLast(clue.label)
                    if (other1 !in knownLocations) {
                        if (clue.other1 in toResolve) {
                            error("Circular dependency for ${clue.label} to ${clue.other1}")
                        }
                        toResolve.addLast(other1)
                    }
                    if (other2 !in knownLocations) {
                        if (clue.other2 in toResolve) {
                            error("Circular dependency for ${clue.label} to ${clue.other2}")
                        }
                        toResolve.addLast(other2)
                    }
                }
            }
        }
    }

    val shovelLocation = knownLocations[part2Target]!!

    return "${shovelLocation.x},${shovelLocation.y}"
}
*/

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

sealed interface Clue {
    val label: String

//    fun expandClue(): List<Clue>
    fun getDependencies() : List<String>
    fun solve(map: List<Pair<String, Vector>>): Map<String, Vector>
}

data class LocationClue(override val label: String, val location: Vector) : Clue {
//    override fun expandClue(): List<Clue> {
//        return listOf(this)
//    }

    override fun getDependencies() : List<String> {
        return listOf(label)
    }

    override fun solve(map: List<Pair<String, Vector>>): Map<String, Vector> {
        TODO("Not yet implemented")
    }
}

data class RelativeClue(override val label: String, val delta: Vector, val other: String) : Clue {
//    override fun expandClue(): List<Clue> {
//        return listOf(this, RelativeClue(other, -delta, label))
//    }

    override fun getDependencies() : List<String> {
        return listOf(label, other)
    }

    override fun solve(map: List<Pair<String, Vector>>): Map<String, Vector> {
        TODO("Not yet implemented")
    }
}

data class BetweenClue(override val label: String, val other1: String, val other2: String) : Clue {
//    override fun expandClue(): List<Clue> {
//        val projection1 = ProjectionClue(other1, label, other2)
//        val projection2 = ProjectionClue(other2, label, other1)
//        return listOf(this, projection1, projection2)
//    }

    override fun getDependencies() : List<String> {
        return listOf(label, other1, other2)
    }

    override fun solve(map: List<Pair<String, Vector>>): Map<String, Vector> {
        val l = map.firstOrNull { it.first == label }
        val o1 = map.firstOrNull { it.first == other1 }
        val o2 = map.firstOrNull { it.first == other2 }

        return buildMap {
            if (listOf(l, o1, o2).count { it != null } >= 2) {
                if (o1 != null && o2 != null) {
                    put(label, (o1.second + o2.second) / 2)
                } else {
                    val o = (o1 ?: o2)!!
                    val delta = l!!.second - o.second
                    put(o.first, l.second + -delta)
                }
            }
        }
    }
}

//data class ProjectionClue(override val label: String, val other1: String, val other2: String) : Clue {
//    override fun expandClue(): List<Clue> {
//        return listOf(this)
//    }
//
//    override fun getDependencies(): List<String> {
//        return listOf(label, other1, other2)
//    }
//}

val locationRegex = Regex("""(?<label>\w+) is at (?<x>\d+),(?<y>\d+)""")
// B is +17,-161 from A
val relativeRegex = Regex("""(?<label>\w+) is (?<x>[+-]\d+),(?<y>[+-]\d+) from (?<other>\w+)""")
// SHOVEL is between F and C
val betweenRegex = Regex("""(?<label>\w+) is between (?<other1>\w+) and (?<other2>\w+)""")

fun parseClue(line: String): Clue {
    locationRegex.matchEntire(line)?.let { matchResult ->
        val label = matchResult.groups["label"]!!.value
        return LocationClue(
            matchResult.groups["label"]!!.value,
            Vector(
                matchResult.groups["x"]!!.value.toInt(),
                matchResult.groups["y"]!!.value.toInt(),
            )
        )
    }

    relativeRegex.matchEntire(line)?.let { matchResult ->
        val label = matchResult.groups["label"]!!.value
        return RelativeClue(
            matchResult.groups["label"]!!.value,
            Vector(
                matchResult.groups["x"]!!.value.toInt(),
                matchResult.groups["y"]!!.value.toInt(),
            ),
            matchResult.groups["other"]!!.value,
        )
    }

    betweenRegex.matchEntire(line)?.let { matchResult ->
        val label = matchResult.groups["label"]!!.value
        return BetweenClue(
            matchResult.groups["label"]!!.value,
            matchResult.groups["other1"]!!.value,
            matchResult.groups["other2"]!!.value,
        )
    }

    error("Part [[$line]] is not a valid clue")
}

/**
 * Executes checks to validate the core logic against the problem statement examples.
 */
private fun runTests() {
    val testInput = """
        A is at 10606,13707
        B is +17,-161 from A
        C is -91,+60 from D
        E is at 10379,13888
        G is +0,-0 from H
        SHOVEL is between F and C
        F is at 9960,13817
        D is between E and B
    """.trimIndent().lines()

    check(
        "Parse ${testInput[0]}",
        LocationClue("A", Vector(10606,13707)),
        parseClue(testInput[0])
    )

    check(
        "Parse ${testInput[1]}",
        RelativeClue("B", Vector(+17,-161), "A"),
        parseClue(testInput[1])
    )

    check(
        "Parse ${testInput[5]}",
        BetweenClue(part1Target, "F", "C"),
        parseClue(testInput[5])
    )

    // Part 1 example: SHOVEL coordinates = 10185,13797
    check("Part 1 Example", "10185,13797", part1(testInput))

    // TODO: Add Part 2 example check once Part 2 is unlocked
//    check("Part 2 Stub", "", part2(testInput))
}
