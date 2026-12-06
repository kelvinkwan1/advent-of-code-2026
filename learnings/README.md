# Learnings & Retrospectives

Short, readable notes capturing problem-solving patterns, Kotlin idioms, diagrams, and gotchas from Advent of Code 2026.

## Daily Notes

| Day | Patterns / Concepts | Key Kotlin Takeaway | Notes |
| --- | --- | --- | --- |
| 01 | Frequency counting, Top-K / Bottom-K | `groupingBy().eachCount()`, `sortedByDescending`, `take`, `reduce` vs `fold` | [day01.md](day01.md) |
| 02 | Modular arithmetic, Greedy invariants, Streaming | `mod()` vs `%`, `zipWithNext { a, b -> }`, `asSequence()`, `sumOf { it.toLong() }` | [day02.md](day02.md) |
| 03 | 2D grid geometry, Canonical symmetry breaking, 90° vector rotation | `indices.filter`, `map` vs `buildList`, indexed `for` + `break`, `&&` bounds ordering | [day03.md](day03.md) |
| 04 | String periodicity, Wildcard convergence, Two-level short-circuiting | `buildString` + non-local `return`, `chunked`, `getOrNull`, `?: continue`, `for` vs `reduce` | [day04.md](day04.md) |
| 05 | Implicit-graph BFS, State deduplication, Mark-on-discover frontier | Parse-once closures (`(Long) -> Long`), `visited.add(x)` `Boolean`, `buildSet`, `when` + lambda gotchas, `all { it.isDigit() }` | [day05.md](day05.md) |
| 06 | Grid graph degrees, Perimeter cycle walk, Meet-in-the-middle / Multi-source BFS, Manhattan geometry | Destructuring `split()`, `.single { }`, `mapTo(mutableSetOf())`, `class` vs `data class` for mutable nodes | [day06.md](day06.md) |

## Topic Cheat Sheets

Reusable guides distilled when a pattern shows up across multiple days will live in [`topics/`](topics/):

- *(None yet — e.g. 2D grids, graph search, parsing idioms)*
