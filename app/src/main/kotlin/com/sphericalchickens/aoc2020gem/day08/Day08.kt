package com.sphericalchickens.aoc2020gem.day08

import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.readInputLines
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2020, Day 8: Handheld Halting (Gemini Solution)
 *
 * Simulates a tiny handheld console VM (`acc`, `jmp`, `nop`):
 * - **Part 1:** Detect the infinite loop and report the accumulator immediately before any
 *   instruction executes a second time.
 * - **Part 2:** Repair the single corrupted `jmp`/`nop` instruction so execution terminates
 *   cleanly past the last instruction, and return the final accumulator.
 */
fun main() {
    // --- Verification ---
    println("🧪 Running tests...")
    runTests()
    println("✅ Tests passed!")

    // --- Setup ---
    val puzzleInput = readInputLines("aoc2020/day08_input.txt")
    println("\n--- Advent of Code 2020, Day 8: Handheld Halting (Gemini Solution) ---")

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

private enum class Opcode { ACC, JMP, NOP }

private data class Instruction(val opcode: Opcode, val argument: Int)

private sealed interface ExecutionOutcome {
    val accumulator: Int

    data class InfiniteLoop(
        override val accumulator: Int,
        val visitedIndices: BooleanArray,
    ) : ExecutionOutcome

    data class Terminated(override val accumulator: Int) : ExecutionOutcome
}

/**
 * Returns the accumulator value immediately before the unmodified boot code repeats an instruction.
 */
fun part1(input: List<String>): Int {
    val program = parseProgram(input)
    return when (val outcome = execute(program)) {
        is ExecutionOutcome.InfiniteLoop -> outcome.accumulator
        is ExecutionOutcome.Terminated -> error("Expected infinite loop in Part 1, but program terminated")
    }
}

/**
 * Repairs the single corrupted `jmp` or `nop` instruction and returns the terminating accumulator.
 *
 * Only instructions actually reached during the baseline execution can change the program's control
 * flow if flipped, so we restrict candidate mutations to visited `JMP`/`NOP` indices—and pass
 * `swapIndex` directly to [execute] instead of copying the instruction list on every trial.
 */
fun part2(input: List<String>): Int {
    val program = parseProgram(input)
    val baseline = execute(program)
    if (baseline is ExecutionOutcome.Terminated) return baseline.accumulator

    val visitedInBaseline = (baseline as ExecutionOutcome.InfiniteLoop).visitedIndices
    for (index in program.indices) {
        if (!visitedInBaseline[index] || program[index].opcode == Opcode.ACC) continue
        val outcome = execute(program, swapIndex = index)
        if (outcome is ExecutionOutcome.Terminated) {
            return outcome.accumulator
        }
    }

    error("No single jmp/nop flip caused the program to terminate")
}

/**
 * Executes [program], optionally flipping `JMP` <-> `NOP` at [swapIndex].
 */
private fun execute(program: List<Instruction>, swapIndex: Int = -1): ExecutionOutcome {
    val visited = BooleanArray(program.size)
    var ip = 0
    var accumulator = 0

    while (ip in program.indices) {
        if (visited[ip]) {
            return ExecutionOutcome.InfiniteLoop(accumulator, visited)
        }
        visited[ip] = true

        val instruction = program[ip]
        val effectiveOpcode = if (ip == swapIndex) {
            when (instruction.opcode) {
                Opcode.JMP -> Opcode.NOP
                Opcode.NOP -> Opcode.JMP
                Opcode.ACC -> Opcode.ACC
            }
        } else {
            instruction.opcode
        }

        when (effectiveOpcode) {
            Opcode.ACC -> {
                accumulator += instruction.argument
                ip++
            }
            Opcode.JMP -> ip += instruction.argument
            Opcode.NOP -> ip++
        }
    }

    return ExecutionOutcome.Terminated(accumulator)
}

private fun parseProgram(input: List<String>): List<Instruction> =
    input.map { line ->
        val parts = line.trim().split(' ')
        require(parts.size == 2) { "Malformed instruction: '$line'" }
        val opcode = when (parts[0]) {
            "acc" -> Opcode.ACC
            "jmp" -> Opcode.JMP
            "nop" -> Opcode.NOP
            else -> error("Unknown opcode '${parts[0]}' in '$line'")
        }
        Instruction(opcode = opcode, argument = parts[1].toInt())
    }

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Validates loop detection and single-instruction repair against the problem statement example.
 */
private fun runTests() {
    val exampleProgram = """
        nop +0
        acc +1
        jmp +4
        acc +3
        jmp -3
        acc -99
        acc +1
        jmp -4
        acc +6
    """.trimIndent().lines()

    check("Part 1: accumulator before loop", 5, part1(exampleProgram))
    check("Part 2: accumulator after repair", 8, part2(exampleProgram))
}
