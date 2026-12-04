package com.sphericalchickens.aoc2020gem.day04

import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.readInputText
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2020, Day 4: Passport Processing (Gemini Solution)
 *
 * Parses blank-line-delimited passport batch records (`key:value` pairs) and validates them
 * first for required field presence (Part 1, treating `cid` as optional) and then for strict
 * per-field data formats and ranges (Part 2).
 */
fun main() {
    // --- Verification ---
    println("🧪 Running tests...")
    runTests()
    println("✅ Tests passed!")

    // --- Setup ---
    // Use readInputText rather than readInputLines so blank lines separating passports are preserved.
    val puzzleInput = readInputText("aoc2020/day04_input.txt")
    println("\n--- Advent of Code 2020, Day 4: Passport Processing (Gemini Solution) ---")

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

private val BLANK_LINE_REGEX = Regex("""\r?\n\r?\n""")
private val WHITESPACE_REGEX = Regex("""\s+""")
private val FOUR_DIGIT_REGEX = Regex("""^\d{4}$""")
private val HEIGHT_REGEX = Regex("""^(\d+)(cm|in)$""")
private val HAIR_COLOR_REGEX = Regex("""^#[0-9a-f]{6}$""")
private val PASSPORT_ID_REGEX = Regex("""^\d{9}$""")
private val VALID_EYE_COLORS = setOf("amb", "blu", "brn", "gry", "grn", "hzl", "oth")

/**
 * Centralizing each required field alongside its value validator guarantees Part 1 (presence)
 * and Part 2 (presence + validity) always agree on the exact set of mandatory keys.
 */
private val FIELD_VALIDATORS: Map<String, (String) -> Boolean> = mapOf(
    "byr" to { value -> isValidYear(value, 1920..2002) },
    "iyr" to { value -> isValidYear(value, 2010..2020) },
    "eyr" to { value -> isValidYear(value, 2020..2030) },
    "hgt" to ::isValidHeight,
    "hcl" to { value -> HAIR_COLOR_REGEX.matches(value) },
    "ecl" to { value -> value in VALID_EYE_COLORS },
    "pid" to { value -> PASSPORT_ID_REGEX.matches(value) },
)

/**
 * Counts passports containing every mandatory field (`cid` may be omitted).
 */
fun part1(input: String): Int =
    parsePassports(input).count { passport ->
        FIELD_VALIDATORS.keys.all { key -> key in passport }
    }

/**
 * Counts passports where every mandatory field is both present and valid under strict rules.
 */
fun part2(input: String): Int =
    parsePassports(input).count { passport ->
        FIELD_VALIDATORS.all { (key, validator) ->
            val value = passport[key]
            value != null && validator(value)
        }
    }

private fun parsePassports(input: String): List<Map<String, String>> =
    input.trim()
        .split(BLANK_LINE_REGEX)
        .filter(String::isNotBlank)
        .map { block ->
            block.trim()
                .split(WHITESPACE_REGEX)
                .associate { token ->
                    token.substringBefore(':') to token.substringAfter(':')
                }
        }

private fun isValidYear(value: String, range: IntRange): Boolean =
    FOUR_DIGIT_REGEX.matches(value) && value.toInt() in range

private fun isValidHeight(value: String): Boolean {
    val match = HEIGHT_REGEX.matchEntire(value) ?: return false
    val (amountStr, unit) = match.destructured
    val amount = amountStr.toInt()
    return when (unit) {
        "cm" -> amount in 150..193
        "in" -> amount in 59..76
        else -> false
    }
}

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Validates field presence, individual field rules, and full invalid/valid batch samples.
 */
private fun runTests() {
    val part1Example = """
        ecl:gry pid:860033327 eyr:2020 hcl:#fffffd
        byr:1937 iyr:2017 cid:147 hgt:183cm

        iyr:2013 ecl:amb cid:350 eyr:2023 pid:028048884
        hcl:#cfa07d byr:1929

        hcl:#ae17e1 iyr:2013
        eyr:2024
        ecl:brn pid:760753108 byr:1931
        hgt:179cm

        hcl:#cfa07d eyr:2025 pid:166559648
        iyr:2011 ecl:brn hgt:59in
    """.trimIndent()

    check("Part 1: example batch", 2, part1(part1Example))

    val invalidPassports = """
        eyr:1972 cid:100
        hcl:#18171d ecl:amb hgt:170 pid:186cm iyr:2018 byr:1926

        iyr:2019
        hcl:#602927 eyr:1967 hgt:170cm
        ecl:grn pid:012533040 byr:1946

        hcl:dab227 iyr:2012
        ecl:brn hgt:182cm pid:021572410 eyr:2020 byr:1992 cid:277

        hgt:59cm ecl:zzz
        eyr:2038 hcl:74454a iyr:2023
        pid:3556412378 byr:2007
    """.trimIndent()

    val validPassports = """
        pid:087499704 hgt:74in ecl:grn iyr:2012 eyr:2030 byr:1980
        hcl:#623a2f

        eyr:2029 ecl:blu cid:129 byr:1989
        iyr:2014 pid:896056539 hcl:#a97842 hgt:165cm

        hcl:#888785
        hgt:164cm byr:2001 iyr:2015 cid:88
        pid:545766238 ecl:hzl
        eyr:2022

        iyr:2010 hgt:158cm hcl:#b6652a ecl:blu byr:1944 eyr:2021 pid:093154719
    """.trimIndent()

    check("Part 2: all invalid passports rejected", 0, part2(invalidPassports))
    check("Part 2: all valid passports accepted", 4, part2(validPassports))
}
