[< Day 01](../day01/README.md) | [AoC 2026](../README.md) | [Day 03 >](../day03/README.md)

[View Problem on Advent of Code](https://adventofcode.com/2026/day/2)

## Setup

The Christmas train reaches its first stop: a thunder-collecting farm where Elves are tinkering with a farm robot that follows a repeating six-color sequence of waypoints — **red** (`r`), **orange** (`o`), **yellow** (`y`), **green** (`g`), **blue** (`b`), and **violet** (`v`) — starting from a red waypoint.

You are given the robot's waypoint program as a single string of color characters. Each instruction sends the robot forward to the very next waypoint of that color.

## Solution

By duplicating the six-color cycle (`"roygbvroygbv"`), any forward wrap-around jump — including a full-cycle jump of distance `6` back to the same color — can be measured by slicing the waypoints skipped between the current and target colors and adding `1`:

```kotlin
private fun distanceBetween(from: Char, to: Char): Int {
    val skippedWaypoints = DOUBLED_WAYPOINT_CYCLE
        .substringAfter(from)
        .substringBefore(to)

    // Add 1 to account for landing on the destination waypoint itself.
    return skippedWaypoints.length + 1
}
```

### Part 1

Fold across the program string starting at `'r'` with distance `0`, accumulating `distanceBetween(currentColor, nextColor)` at every step:

```kotlin
fun part1(input: String): Int {
    val (_, totalDistance) = input.fold(STARTING_WAYPOINT to 0) { (currentColor, distanceSoFar), nextColor ->
        val stepDistance = distanceBetween(from = currentColor, to = nextColor)
        nextColor to (distanceSoFar + stepDistance)
    }

    return totalDistance
}
```

### Part 2

To maximize distance at every step, the robot should repeat its current color (distance `6`) until exhausted, then move to the color immediately preceding it in `roygbv` (distance `5`). Starting from `'r'`, this greedy choice walks the cycle in reverse order (`"rvbgyo"`). Counting each color and emitting all copies in `"rvbgyo"` order produces the optimal rearranged program, which is then scored directly with `part1`:

```kotlin
fun part2(input: String): Int {
    val colorCounts = input.groupingBy { it }.eachCount()

    val rearrangedProgram = buildString {
        for (color in MAX_DISTANCE_ORDER) {
            val count = colorCounts[color] ?: 0
            repeat(count) { append(color) }
        }
    }

    return part1(rearrangedProgram)
}
```

## Performance

| Part | Runtime |
|:---:|:---:|
| Part 1 | 1.0ms |
| Part 2 | 0.3ms |
| **Total** | **1.3ms** |

<img src="day02_art.png" width="400" alt="Day 2 Art" />
