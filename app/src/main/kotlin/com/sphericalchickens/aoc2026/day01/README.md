[< AoC 2026](../README.md) | [Day 02 >](../day02/README.md)

[View Problem on Advent of Code](https://adventofcode.com/2026/day/1)

## Setup

Bad weather has grounded the North Pole's planes, so the Elves turn to their backup plan: a giant Christmas train hidden inside a dusty old rail shed. Before the train can depart to gather supplies by December 12th, the Elves need to load six remaining types of items from crates, tanks, boxes, and bins labeled only with numeric container IDs.

You are given a list of container ID numbers representing every container in the shed.

## Solution

Both parts rely on counting the frequency of each container ID across the inventory list and sorting the resulting entries by occurrence count.

### Part 1

To identify the three plentiful item types (contraptions, gizmos, and apparatuses), build a frequency map of container IDs, sort entries by count, take the **three most common** IDs, and multiply them together:

```kotlin
fun part1(input: List<String>): Long {
    val m = buildFrequencyMap(input)
    return m.entries.sortedBy { it.value }.takeLast(3).fold(1L) { acc, i -> acc * i.key }
}
```

### Part 2

To identify the remaining three rarer item types, reuse the same frequency map, take the **three least common** IDs, and multiply them together:

```kotlin
fun part2(input: List<String>): Long {
    val m = buildFrequencyMap(input)
    return m.entries.sortedBy { it.value }.take(3).fold(1L) { acc, i -> acc * i.key }
}
```

## Performance

| Part | Runtime |
|:---:|:---:|
| Part 1 | 3.0ms |
| Part 2 | 1.0ms |
| **Total** | **4.0ms** |

<img src="day01_art.png" width="400" alt="Day 1 Art" />
