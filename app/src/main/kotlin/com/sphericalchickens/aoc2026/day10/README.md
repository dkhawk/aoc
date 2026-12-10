[< Day 09](../day09/README.md) | [AoC 2026 >](../README.md)

[View Problem on Advent of Code](https://adventofcode.com/2026/day/10)

## Setup

Alongside a frozen lakebed of **time crystals** (`#`), isolated labyrinth regions contain harvesting robots (`@`) that must be guided along paths (`.`) into specially shielded shelters (`S`) with minimum instructions.

## Solution

### Part 1

Split the input into blank-line-separated regions and solve both regions and individual robots concurrently with Kotlin coroutines (`Dispatchers.Default` + `async`/`awaitAll`). Each robot runs an unweighted BFS to its nearest shelter (`S`), summing distances per region and multiplying the region totals together.

### Part 2

*In progress.*

## Performance

| Part | Runtime |
|:---:|:---:|
| Part 1 | 5.0ms |
| Part 2 | N/A |
| **Total** | **5.0ms** |
