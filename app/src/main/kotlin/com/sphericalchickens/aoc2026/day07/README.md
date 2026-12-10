[< Day 06](../day06/README.md) | [AoC 2026](../README.md) | [Day 08 >](../day08/README.md)

[View Problem on Advent of Code](https://adventofcode.com/2026/day/7)

## Setup

At the base of an active volcano where a barrel of **quantum uncertainty** is buried, the Elves need to locate an emergency backup `SHOVEL` using a set of 2D coordinate clues: absolute positions (`X is at x,y`), relative offsets (`Y is dx,dy from X`), and midpoints (`Z is between X and Y`).

## Solution

### Part 1

Parse all clues by label and resolve `SHOVEL` lazily using a dependency stack (`ArrayDeque`), pushing unknown prerequisites until every ancestor of `SHOVEL` has a concrete `Vector` coordinate.

### Part 2

*In progress.*

## Performance

| Part | Runtime |
|:---:|:---:|
| Part 1 | 14ms |
| Part 2 | N/A |
| **Total** | **14ms** |

<img src="day07_art.png" width="400" alt="Day 7 Art" />
