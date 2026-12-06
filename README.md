# Advent of Code 2026 — Kotlin

My [Advent of Code 2026][aoc] solutions and learning notes written in [Kotlin][kotlin], built from the JetBrains [Advent of Code Kotlin Template][template].

Alongside the code in `src/`, each completed day has a concise retrospective in [`learnings/`](learnings/README.md) covering algorithms, diagrams, Kotlin idioms, and lessons learned.

## Running Solutions

Puzzle inputs are placed in `src/DayXX.txt` (and optional sample inputs in `src/DayXX_test.txt`). All `src/**/*.txt` files are gitignored per Advent of Code guidelines.

- **IntelliJ IDEA:** Open `src/DayXX.kt` and click the green Play button next to `fun main()`.
- **Command line (Gradle):**
  ```bash
  ./gradlew -q newDay               # scaffolds the next day (DayXX.kt + empty input files)
  ./gradlew -q newDay -Pday=2       # scaffolds a specific day
  ./gradlew -q runDay -Pday=1       # runs src/Day01.kt
  ./gradlew -q runDay -Pday=12      # runs src/Day12.kt
  ```

## Progress

| Day | Solution | Stars | Key Concepts | Learnings |
| --- | --- | --- | --- | --- |
| 01 | [`Day01.kt`](src/Day01.kt) | ⭐⭐ | Frequency counting, Top-K / Bottom-K | [`day01.md`](learnings/day01.md) |
| 02 | [`Day02.kt`](src/Day02.kt) | ⭐⭐ | Modular arithmetic, Greedy invariants | [`day02.md`](learnings/day02.md) |
| 03 | [`Day03.kt`](src/Day03.kt) | ⭐⭐ | 2D grid geometry, Symmetry breaking, 90° rotation | [`day03.md`](learnings/day03.md) |
| 04 | [`Day04.kt`](src/Day04.kt) | ⭐⭐ | String periodicity, Wildcard convergence, Short-circuiting | [`day04.md`](learnings/day04.md) |
| 05 | [`Day05.kt`](src/Day05.kt) | ⭐⭐ | Implicit-graph BFS, State deduplication, Parse-once closures | [`day05.md`](learnings/day05.md) |
| 06 | [`Day06.kt`](src/Day06.kt) | ⭐ | Grid graph degrees, Dual & multi-source BFS, Manhattan geometry | [`day06.md`](learnings/day06.md) |

## Structure

- [`src/`](src/) — Daily Kotlin solutions (`DayXX.kt`) and shared helpers (`Utils.kt`)
- [`learnings/`](learnings/README.md) — Human-readable retrospectives, diagrams, and Kotlin takeaways
- [`AGENTS.md`](AGENTS.md) — AI tutor & code-review guidelines (hints without spoilers)

[aoc]: https://adventofcode.com
[kotlin]: https://kotlinlang.org
[template]: https://github.com/kotlin-hands-on/advent-of-code-kotlin-template
