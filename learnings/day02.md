# Day 02 — Fulminating Farmland (Modular Arithmetic & Greedy Invariants)

> **TL;DR:** Measure how far a robot travels hopping forward along a repeating 6-color ring (`roygbv`) starting on red (Part 1), then rearrange the program so every step maximizes distance — which collapses into sorting in reverse-cyclic order `"rvbgyo"` (Part 2).
>
> **Tags:** `#modular-arithmetic` `#greedy` `#invariants` `#streaming` `#kotlin-stdlib`

---

## Visual Intuition

### Part 1 — Cyclic Track & Position Invariant

Every step from color index `from` to `to` stays inside the current 6-waypoint block if `to > from`, and **wraps** into the next block whenever `to <= from`.

Trace on `"obbvb"` (starting at `r`, index `0`):

```text
Block 0 (0..5)      | Block 1 (6..11)     | Block 2 (12..17)
r  o  y  g  b  v    | r  o  y  g  b  v    | r  o  y  g  b  v
^  ^        ^       |             ^  ^    |             ^
0  1        4       |            10 11    |            16
```

- Transitions: `r→o (+1)`, `o→b (+3)`, `b→b (+6, wrap 1)`, `b→v (+1)`, `v→b (+5, wrap 2)` → total `16`.
- **Position invariant:** after *every* step, `totalDistance == 6 * wraps + currentColorIndex` (`6 * 2 + 4 = 16`).

### Part 2 — Counter-Clockwise Greedy Ring

Chasing the farthest next color always drains every copy of the current color (`+6` each) before stepping one notch counter-clockwise around the ring (`r → v → b → g → y → o`). Once a color is left behind, **zero copies of it remain**, so the robot never turns back:

```mermaid
flowchart LR
    r["r (start)"] -->|"+6 (drain all)"| r
    r -->|"+5"| v["v"]
    v -->|"+6 (drain all)"| v
    v -->|"+5"| b["b"]
    b -->|"+6 (drain all)"| b
    b -->|"+5"| g["g"]
    g -->|"+6 (drain all)"| g
    g -->|"+5"| y["y"]
    y -->|"+6 (drain all)"| y
    y -->|"+5"| o["o"]
    o -->|"+6 (drain all)"| o
```

*(Any absent color is simply skipped — e.g. `r → b` for `+4` — while continuing right.)*

**Why local max equals global max here:** By Part 1's invariant (`totalDistance = 6 * W + c_last`), any program containing a non-`'r'` color must step upward at least once, so `W <= n - 1`. Dropping a single wrap loses `-6`, which can never be recovered by a larger final color (`+5` max). With `W = n - 1` wraps, only one upward jump is allowed:

```text
0 = r = ... = r  <  v >= b >= g >= y >= o  (>= r?)
└── all 0s ───┘     └─── non-increasing ───┘
```

Putting all `'r'`s before the jump guarantees `c_last >= 1` instead of `0` — making `"rvbgyo"` order the **unique global maximum**.

---

## Complexity

Let `n` be the program length and `k = 6` be the fixed number of colors.

| Part | Time | Extra Space | Notes |
| --- | --- | --- | --- |
| Part 1 | `O(n)` | `O(1)` | Streams adjacent pairs lazily with `asSequence().zipWithNext { ... }` and `.mod(6)`. |
| Part 2 | `O(n log n)` | `O(n)` | Comparison sort via `sortedBy`. Counting the 6 frequencies drops this to `O(n)` time, and computing `dist(uniqueColorsInOrder) + 6 * duplicates` reaches `O(n)` time and `O(1)` space. |

---

## What Went Well

- **Unified the starting state by prepending `'r'`:** Turning `program` into `"r" + input.single()` made the initial move identical to every other transition and fixed the starting-`'r'` boundary case cleanly.
- **Lazy `O(1)`-space streaming:** Replaced intermediate `CharArray` / `List<String>` allocations and a memoization map with `asSequence().zipWithNext { from, to -> ... }`.
- **Spotted the Part 2 structural invariant:** Recognized that the greedy policy collapses into a single `"rvbgyo"` sort and composed it directly on top of `part1`.
- **Good algorithmic instinct:** Paused to question whether greedy (local max) truly guarantees the global max rather than trusting intuition blindly.

---

## What Could Be Better

### 1. Part 1 evolution — drop intermediate pair lists & unnecessary caching

