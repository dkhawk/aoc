package com.sphericalchickens.aoc2020.day04

import com.sphericalchickens.utils.check
import com.sphericalchickens.utils.formatDuration
import com.sphericalchickens.utils.readInputText
import kotlin.time.measureTimedValue

/**
 * # Advent of Code 2020, Day 4: Passport Processing
 *
 * Validates blank-line-separated passport batches for required field presence (Part 1, `cid`
 * optional) and strict per-field formatting and range rules (Part 2).
 */
fun main() {
    // --- Verification ---
    println("🧪 Running tests...")
    runTests()
    println("✅ Tests passed!")

    // --- Setup ---
    // Passports are separated by blank lines, so read the full raw text.
    val puzzleInput = readInputText("aoc2020/day04_input.txt")
    println("\n--- Advent of Code 2020, Day 4: Passport Processing ---")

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

val requiredFields = "ecl pid eyr hcl byr iyr hgt".split(" ").toSet()

fun part1(input: String): Int {
    return input.split("\n\n").map { record ->
        record.replace('\n', ' ')
            .split(' ')
            .map { it.substringBefore(':') }
            .filter { it != "cid" }
            .toSet()
    }.count { it == requiredFields }
}

fun part2(input: String): Int {
    return input.split("\n\n").map { record ->
        record.replace('\n', ' ')
            .trim()
            .split(' ')
            .filterNot { it.startsWith("cid:") }
            .associate {
                it.split(':').toPair()
            }
    }.count { validate(it) }
}

fun validate(passport: Map<String, String>): Boolean {
    val extraKeys = passport.keys - requiredFields

    if (extraKeys.isNotEmpty()) {
        error("Extra keys: ${passport.keys - requiredFields}")
    }

    if ((requiredFields - passport.keys).isNotEmpty()) {
        return false
    }

    return validateBirthYear(passport["byr"]!!)
            && validateIssueYear(passport["iyr"]!!)
            && validateExpYear(passport["eyr"]!!)
            && validateHeight(passport["hgt"]!!)
            && validateHairColor(passport["hcl"]!!)
            && validateEyeColor(passport["ecl"]!!)
            && validatePassportId(passport["pid"]!!)
}

fun validateBirthYear(input: String) = input.toInt() in 1920..2002
fun validateIssueYear(input: String) = input.toInt() in 2010..2020
fun validateExpYear(input: String) = input.toInt() in 2020..2030
fun validatePassportId(input: String) = input.matches(Regex("[0-9]{9}"))

val eyeColors = "amb blu brn gry grn hzl oth".split(" ").toSet()
fun validateEyeColor(input: String) = input in eyeColors

fun validateHairColor(input: String) = input.matches(Regex("#([0-9]|[a-f]){6}"))

fun validateHeight(input: String) : Boolean {
    // hgt (Height) - a number followed by either cm or in:
    //    If cm, the number must be at least 150 and at most 193.
    //    If in, the number must be at least 59 and at most 76.
    return when (input.takeLast(2)) {
        "in" -> input.substringBefore("in").toInt() in 59..76
        "cm" -> input.substringBefore("cm").toInt() in 150..193
        else -> false
    }
}

fun List<String>.toPair() = this[0] to this[1]

// ---------------------------------------------------------------------------------------------
// Utilities & Test Functions
// ---------------------------------------------------------------------------------------------

/**
 * Executes checks to validate the core logic against the problem statement examples.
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

    for (passport in validPassports.split("\n\n")) {
        check("Should be valid $passport", 1, part2(passport))
    }

    check("Part 2: all valid passports accepted", 4, part2(validPassports))

    check("byr", validateBirthYear("2002"))
    check("byr", !validateBirthYear("2003"))

    check("hgt", validateHeight("60in"))
    check("hgt", validateHeight("190cm"))
    check("hgt", !validateHeight("190in"))
    check("hgt", !validateHeight("190"))

    check("hcl", validateHairColor("#123abc"))
    check("hcl", !validateHairColor("#123abz"))
    check("hcl", !validateHairColor("123abc"))

    check("ecl", validateEyeColor("brn"))
    check("ecl", !validateEyeColor("wat"))

    check("pid", validatePassportId("000000001"))
    check("pid", !validatePassportId("0123456789"))
}
