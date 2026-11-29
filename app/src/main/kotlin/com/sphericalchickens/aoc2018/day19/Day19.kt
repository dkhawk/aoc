package com.sphericalchickens.aoc2018.day19

import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.printAsLines
import com.sphericalchickens.utils.readInputLines
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2018, Day 19: Go With The Flow
 *
 * Placeholder template for Day 19.
 */
fun main() {
    // --- Verification ---
//    println("🧪 Running tests...")
//    runTests()
//    println("✅ Tests passed!")
//
//    // --- Setup ---
    val puzzleInput = readInputLines("aoc2018/day19_input.txt")
    println("\n--- Advent of Code 2018, Day 19: Go With The Flow ---")
//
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

fun part1(input: List<String>): Int {
    val (ipDirective, program) = input.filter { it.isNotBlank() }.toProgram()

    val computer = Computer(ipDirective, program)
    computer.execute(trace = false)
    return computer.registers[0]
}

fun part2(input: List<String>): Int {
    val (ipDirective, program) = input.filter { it.isNotBlank() }.toProgram()

    val computer = Computer(ipDirective, program)
    computer.registers[0] = 1
    computer.execute(trace = true)
    return computer.registers[0]
}

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Executes checks to validate the core logic against known test cases.
 */
private fun runTests() {
    val testInput = """
        #ip 0
        seti 5 0 1
        seti 6 0 2
        addi 0 1 0
        addr 1 2 3
        setr 1 0 0
        seti 8 0 4
        seti 9 0 5
    """.trimIndent().lines().filter(String::isNotBlank)

    val (ipDirective, program) = testInput.toProgram()
    program.printAsLines()

    val computer = Computer(ipDirective, program)
    computer.execute(trace = false)
}

data class Instruction(val op: Operation, val a: Int, val b: Int, val c: Int)

private fun List<String>.toProgram(): Pair<IPDirective, List<Instruction>> {
    // this is dumb.  Only the first line is the #ip directive
    this.first()
    val ipReg = this.first().substringAfter(" ").trim().toInt()
    val directive = IPDirective(ipReg)

    val instructions = listOf(Instruction(Operation.NOOP, 0, 0, 0)) + this.drop(1).map { instruction ->
        val (op, a, b, c) = instruction.split(" ").map { it.trim() }
        val operation = Operation.valueOf(op.uppercase())
        Instruction(operation, a.toInt(), b.toInt(), c.toInt())
    }

    return directive to instructions
}

class Computer(ipDir: IPDirective, val program: List<Instruction>) {
    var registers = ArrayList<Int>(6)
    val ipPointerReg = ipDir.ipReg
    var pc = 0

    init {
        repeat(6) { registers.add(0) }
    }

    /*
    When the instruction pointer is bound to a register, its value is written to that register just before each
    instruction is executed, and the value of that register is written back to the instruction pointer immediately
    after each instruction finishes execution. Afterward, move to the next instruction by adding one to the instruction
     pointer, even if the value in the instruction pointer was just updated by an instruction. (Because of this,
     instructions must effectively set the instruction pointer to the instruction before the one they want executed
     next.)
     */

    fun execute(trace: Boolean = false) {
        var loops = 20000000
        var cycles = 0
        while (true) {
            val sb = StringBuilder()

            // ip=0 [0, 0, 0, 0, 0, 0] seti 5 0 1 [0, 5, 0, 0, 0, 0]
            if (cycles == 0) {
                sb.append("ip=$pc ")
                sb.append(registers.joinToString(", ", prefix = "[", postfix = "]"))
                sb.append(" ")
            }

            registers[ipPointerReg] = pc

            // Get the next instruction
            val instruction = program[pc + 1]

            if (cycles == 0) {
                sb.append(instruction.op.name)
                sb.append(" ${instruction.a} ${instruction.b} ${instruction.c} ")
            }

            val r = instruction.op.apply(instruction.a, instruction.b, instruction.c, registers)
            r.forEachIndexed { index, i -> registers[index] = i }

            pc = registers[ipPointerReg] + 1

            if (cycles == 0) {
                sb.append(registers.joinToString(", ", prefix = "[", postfix = "]"))
            }

            if (cycles == 0) {
                if (trace) println(sb.toString())
            }

            if (pc >= program.lastIndex) {
                break
            }

            cycles++
            if (cycles >= 100000) {
                cycles = 0
                loops--
                if (loops <= 0) {
                    break
                }
            }
        }
    }
}

class IPDirective(val ipReg: Int)

/**
 * The 16 operations supported by the Chronal CPU.
 *
 * Each entry defines only how its output value is computed from `(a, b, regs)`; register copy-on-write
 * semantics are handled uniformly in [apply].
 */
enum class Operation(private val compute: (a: Int, b: Int, regs: List<Int>) -> Int) {
    ADDR({ a, b, regs -> regs[a] + regs[b] }),
    ADDI({ a, b, regs -> regs[a] + b }),
    MULR({ a, b, regs -> regs[a] * regs[b] }),
    MULI({ a, b, regs -> regs[a] * b }),
    BANR({ a, b, regs -> regs[a] and regs[b] }),
    BANI({ a, b, regs -> regs[a] and b }),
    BORR({ a, b, regs -> regs[a] or regs[b] }),
    BORI({ a, b, regs -> regs[a] or b }),
    SETR({ a, _, regs -> regs[a] }),
    SETI({ a, _, _ -> a }),
    GTIR({ a, b, regs -> if (a > regs[b]) 1 else 0 }),
    GTRI({ a, b, regs -> if (regs[a] > b) 1 else 0 }),
    GTRR({ a, b, regs -> if (regs[a] > regs[b]) 1 else 0 }),
    EQIR({ a, b, regs -> if (a == regs[b]) 1 else 0 }),
    EQRI({ a, b, regs -> if (regs[a] == b) 1 else 0 }),
    EQRR({ a, b, regs -> if (regs[a] == regs[b]) 1 else 0 }),
    NOOP({ _, _, _ -> -1 });

    /** Returns a new register list with the result of this operation written to register [c]. */
    fun apply(a: Int, b: Int, c: Int, regs: List<Int>): List<Int> =
        regs.toMutableList().apply { this[c] = compute(a, b, regs) }

    /** Executes [instruction] against [regs] and returns the updated register state. */
    fun apply(instruction: Instruction, regs: List<Int>): List<Int> =
        apply(instruction.a, instruction.b, instruction.c, regs)
}
