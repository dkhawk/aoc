[< Day 08](../day08/README.md) | [AoC 2026](../README.md) | [Day 10 >](../day10/README.md)

[View Problem on Advent of Code](https://adventofcode.com/2026/day/9)

## Setup

At the North Pole ice cream parlor, the soft serve machine's grid-aligned PCB mainboard traces (`|`, `-`, `F`, `7`, `L`, `J`) have been partially damaged around board obstructions (`#`). Every non-obstruction cell must connect to exactly two orthogonal neighbors to form a single continuous trace loop.

## Solution

### Part 1

Apply worklist-driven edge constraint propagation (`required` and `forbidden` `EnumSet<Heading>` per cell): once a cell has 2 required connections, forbid the remaining directions; once 2 directions are forbidden, require the remaining two. Score every uniquely determined trace tile by its symbol multiplier and position factor.

### Part 2

Augment local degree-2 propagation with a `DisjointSet` (Union-Find) tracking connected trace components: whenever an undecided edge would connect two cells already in the same component smaller than the full non-obstruction board, forbid that edge to eliminate premature sub-loops, alternating with local propagation until convergence.

## Performance

| Part | Runtime |
|:---:|:---:|
| Part 1 | 15ms |
| Part 2 | 7.3ms |
| **Total** | **22ms** |

<img src="day09_art.png" width="400" alt="Day 9 Art" />
