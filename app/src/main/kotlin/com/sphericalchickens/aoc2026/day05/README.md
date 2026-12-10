[< Day 04](../day04/README.md) | [AoC 2026](../README.md) | [Day 06 >](../day06/README.md)

[View Problem on Advent of Code](https://adventofcode.com/2026/day/5)

## Setup

After exiting the mountain pass, the Christmas train arrives at a large manufacturing facility to load tanks of **magic smoke**. Inside, a group of Elves is trying to heat up their lunch on a **fancy microwave** whose display starts at `0` and offers unusual buttons: digit append (`[A]`), multiply (`[*A]`), floor divide (`[/A]`), digit replacement (`[A->B]`), octal conversion (`[oct]`), and backspace (`[bksp]`).

## Solution

Each button is modeled as a subclass of a `sealed class Button` with `operator fun invoke(display: Int): Int`, allowing buttons to be applied directly to integer display states.

### Part 1

Evaluate all three-press combinations starting from `0`, collect the distinct resulting display values in a `Set`, and return their sum:

```kotlin
fun part1(input: String): Int {
    val buttons = parseButtons(input)

    val displays = mutableSetOf<Int>()

    for (button1 in buttons) {
        for (button2 in buttons) {
            for (button3 in buttons) {
                displays.add(
                    button3(button2(button1(0)))
                )
            }
        }
    }

    return displays.sum()
}
```

### Part 2

Run a graph search (BFS) starting from `0` over all reachable 4-digit display values (`< 10000`), ignoring any button press that would exceed four digits, and sum all visited states:

```kotlin
fun part2(input: String): Long {
    val buttons = parseButtons(input)

    val visited = mutableSetOf<Int>()
    val queue = mutableSetOf(0)

    while (queue.isNotEmpty()) {
        val display = queue.first()
        queue.remove(display)
        visited.add(display)

        buttons.forEach { button ->
            val d = button(display)

            if (d < 10000 && d !in visited && d !in queue) {
                queue.add(d)
            }
        }
    }

    return visited.sumOf { it.toLong() }
}
```

## Performance

| Part | Runtime |
|:---:|:---:|
| Part 1 | <1ms |
| Part 2 | 4.0ms |
| **Total** | **4.0ms** |

<img src="day05_art.png" width="400" alt="Day 5 Art" />
