[< Day 01](../day01/README.md) | [AoC 2020](../README.md) | [Day 03 >](../day03/README.md)

[View Problem on Advent of Code](https://adventofcode.com/2020/day/2)

## Setup

On your way to the coastal airport by toboggan, the shopkeeper at the North Pole Toboggan Rental Shop can't log into their computer because the password database is corrupted. Each line pairs a policy `<start>-<end> <letter>` with a password string to validate.

## Solution

Both parts parse each policy line with lightweight string slicing (`split`, `substringBefore`, `substringAfter`) and count how many entries satisfy the respective validation extension function.

### Part 1

Under the sled-rental policy, count occurrences of `letter` in `password` and check that the count falls within `start..end`:

```kotlin
private fun String.validate(): Boolean {
    val (rule, password) = this.split(": ").map { it.trim() }
    val start = rule.substringBefore('-').toInt()
    val end = rule.substringAfter('-').substringBefore(' ').toInt()
    val letter = rule.last()

    val n = password.count { it == letter }
    return n in start..end
}
```

### Part 2

Under the Official Toboggan Corporate Policy, treat `start` and `end` as 1-based character positions and use Kotlin's `xor` operator to ensure **exactly one** position matches `letter`:

```kotlin
private fun String.validate2(): Boolean {
    val (rule, password) = this.split(": ").map { it.trim() }
    val start = rule.substringBefore('-').toInt()
    val end = rule.substringAfter('-').substringBefore(' ').toInt()
    val letter = rule.last()

    return (password[start - 1] == letter) xor (password[end - 1] == letter)
}
```

## Performance

| Part | Runtime |
|:---:|:---:|
| Part 1 | 3.7ms |
| Part 2 | 1.0ms |
| **Total** | **4.7ms** |

<img src="day02_art.png" width="400" alt="Day 2 Art" />
