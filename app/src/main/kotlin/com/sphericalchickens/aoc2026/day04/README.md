[< Day 03](../day03/README.md) | [AoC 2026](../README.md) | [Day 05 >](../day05/README.md)

[View Problem on Advent of Code](https://adventofcode.com/2026/day/4)

## Setup

The Christmas train rolls up to the North Pole container port where the Elves are searching for a shipment of **parabolas**. Storm damage has left the shipping container barcodes (`r`, `o`, `y`, `g`, `b`, `v`) partially illegible (`?`), and the barcode printer charges per color instruction—repeating whatever sequence you provide until the desired length is reached.

## Solution

Both parts share `shortestPattern(barcode)`, which finds the smallest repeating period `idx + 1` by scanning each residue column via a strided progression (`offset..barcode.lastIndex step (idx + 1)`) and failing fast on the first color conflict (ignoring `?` wildcards):

```kotlin
private fun shortestPattern(barcode: String): Int {
    return barcode.indices.first { idx ->
        (0..idx).all { offset ->
            var target = '?'

            (offset..barcode.lastIndex step (idx + 1)).all { x ->
                val c = barcode[x]
                when {
                    c == '?' -> true
                    target == '?' -> { target = c; true }
                    else -> { target == barcode[x] }
                }
            }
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
| Part 1 | 4.0ms |
| Part 2 | 1.7ms |
| **Total** | **5.7ms** |

<img src="day04_art.png" width="400" alt="Day 4 Art" />
