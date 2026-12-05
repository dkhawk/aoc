[< Day 02](../day02/README.md) | [AoC 2020](../README.md) | [Day 04 >](../day04/README.md)

[View Problem on Advent of Code](https://adventofcode.com/2020/day/3)

## Setup

On your way to the coastal airport by toboggan, you descend a forested hillside whose pattern of open squares (`.`) and trees (`#`) repeats infinitely to the right, counting how many trees you hit along given `(right, down)` slopes.

## Solution

Both parts parse the map into a `Map<Vector, Char>` via `input.toGrid()` and share `findTreesFromSlop(grid, slope)`, stepping from `Vector.Origin` down to `maxPoint.y` and wrapping the horizontal coordinate with `current.x % width`:

```kotlin
private fun findTreesFromSlop(
    grid: Map<Vector, Char>,
    slope: Vector
): Int {
    val maxPoint = grid.getBounds().max
    val width = maxPoint.x + 1

    var current = Vector.Origin

    var sum = 0
    while (current.y <= maxPoint.y) {
        val c = Vector(current.x % width, current.y)
        sum += if (grid[c] == '#') 1 else 0
        current += slope
    }

    return sum
}
```

### Part 1

Evaluate the single slope `Vector(3, 1)` (right 3, down 1).

### Part 2

Fold the tree counts across all five slopes (`(1, 1)`, `(3, 1)`, `(5, 1)`, `(7, 1)`, and `(1, 2)`) into a `Long` product:

```kotlin
fun part2(input: List<String>): Long {
    val grid = input.toGrid()

    return listOf(
        Vector(1, 1),
        Vector(3, 1),
        Vector(5, 1),
        Vector(7, 1),
        Vector(1, 2),
    ).fold(1L) { acc, slope ->
        acc * findTreesFromSlop(grid, slope)
    }
}
```

## Performance

| Part | Runtime |
|:---:|:---:|
| Part 1 | 4.0ms |
| Part 2 | 7.0ms |
| **Total** | **11ms** |

<img src="day03_art.png" width="400" alt="Day 3 Art" />
