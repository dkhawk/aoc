[< Day 09](../day09/README.md) | [AoC 2026 >](../README.md)

[View Problem on Advent of Code](https://adventofcode.com/2026/day/10)

## Setup

Alongside a frozen lakebed of **time crystals** (`#`), isolated labyrinth regions contain harvesting robots (`@`) that must be guided along paths (`.`) into specially shielded shelters (`S`) with minimum instructions—first individually (Part 1), then simultaneously via **broadcast mode** (Part 2).

## Solution

### Part 1

Split the input into blank-line-separated regions and solve both regions and individual robots concurrently with Kotlin coroutines (`Dispatchers.Default` + `async`/`awaitAll`). Each robot runs an unweighted BFS to its nearest shelter (`S`), summing distances per region and multiplying the region totals together.

### Part 2

Extract each robot's isolated chamber into compact integer cell IDs with precomputed `nextCell[cell * 4 + dir]` wall-clamped transitions, deduplicate any chambers sharing the same normalized wall/start/goal signature, and run **bit-packed A\*** (`Long` joint state) in parallel across regions. The admissible heuristic combines:
- Single-robot distance to shelter (`max_i dist[i][pos]`),
- Tree-exact directional lower bound (`max_i needN + max_i needS + max_i needE + max_i needW`), and
- An exact pairwise broadcast pattern database (`buildPairDistances`) via reverse BFS for regions with 3+ compact chambers.

## Performance

| Part | Runtime |
|:---:|:---:|
| Part 1 | 5.0ms |
| Part 2 | 61ms |
| **Total** | **66ms** |

<img src="day10_art.png" width="400" alt="Day 10 Art" />
