[< Day 04](../day04/README.md) | [AoC 2020](../README.md) | [Day 06 >](../day06/README.md)

[View Problem on Advent of Code](https://adventofcode.com/2020/day/5)

## Setup

Boarding passes encode aircraft seats using 10-character binary space partitioning codes (`F`/`B` for 128 rows, `L`/`R` for 8 columns), with seat ID `row * 8 + col`.

## Solution

Each boarding pass maps directly to binary digits: `F`/`L` → `0` and `B`/`R` → `1`.

### Part 1

Decode each pass's 7-bit row and 3-bit column into a seat ID (`row * 8 + col`) and return the maximum across all passes:

```kotlin
fun part1(input: List<String>): Int {
    return input.maxOf { decodeId(it) }
}

private fun decodeId(pass: String): Int {
    val row = decodeRow(pass.take(7))
    val col = decodeColumn(pass.takeLast(3))
    val id = row * 8 + col
    return id
}
```

### Part 2

Group decoded `(row, col)` pairs by row, drop the incomplete first and last rows, locate the single interior row missing one seat out of `0..7`, and compute its seat ID:

```kotlin
fun part2(input: List<String>): Int {
    val decoded = input.map { decodeRow(it.take(7)) to decodeColumn(it.takeLast(3)) }

    val rows: Map<Int, List<Int>> = decoded.groupBy(
        keySelector = { it.first },
        valueTransform = { it.second }
    )

    val full = setOf(0, 1, 2, 3, 4, 5, 6, 7)

    val row = rows.keys.sorted().drop(1).dropLast(1).first { row ->
        (full - rows[row]!!.toSet()).size == 1
    }

    val seat = full - rows[row]!!.toSet()
    val seatNumber = seat.first()
    return (row * 8) + seatNumber
}
```

## Performance

| Part | Runtime |
|:---:|:---:|
| Part 1 | 2.0ms |
| Part 2 | 4.3ms |
| **Total** | **6.3ms** |

<img src="day05_art.png" width="400" alt="Day 5 Art" />
