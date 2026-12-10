[< Day 05](../day05/README.md) | [AoC 2026](../README.md) | [Day 07 >](../day07/README.md)

[View Problem on Advent of Code](https://adventofcode.com/2026/day/6)

## Setup

At a snowbound airfield with a towering control tower, the Elves are untangling a new **square grid of airfield lights** connected orthogonally by wires, described as an undirected adjacency list.

## Solution

### Part 1

Build the undirected adjacency graph, identify the four corners (degree-2 nodes), run BFS from each corner to find all lights at Manhattan distance `width - 1` (the diagonal radius of an odd-width square grid), and take the unique singleton intersection of opposite corners' distance sets to locate the exact center light.

### Part 2

*In progress.*

## Performance

| Part | Runtime |
|:---:|:---:|
| Part 1 | 17ms |
| Part 2 | N/A |
| **Total** | **17ms** |

<img src="day06_art.png" width="400" alt="Day 6 Art" />
