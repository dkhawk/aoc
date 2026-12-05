[< Day 03](../day03/README.md) | [AoC 2020](../README.md) | [Day 05 >](../day05/README.md)

[View Problem on Advent of Code](https://adventofcode.com/2020/day/4)

## Setup

At the coastal airport, automated passport scanners process blank-line-separated batches of `key:value` fields (`byr`, `iyr`, `eyr`, `hgt`, `hcl`, `ecl`, `pid`, and optional `cid`).

## Solution

### Part 1

Split the raw batch text on blank lines (`\n\n`), extract each passport's field names while ignoring `cid`, and count records whose key set matches `requiredFields`:

```kotlin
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
```

### Part 2

Parse each record into a `Map<String, String>` (dropping `cid`) and apply dedicated validators for birth/issue/expiration year ranges, `cm`/`in` height bounds, 6-digit hex hair color, eye color set membership, and 9-digit passport IDs:

```kotlin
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
```

## Performance

| Part | Runtime |
|:---:|:---:|
| Part 1 | 3.3ms |
| Part 2 | 6.3ms |
| **Total** | **9.7ms** |

<img src="day04_art.png" width="400" alt="Day 4 Art" />
