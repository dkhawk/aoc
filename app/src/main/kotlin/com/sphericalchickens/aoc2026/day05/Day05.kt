package com.sphericalchickens.aoc2026.day05

import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.readInputText
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2026, Day 5: Rhythmic Factory
 */
fun main() {
    // --- Verification ---
    println("🧪 Running tests...")
    runTests()
    println("✅ Tests passed!")

    // --- Setup ---
    val puzzleInput = readInputText("aoc2026/day05_input.txt").trim()
    println("\n--- Advent of Code 2026, Day 5: Rhythmic Factory ---")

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
    val buttons = parseButtons(input)

    val displays = mutableSetOf<Int>()

    for (button1 in buttons) {
        for (button2 in buttons) {
            for (button3 in buttons) {
                displays.add(
                    button3(button2(button1(0)))
                )
            }
        }
    }

    return displays.sum()
}

fun part2(input: String): Long {
    val buttons = parseButtons(input)

    val visited = mutableSetOf<Int>()
    val queue = mutableSetOf(0)

    while (queue.isNotEmpty()) {
        val display = queue.first()
        queue.remove(display)
        visited.add(display)

        buttons.forEach { button ->
            val d = button(display)

            if (d < 10000 && d !in visited && d !in queue) {
                queue.add(d)
            }
        }
    }

    return visited.sumOf { it.toLong() }
}

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Executes checks to validate the core logic against the problem statement examples.
 */
private fun runTests() {
    val testInput = "[9] [*9] [/2] [1->9] [oct] [bksp]"

    check("Button parser",
        expected = listOf(Digit(value=9), Multiply(value=9), Divide(value=2), Replace(from=1, to=9), Oct, Backspace),
        actual = parseButtons(testInput)
    )

    check("Oct", 173, Oct(123))
    check("Bksp", 23, Backspace(231))
    check("Bksp", 0, Backspace(7))

    // Part 1 example: sum of distinct reachable numbers in at most 3 presses = 4268
    check("Part 1 Example", 4268, part1(testInput))

    check("Part 2 Example", 35332647L, part2(testInput))
}

sealed class Button {
    abstract operator fun invoke(display: Int): Int
}

data class Digit(val value: Int) : Button() {
    // [A]: When pressed, appends A to the displayed value. (If the displayed value was 0, it is replaced
    // with A instead.) So, if the screen currently shows 0, pushing [3] once would change the value to 3,
    // and pushing it a second time would change the value to 33.
    override fun invoke(display: Int): Int = display * 10 + value
}

data class Multiply(val value: Int) : Button() {
    // [*A]: When pressed, multiplies the displayed value by A. If the screen currently shows 0,
    // pushing [*11] once would leave the value as 0; if the screen currently shows 123,
    // pushing [*11] would change the value to 1353.
    override fun invoke(display: Int): Int = display * value
}

data class Divide(val value: Int) : Button() {
    // [/A]: When pressed, divides the displayed value by A, rounded down. If the screen currently
    // shows 118, pushing [/7] would change the value to 16; pushing [/7] again would change the value to 2.
    override fun invoke(display: Int): Int = display / value
}

data class Replace(val from: Int, val to: Int) : Button() {
    // [A->B]: When pressed, replaces all instances of A in the displayed value with B. If the screen
    // currently shows 101, pushing [1->8] would change the value to 808. If the screen currently shows 0,
    // pushing [0->8] would change the value to 8.
    override fun invoke(display: Int): Int =
        display.toString().replace(from.toString(), to.toString()).toInt()
}

data object Oct : Button() {
    // [oct]: When pressed, replaces the displayed value with the digits of its octal representation. If the screen
    // currently shows 123, pushing [oct] would change the value to 173; pushing [oct] a second time would change
    // the value to 255.
    override fun invoke(display: Int): Int = display.toString(8).toInt()
}

data object Backspace : Button() {
    // [bksp]: When pressed, removes the rightmost digit of the displayed value. (If the displayed value only had
    // one digit, the value becomes 0 instead.) If the screen currently shows 26, pushing [bksp] would change the
    // value to 2; pushing [bksp] a second time would change the value to 0, and pushing [bksp] again would leave
    // the value as 0.
    override fun invoke(display: Int): Int = display / 10
}

fun parseButtons(input: String): List<Button> {
    return input.split(" ").map { parseButton(it) }
}

fun parseButton(input: String): Button {
    return when (input) {
        in digitButtonRe -> Digit(input[1].digitToInt())
        in multiplyButtonRe -> Multiply(input[2].digitToInt())
        in divideButtonRe -> Divide(input[2].digitToInt())
        in replaceButtonRe -> Replace(input[1].digitToInt(), input[4].digitToInt())
        in octButtonRe -> Oct
        in backspaceButtonRe -> Backspace
        else -> throw IllegalArgumentException("Invalid button input: |$input|")
    }
}

// Enables the `in` operator for Regex objects
operator fun Regex.contains(text: CharSequence): Boolean = this.containsMatchIn(text)

val digitButtonRe = Regex("""^\[\d]$""")
val multiplyButtonRe = Regex("""^\[\*\d]$""")
val divideButtonRe = Regex("""^\[/\d]$""")
val replaceButtonRe = Regex("""^\[\d->\d]$""")
val octButtonRe = Regex("""^\[oct]$""")
val backspaceButtonRe = Regex("""^\[bksp]$""")
