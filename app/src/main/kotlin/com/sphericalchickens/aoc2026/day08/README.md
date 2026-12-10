[< Day 07](../day07/README.md) | [AoC 2026](../README.md) | [Day 09 >](../day09/README.md)

[View Problem on Advent of Code](https://adventofcode.com/2026/day/8)

## Setup

At the mountain pass train station leading to an underground **neutrino collector**, the facility warden requires an anticryptographically generated password. Starting from a short `seed`, each step `N` (`1, 2, 3, ...`) copies the `N` letters starting from the `N`th letter in **reverse order** to the end of the string.

## Solution

Because step `N` appends `N` characters, the cumulative length appended after step `N` is the triangular number `N * (N + 1) / 2`. Rather than materializing the string, `sliceSequence` inverts each block index via integer square root and recursively projects contiguous ranges `[a..b]` backward (flipping `reversed` on each hop) until they fall inside the initial seed.

### Part 1

Parse the seed, 1-based start position, and password length, then extract the target substring directly with `sliceSequence`:

```kotlin
fun part1(input: List<String>): String {
    val config = parseConfig(input)
    return sliceSequence(
        startK = config.start,
        length = config.length,
        seed = config.seed,
    )
}
```

### Part 2

Add `100_000_000_000_000` (`10^14`) to the starting position and reuse the exact same `O(log log k)` backward projection via `sliceSequence`:

```kotlin
fun part2(input: List<String>): String {
    val config = parseConfig(input)
    return sliceSequence(
        startK = config.start + PART2_START_OFFSET,
        length = config.length,
        seed = config.seed,
    )
}
```

## Performance

| Part | Runtime |
|:---:|:---:|
| Part 1 | <1ms |
| Part 2 | <1ms |
| **Total** | **<1ms** |

<img src="day08_art.png" width="400" alt="Day 8 Art" />
