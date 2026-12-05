# Day 05 — Rhythmic Factory (Implicit-Graph BFS & Parse-Once Closures)

> **TL;DR:** Find every distinct number reachable from `0` using custom "fancy microwave" buttons — within at most 3 presses in Part 1, and within any number of presses capped at 4 digits (`0..9999`) in Part 2 — by compiling button tokens once into `(Long) -> Long` closures and exploring the implicit state graph with layered BFS.
>
> **Tags:** `#bfs` `#implicit-graph` `#closures` `#state-deduplication` `#kotlin-stdlib`

---

## Visual Intuition

### Implicit-Graph BFS (Why No `(number, op)` Map Is Needed)

Think of the screen values as **nodes** and the parsed button list as a **neighbor generator**:

- **Nodes:** numbers displayed on the screen (`Long`).
- **Edges:** generated on the fly by applying each button to a node.

Because the first time you visit a number `x` you apply **every** button to it, any later path landing on `x` can be skipped immediately—all of its neighbors were already discovered at an earlier press count. That means the only memory needed is two `Set<Long>` collections (`visited` and the current `pending`/`frontier` wave), not a map of `(number, operation)` pairs.

```mermaid
flowchart LR
  N0["0 (Wave 0)"] -->|"+2"| N2["2 (Wave 1)"]
  N2 -->|"+2 or *2"| N4["4 (Wave 2)"]
  N4 -->|"+2"| N6["6 (Wave 3)"]
  N4 -->|"*2"| N8["8 (Wave 3)"]
```

Tiny synthetic trace with buttons `[+2]` and `[*2]`, up to 3 presses:

| Press | Expand `pending` | Generated neighbors | Added to next `pending` (new) | `visited` after step |
| --- | --- | --- | --- | --- |
| Start | — | — | `{0}` | `{0}` |
| 1 | `{0}` | `0+2=2`, `0*2=0` (seen) | `{2}` | `{0, 2}` |
| 2 | `{2}` | `2+2=4`, `2*2=4` (dup) | `{4}` | `{0, 2, 4}` |
| 3 | `{4}` | `4+2=6`, `4*2=8` | `{6, 8}` | `{0, 2, 4, 6, 8}` |

### Mark-on-Discover vs. Mark-on-Expand

Marking `visited` when **expanding** a wave instead of when **discovering** neighbors creates an off-by-one and wastes work expanding the largest (final) wave:

```text
Mark on EXPAND (needs repeat(4)):
  iter 1: visit Wave 0 -> build Wave 1
  iter 2: visit Wave 1 -> build Wave 2
  iter 3: visit Wave 2 -> build Wave 3
  iter 4: visit Wave 3 -> build Wave 4  <-- largest layer, computed & thrown away!

Mark on DISCOVER (exact repeat(3), seed visited = {0}):
  iter 1: expand Wave 0 -> visit & queue Wave 1
  iter 2: expand Wave 1 -> visit & queue Wave 2
  iter 3: expand Wave 2 -> visit & queue Wave 3  <-- stops cleanly, zero Wave 4 work!
```

---

## Complexity

Let `B` = number of buttons, `K` = press limit (`3` in Part 1), and `R` = number of distinct reachable numbers (`R <= 10,000` in Part 2).

| Approach | Time | Space | Notes |
| --- | --- | --- | --- |
| Part 1 (triple loop + `""` no-op) | `O(K * (B + 1)^K)` | `O(R)` | Short for fixed `K = 3`, but expands duplicate paths and hardcodes depth. |
| Part 1 (`part1Bfs`) | `O(R * B)` | `O(R)` | Expands each node in waves `0..K-1` once; no `""` no-op button needed. |
| Part 2 (unbounded BFS, `< 10_000`) | `O(R * B)` | `O(R)` | `R <= 10,000`, so the search is guaranteed to terminate quickly. |

> **Operation caching vs. state deduplication:** Memoizing a single button call `(value, btn) -> result` in a `Map` only shaves constant-factor work—the outer loop is still `O((B + 1)^K)`. Deduplicating **states** (`visited`) across presses collapses the exponential tree into a graph (`O(R * B)`), which is the same principle behind bottom-up DP by step count.

---

## What Went Well

- **Refining Part 1 to BFS paid off directly in Part 2:** Once `part1Bfs` used a `visited` + `pending` frontier, Part 2 only needed replacing `repeat(3)` with `while (pending.isNotEmpty())` and adding a 4-digit bound (`next < 10000`).
- **Parse-once closures (`String.toButtonOp()`):** Converting each button string into a `(Long) -> Long` function once up front separated input parsing (`this` = token) from state transitions (`screen` = current `Long`) and kept the BFS loop clean.
- **Exact short-circuit guard order:** `if (next < 10000 && visited.add(next))` checks the 4-digit limit *before* mutating `visited`, preventing out-of-range values from polluting the final sum.
- **Clean modeling of the 4-digit safety rule:** Because exceeding 4 digits "does nothing" (leaving `p` unchanged, which is already in `visited`), simply skipping `next >= 10000` is exact.
- **Fail-fast unknown-op guard:** Ending `toButtonOp()` with `else -> error("unknown op")` turns simplifying input assumptions (like single-digit `[A]`) into loud failures rather than silent wrong answers.

