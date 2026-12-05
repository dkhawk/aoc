[< Day 02](../day02/README.md) | [AoC 2026](../README.md) | [Day 04 >](../day04/README.md)

[View Problem on Advent of Code](https://adventofcode.com/2026/day/3)

## Setup

The Christmas train stops at a large, misty forest where the Elves are gathering high-quality **petrichor**. To tell whether this grove is natural or artificially planted, the Elves hand you a 2D map of trees (`#`) and ground (`.`) and ask you to count how many sets of four trees form the four corners of a square.

## Solution

Both parts parse the map into a grid of tree coordinates (`Vector`) and avoid double-counting by identifying each square via a single canonical edge.

### Part 1

Every grid-aligned square has a unique horizontal top edge. Grouping trees by row (`y`) preserves their left-to-right order (`a.x < b.x`), so iterating unordered pairs `(a, b)` in each row visits every candidate top edge once. Projecting `delta = b.x - a.x` downward checks whether both bottom corners exist:

```kotlin
fun part1(input: List<String>): Int {
    val g = input.toGrid()
    val hashes = g.filter { it.value == '#' }.keys
    val rows = hashes.groupBy { it.y }

    return rows.map { (_, vectors) ->
        vectors.pairwiseCombinations().filter { (a, b) ->
            val delta = b.x - a.x
            val v1 = Vector(a.x, a.y + delta)
            val v2 = Vector(a.x + delta, a.y + delta)

            g[v1] == '#' && g[v2] == '#'
        }.count()
    }.sum()
}
```

### Part 2

To include squares at any rotation without double-counting, note that a square's four clockwise edge vectors — `(dx, dy)`, `(-dy, dx)`, `(-dx, -dy)`, and `(dy, -dx)` — fall into four mutually exclusive quadrants. Exactly one of them satisfies `dx > 0 && dy >= 0`. Filtering candidates to `x > location.x && y >= location.y` selects that unique canonical edge, and rotating the edge vector 90° clockwise twice locates the third and fourth corners directly:

```kotlin
fun part2(input: List<String>): Int {
    val g = input.toGrid()
    val hashes = g.filter { it.value == '#' }.keys

    return hashes.sumOf { location ->
        val candidates = hashes.filter { (x, y) -> x > location.x && y >= location.y }

        candidates.count { c ->
            val delta = c - location
            val r1 = Vector(-delta.y, delta.x)
            val r2 = Vector(-r1.y, r1.x)

            val c3 = c + r1
            val c4 = c3 + r2

            g[c3] == '#' && g[c4] == '#'
        }
    }
}
```

## Performance

| Part | Runtime |
|:---:|:---:|
| Part 1 | 7.7ms |
| Part 2 | 75ms |
| **Total** | **82ms** |

<img src="day03_art.png" width="400" alt="Day 3 Art" />
