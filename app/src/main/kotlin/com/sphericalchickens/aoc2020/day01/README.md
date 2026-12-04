[< AoC 2020](../README.md) | [Day 02 >](../day02/README.md)

[View Problem on Advent of Code](https://adventofcode.com/2020/day/1)

## Setup

After saving Christmas five years in a row, you're headed off to a tropical island vacation where the local currency is golden starfish coins. Before you depart, the accounting Elves ask you to repair your expense report by locating entries that sum to `2020` and multiplying them together.

## Solution

Both parts convert the expense report into a `Set<Int>` for `O(1)` complement lookups via a shared `findSumPair(numbers, target)` helper that avoids pairing a single half-target entry with itself (`n != target / 2`).

### Part 1

Find the first entry `a` whose complement `2020 - a` is also present in the set and multiply the pair as `Long`:

```kotlin
fun part1(input: List<String>): Long {
    val numbers = input.map { it.toInt() }.toSet()

    val target = 2020

    return findSumPair(numbers, target)!!.let { a -> a.toLong() * (target - a) }
}
```

### Part 2

Iterate over each entry `a` and reuse `findSumPair(numbers, 2020 - a)` to locate the remaining two entries `b` and `c`, returning `a.toLong() * b * c`:

```kotlin
fun part2(input: List<String>): Long {
    val numbers = input.map { it.toInt() }.toSet()

    for (a in numbers) {
        val t = 2020 - a

        val c = findSumPair(numbers, t)

        if (c != null) {
            val b = t - c
            return a.toLong() * b * c
        }
    }

    error("No solution found")
}
```

## Performance

| Part | Runtime |
|:---:|:---:|
| Part 1 | <1ms |
| Part 2 | 2.3ms |
| **Total** | **2.3ms** |

<img src="day01_art.png" width="400" alt="Day 1 Art" />