---

## What Could Be Better

### 1. Evolution — Re-parsing nested loops & `repeat(4)` → Parse-once closures & exact BFS

```kotlin
// Before (re-parses button strings on every press; hardcoded depth 3)
val buttons = listOf("") + input.single().replace("[\\[\\]]".toRegex(), "").split(" ")
for (i in buttons.indices)
  for (j in buttons.indices)
    for (k in buttons.indices)
      add(0L.operation(buttons[i]).operation(buttons[j]).operation(buttons[k]))

// After (buttons parsed once into closures; exact mark-on-discover BFS)
val visited = mutableSetOf(0L)
var pending = setOf(0L)
val buttons = input.single().replace("[\\[\\]]".toRegex(), "").split(" ").map { it.toButtonOp() }
while (pending.isNotEmpty()) { // or repeat(3) for Part 1
  pending = buildSet {
    for (p in pending) {
      for (b in buttons) {
        val next = b(p)
        if (next < 10000 && visited.add(next)) add(next)
      }
    }
  }
}
```

### 2. Small stdlib & DRY refinements to keep in mind

- **Faster/simpler button ops:** `it.toString(8).toLong()` avoids `java.util.Formatter` overhead from `"%o".format(it)`, `it / 10` replaces string-slicing for `bksp`, `all { it.isDigit() }` handles multi-digit `[A]` tokens, and `removeSurrounding("[", "]")` unwraps brackets without compiling a regex.
- **Shared BFS helper & sample checks:** Both BFS parts share the same loop parameterized by `maxPresses` and `maxValue`, and `check(part2(testInput) == 35332647L)` turns sample prints into automatic regression tests.
- **Alternative traversals for Part 2:** Since Part 2 has no press limit (pure reachability), any traversal works:

| Traversal | Depth tracking | Allocation profile | Best fit |
| --- | --- | --- | --- |
| **Layered `Set` BFS** *(used)* | Built-in (`repeat(k)`) | New frontier `Set` per wave | Reusing one structure across Part 1 (depth-capped) & Part 2 |
| **Single `ArrayDeque` BFS / DFS** | Needs `(node, depth)` pairs | Single queue/stack | Pure reachability without wave boundaries |
| **`ArrayDeque` + `BooleanArray(10_000)`** | Same as above | Zero `Long` boxing / hashing | Tight loops over small bounded integer ranges (`0..9999`) |

---

## Kotlin Tidbits

- **`MutableSet.add(x)` returns `Boolean`:** `if (visited.add(next)) add(next)` checks *"is this brand new?"* and records it in a single hash lookup.
- **Closures capture parse-time locals:** Declaring `val n = drop(1).toLong()` *before* `return { screen -> screen * n }` parses `n` once and reuses it on every call.
- **Left-to-right function chaining & references:** `0L.let(b1).let(b2).let(b3)` reads in press order (alternative to `b3(b2(b1(0L)))`), and `.map(String::toButtonOp)` is shorthand for `.map { it.toButtonOp() }`.
- **`all { it.isDigit() }` & `removeSurrounding("[", "]")`:** Readable, regex-free string validation and unwrapping.
- **`Long.toString(8)` & integer `/ 10`:** Pure-Kotlin radix conversion and allocation-free rightmost-digit removal for non-negative integers.
- **`fun interface` (SAM):** `fun interface ButtonOp { operator fun invoke(screen: Long): Long }` gives function types a domain name and sidesteps `when`-branch lambda brace ambiguity.
- **Acronym casing in Kotlin:** Multi-letter acronyms use camelCase (`part1Bfs()`, not `part1_graph()` or `part1BFS()`).

---

## Gotchas to Remember

- **`condition -> { ... }` in a `when` is always a code block, never a lambda:** Writing `this == "" -> { it }` fails to compile because Kotlin parses `{ ... }` as a branch block. Use `return { it }`, double braces `{ { it } }`, parentheses `({ it })`, or a `fun interface` (`ButtonOp { it }`).
- **A `{ ... }` on the line after a function call is parsed as a trailing lambda:** Putting `{ ... }` directly beneath `val (from, to) = split("->")` makes Kotlin try to pass the lambda *to* `split("->")`. Start the line with `return { ... }` or a `fun interface` constructor to break the attachment.
- **No parentheses around a single lambda parameter:** `{ (value: Long) -> ... }` means destructuring; write `{ value -> ... }` or `{ it }`.
- **Anything inside `{ ... }` runs on every call, not at parse time:** Putting `this.drop(1).toLong()` inside the returned lambda silently defeats parse-once optimization—hoist parsed values into `val`s *outside* the lambda.
- **Short-circuit order matters with side effects:** `next < 10000 && visited.add(next)` is safe; flipping it to `visited.add(next) && next < 10000` would insert invalid values into `visited`!
- **Mark `visited` on discover, not on expand:** Marking on expand in depth-bounded BFS causes off-by-one loops (`repeat(K + 1)`) and wastes time generating an unused final frontier.
