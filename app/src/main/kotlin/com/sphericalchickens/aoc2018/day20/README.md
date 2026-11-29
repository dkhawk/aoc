[< Day 19](../day19/README.md) | [AoC 2018](../README.md) | [Day 21 >](../day21/README.md)

[View Problem on Advent of Code](https://adventofcode.com/2018/day/20)

## Setup

Parse a regular expression describing all cardinal routes (`N`, `S`, `E`, `W`) with nested branching (`(A|B)`) through the North Pole facility and reconstruct the full map of rooms and doors.

## Solution

### Part 1

Walk the regex in a single pass using a stack of branch frames tracking active start and end room positions to build the facility map, then run BFS from the origin to find the largest shortest-path distance (doors passed) to any room.

### Part 2

Reuse the BFS distance map from the origin to count how many rooms have a shortest path requiring at least 1,000 doors.

## Performance

| Part | Runtime |
|:---:|:---:|
| Part 1 | 22ms |
| Part 2 | 12ms |
| **Total** | **34ms** |

<img src="day20_art.png" width="400" alt="Day 20 Art" />
