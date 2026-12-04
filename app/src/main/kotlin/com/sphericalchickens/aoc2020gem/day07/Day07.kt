package com.sphericalchickens.aoc2020gem.day07

import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.readInputLines
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2020, Day 7: Handy Haversacks (Gemini Solution)
 *
 * Models luggage containment rules as a directed weighted DAG:
 * - **Part 1:** Count all distinct outer bag colors that can eventually contain a `shiny gold` bag.
 * - **Part 2:** Count the total number of individual bags required inside a single `shiny gold` bag.
 */
fun main() {
    // --- Verification ---
    println("🧪 Running tests...")
    runTests()
    println("✅ Tests passed!")

    // --- Setup ---
    val puzzleInput = readInputLines("aoc2020/day07_input.txt")
    println("\n--- Advent of Code 2020, Day 7: Handy Haversacks (Gemini Solution) ---")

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

private const val TARGET_BAG = "shiny gold"
private val CHILD_RULE_REGEX = Regex("""(\d+)\s+([a-z]+\s+[a-z]+)\s+bag""")

/**
 * A weighted edge indicating that a parent bag must directly contain [count] bags of [color].
 */
private data class BagRequirement(val color: String, val count: Int)

/**
 * Counts how many distinct outer bag colors can eventually hold at least one [TARGET_BAG].
 *
 * Inverting the containment graph (`child -> parents`) lets a single BFS from [TARGET_BAG]
 * discover all valid enclosing colors in `O(V + E)` time without repeatedly traversing subtrees.
 */
fun part1(input: List<String>): Int {
    val rules = parseRules(input)
    val parentsByChild = mutableMapOf<String, MutableList<String>>()
    for ((parent, children) in rules) {
        for (child in children) {
            parentsByChild.getOrPut(child.color) { mutableListOf() }.add(parent)
        }
    }

    val ancestors = HashSet<String>()
    val queue = ArrayDeque<String>()
    queue.add(TARGET_BAG)

    while (queue.isNotEmpty()) {
        val current = queue.removeFirst()
        for (parent in parentsByChild[current].orEmpty()) {
            if (ancestors.add(parent)) {
                queue.add(parent)
            }
        }
    }

    return ancestors.size
}

/**
 * Computes the total number of individual bags nested inside a single [TARGET_BAG].
 *
 * Memoizing each bag color's subtree total guarantees `O(V + E)` evaluation even when many
 * rule paths converge on the same inner bag colors.
 */
fun part2(input: List<String>): Long {
    val rules = parseRules(input)
    val memo = HashMap<String, Long>(rules.size)

    fun countNestedBags(color: String): Long = memo.getOrPut(color) {
        rules[color].orEmpty().sumOf { child ->
            // Each direct child bag contributes itself (1) plus all bags nested inside it.
            child.count * (1L + countNestedBags(child.color))
        }
    }

    return countNestedBags(TARGET_BAG)
}

private fun parseRules(input: List<String>): Map<String, List<BagRequirement>> =
    input.associate { line ->
        val (outerColor, contentsPart) = line.split(" bags contain ", limit = 2)
        val requirements = if (contentsPart.startsWith("no other")) {
            emptyList()
        } else {
            CHILD_RULE_REGEX.findAll(contentsPart)
                .map { match ->
                    val (count, color) = match.destructured
                    BagRequirement(color = color, count = count.toInt())
                }
                .toList()
        }
        outerColor to requirements
    }

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Validates ancestor reachability and nested bag totals against both official examples.
 */
private fun runTests() {
    val example1 = """
        light red bags contain 1 bright white bag, 2 muted yellow bags.
        dark orange bags contain 3 bright white bags, 4 muted yellow bags.
        bright white bags contain 1 shiny gold bag.
        muted yellow bags contain 2 shiny gold bags, 9 faded blue bags.
        shiny gold bags contain 1 dark olive bag, 2 vibrant plum bags.
        dark olive bags contain 3 faded blue bags, 4 dotted black bags.
        vibrant plum bags contain 5 faded blue bags, 6 dotted black bags.
        faded blue bags contain no other bags.
        dotted black bags contain no other bags.
    """.trimIndent().lines()

    val example2 = """
        shiny gold bags contain 2 dark red bags.
        dark red bags contain 2 dark orange bags.
        dark orange bags contain 2 dark yellow bags.
        dark yellow bags contain 2 dark green bags.
        dark green bags contain 2 dark blue bags.
        dark blue bags contain 2 dark violet bags.
        dark violet bags contain no other bags.
    """.trimIndent().lines()

    check("Part 1: example 1 enclosing colors", 4, part1(example1))
    check("Part 2: example 1 nested bags", 32L, part2(example1))
    check("Part 2: example 2 deep nesting", 126L, part2(example2))
}
