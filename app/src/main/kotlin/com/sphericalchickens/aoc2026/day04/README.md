[< Day 03](../day03/README.md) | [AoC 2026 >](../README.md)

[View Problem on Advent of Code](https://adventofcode.com/2026/day/4)

## Setup

The Christmas train rolls up to the North Pole container port where the Elves are searching for a shipment of **parabolas**. Storm damage has left the shipping container barcodes (`r`, `o`, `y`, `g`, `b`, `v`) partially illegible (`?`), and the barcode printer charges per color instruction—repeating whatever sequence you provide until the desired length is reached.

## Solution

Both parts share `shortestPattern(barcode)`, which finds the smallest repeating period `len` (`1..barcode.length`) such that partitioning `barcode` into chunks of size `len` produces no color conflict in any residue column (ignoring `?` wildcards):

```kotlin
private fun shortestPattern(barcode: String): Int {
    return barcode.indices.first { idx ->
        val len = idx + 1
        val words = barcode.windowed(len, len, partialWindows = true).toList()

        words.first().indices.all { index ->
            words.map { it.getOrNull(index) ?: '?' }.filter { it != '?' }.toSet().count() <= 1
        }
    } + 1
}
```

### Part 1

Treat each line as an independent shipping container barcode and sum the minimum repeating instruction lengths:

```kotlin
fun part1(input: List<String>): Int {
    return input.sumOf { line ->
        shortestPattern(line)
    }
}
```

### Part 2

Join all lines into one continuous barcode (removing the stray newlines) and compute its single shortest repeating instruction sequence length:

```kotlin
fun part2(input: List<String>): Int {
    val s = input.joinToString("")
    return shortestPattern(s)
}
```

## Performance

| Part | Runtime |
|:---:|:---:|
| Part 1 | 14ms |
| Part 2 | 26ms |
| **Total** | **39ms** |

<img src="day04_art.png" width="400" alt="Day 4 Art" />