Constructing 2-char `String` pairs with `mapIndexed` + `min` + `dropLast(1)` allocated `O(n)` memory, special-casing `program[0]` broke on programs starting with `'r'`, and caching `Pair<Char, Char>` in a `HashMap` cost more than recomputing a 6-char `indexOf` + `.mod(6)`.

```kotlin
// Before (initial pass — O(n) space, starting-'r' bug, Int sum before toLong)
val program = input.single().toCharArray()
val fromTos = program.mapIndexed { i, ch -> "$ch${program[min(program.size - 1, i + 1)]}" }
  .dropLast(1)
return waypoints.indexOf(program[0]) + fromTos.sumOf { ... }.toLong()

// After (refactored — O(1) space, handles 'r' start, Long accumulation)
val program = ("r" + input.single()).asSequence()
return program.zipWithNext { from, to ->
  if (from == to) waypoints.length
  else (waypoints.indexOf(to) - waypoints.indexOf(from)).mod(waypoints.length)
}.sumOf { it.toLong() }
```

### 2. Part 2 — work directly on `Char`, and consider `O(n)` counting for fixed alphabets

Converting every `Char` to a 1-char `String` allocated `n` extra strings. Working with `Char` directly simplified the sort, and for very large inputs a fixed 6-letter alphabet doesn't need comparison sorting at all:

```kotlin
// Refactored (clean O(n log n) sort on Char)
val order = "rvbgyo"
val newProgram = input.single().toList().sortedBy { order.indexOf(it) }.joinToString("")

// Alternative O(n) counting sort (reusing Day 1's groupingBy().eachCount())
val counts = input.single().groupingBy { it }.eachCount()
val newProgram = buildString {
  for (ch in "rvbgyo") repeat(counts[ch] ?: 0) { append(ch) }
}
```

---

## Kotlin Tidbits

- **`mod()` vs `%` (`rem()`):** `%` literally desugars to `rem()`, whose sign matches the **dividend** (`a`). `mod()` (floored modulo) matches the **divisor** (`b`), so for any positive `b` (cycle lengths, grid dimensions), `a.mod(b)` is always in `0 until b`.

| Expression | `a % b` / `a.rem(b)` | `a.mod(b)` |
| --- | --- | --- |
| Paired division | `/` (toward 0) | `floorDiv()` (toward −∞) |
| `7` and `6` | `1` | `1` |
| `-1` and `6` | **`-1`** | **`5`** |
| `-6` and `6` | `0` | `0` |
| `1` and `-6` | `1` | `-5` *(matches `b < 0`)* |

- **`zipWithNext()` vs `zipWithNext { a, b -> ... }`:**
  - Zero-arg `zipWithNext()` produces `Sequence<Pair<T, T>>` (allocates a `Pair` per step).
  - Two-arg `zipWithNext { from, to -> ... }` passes adjacent elements as two parameters directly — **no `Pair` allocation**.
- **`sum().toLong()` vs `sumOf { it.toLong() }`:** Calling `.sum()` on `Sequence<Int>` accumulates in 32-bit `Int` and only widens afterward. Returning `Long` inside `sumOf { it.toLong() }` selects the `Long` overload so accumulation stays 64-bit.
- **When caching slows you down:** Memoizing `(from, to)` in a `Map<Pair<Char, Char>, Int>` allocates a `Pair` and runs a hash lookup on every step — heavier than scanning a 6-char string and subtracting. When a fixed-domain cache *is* genuinely needed, index a primitive `IntArray` instead.
- **Direct model vs. math shortcut:** When two approaches have the same Big-O (like streaming steps vs. wrap counting), default to the direct domain model for clarity and adaptability to twists. Keep math invariants for proofs, bounds, or real Big-O wins.

---

## Gotchas to Remember

- **Starting-state boundary bug (`"roygbv"`):** Handling the first element separately (`waypoints.indexOf(program[0])`) returned `0` instead of `6` when the first instruction matched the starting color `'r'`. Unifying the initial state (`"r" + input`) removes the special case; test **all** prompt examples with `check(...)`.
- **Invariants & greedy skepticism:** An **invariant** is a property that stays true across every step or rearrangement. Before trusting a greedy local-max choice on an optimization problem, check whether the prompt prescribes the greedy rule or asks for the global optimum — try to break it on a tiny 3-item counterexample first, then prove why it holds.
- **`indexOf` returns `-1` silently:** Sorting with `order.indexOf(ch)` will quietly place unexpected characters before index `0` unless guarded with `require(idx >= 0)`.
