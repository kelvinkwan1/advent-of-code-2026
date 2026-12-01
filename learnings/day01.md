# Day 01 — Dusty Shed (Frequency Counting & Top-K)

> **TL;DR:** Count how often each container ID appears in the list, then multiply the 3 most common IDs (Part 1) and the 3 least common IDs (Part 2).
>
> **Tags:** `#frequency-map` `#top-k` `#sorting` `#kotlin-stdlib`

---

## Visual Intuition

Both parts run the exact same frequency-counting pipeline and pick opposite ends of the sorted counts:

```mermaid
flowchart LR
    Input["Raw ID lines"] --> Group["groupingBy { it.toLong() } (lazy recipe)"]
    Group --> Counts["eachCount() → Map of ID to count"]
    Counts --> P1["Part 1: sortedByDescending + take(3)"]
    Counts --> P2["Part 2: sortedBy + take(3)"]
    P1 --> Prod1["Multiply 3 IDs"]
    P2 --> Prod2["Multiply 3 IDs"]
```

Using a tiny synthetic input (`A, B, A, C, A, B`), notice how `groupingBy { ... }.eachCount()` works in **one pass** without ever building bucket lists:

```text
val g = listOf("A", "B", "A", "C", "A", "B").groupingBy { it }

  ┌──────────────────────────────────────┐
  │       Grouping object (lazy!)        │   No map or lists allocated yet.
  │  1. sourceIterator() -> input list   │   Just holds two tiny functions.
  │  2. keyOf(item)      -> item         │
  └──────────────────┬───────────────────┘
                     │  triggered by .eachCount()
                     ▼
    "A" -> {A: 1}
    "B" -> {A: 1, B: 1}
    "A" -> {A: 2, B: 1}
    "C" -> {A: 2, B: 1, C: 1}
    "A" -> {A: 3, B: 1, C: 1}
    "B" -> {A: 3, B: 2, C: 1}
```

And once sorted ascending by count, Part 1 and Part 2 are literally the two ends of the same list:

```text
[ least #1, least #2, least #3,  ...,  most #3, most #2, most #1 ]
  ◄──────── take(3) ────────►          ◄────── takeLast(3) ─────►
            (Part 2)                            (Part 1)
```

---

## Complexity

Let `n` be the number of lines and `u` be the number of unique IDs (`u ≤ n`).

| Part | Time | Space | Notes |
| --- | --- | --- | --- |
| Part 1 | `O(n + u log u)` | `O(u)` | Frequency map `O(n)` + full sort `O(u log u)`. For huge `u` and small `k`, a size-`k` min-heap gives `O(n + u log k)` or bucket sort gives `O(n)`. |
| Part 2 | `O(n + u log u)` | `O(u)` | Identical pipeline sorted ascending instead of descending. |

---

## What Went Well

- **Reached for `groupingBy { ... }.eachCount()` first:** One-pass counting with `O(u)` peak memory instead of allocating temporary `ArrayList`s per key.
- **Direct parsing in the key selector:** `input.groupingBy { it.toLong() }.eachCount()` avoids creating an extra `List<Long>` via `input.map { it.toLong() }`.
- **Clean functional pipeline:** Because Part 1 was modeled cleanly, Part 2 was a single-word change (`sortedByDescending` → `sortedBy`).

---

## What Could Be Better

### 1. `sortedByDescending` + `take(3)` instead of `sortedBy().reversed().subList(0, 3)`

`sortedBy { it.value }.reversed()` allocates a full sorted list and then copies the entire list a second time just to reverse it. `take(3)` is also safer than `subList(0, 3)`, which throws `IndexOutOfBoundsException` if there are fewer than 3 unique entries.

```kotlin
// Before (initial Part 1 pass)
val map: Map<String, Int> = input.groupingBy { it }.eachCount()
return map.entries.sortedBy { it.value }.reversed().subList(0, 3)
  .map { it.key.toInt() }.reduce { a, b -> a * b }

// After (refactored)
val map: Map<Long, Int> = input.groupingBy { it.toLong() }.eachCount()
return map.entries.sortedByDescending { it.value }.take(3)
  .map { it.key }.reduce { a, b -> a * b }
```

### 2. Return `Long` and use `fold(1L)` for product aggregations

Multiplying in `Long` and converting back with `.toInt()` at the end still loses 64-bit overflow protection. Using `fold(1L)` with `Map.Entry` destructuring `(id, _)` also skips the intermediate `.map { it.key }` list and stays safe on empty collections.

```kotlin
// Before
fun part1(input: List<String>): Int {
  val map: Map<Long, Int> = input.groupingBy { it.toLong() }.eachCount()
  return map.entries.sortedByDescending { it.value }.take(3).map { it.key }
    .reduce { a, b -> a * b }.toInt()
}

// After
fun part1(input: List<String>): Long =
  input.groupingBy { it.toLong() }.eachCount().entries
    .sortedByDescending { it.value }
    .take(3)
    .fold(1L) { product, (id, _) -> product * id }
```

---

## Kotlin Tidbits

- **`groupingBy { }.eachCount()` vs `groupBy { }.mapValues { it.value.size }`**:
  - `groupBy` is **eager** — it copies all `n` elements into `u` `ArrayList`s (`O(n)` peak memory), then `mapValues` allocates a second map and discards those lists. Use `groupBy` only when you actually need the grouped items.
  - `groupingBy` is a **lazy** two-method recipe (`sourceIterator` + `keyOf`). Terminal ops like `eachCount()` and `fold(init)` scan the input once with `O(u)` memory.
- **`reduce` vs `fold`**:
  - **`reduce`** has **no initial value** — it starts with `list[0]` as the accumulator and begins calling the lambda at `list[1]`. On a 1-item list `[57]`, the lambda never runs and it returns `57`; on an empty list `[]`, it throws `UnsupportedOperationException` (use `reduceOrNull` if emptiness is possible).
  - **`fold(initial)`** starts at your explicit identity value (`0` for sum, `1L` for product, `""` for strings), runs on every item, handles empty lists safely, and **can accumulate into a different type** than the input elements (e.g., `Map.Entry` → `Long`, or `String` → `Int`).
- **`sortedByDescending` & `take` / `takeLast`**: Sort directly in descending order without an extra `.reversed()` copy, and slice safely from either end of a list.

| Function | Initial value | 1-item `[57]` | Empty `[]` | Can change type? |
| --- | --- | --- | --- | --- |
| `reduce` | None (`list[0]`) | `57` (lambda not called) | Throws exception | No |
| `reduceOrNull` | None (`list[0]`) | `57` (lambda not called) | `null` | No |
| `fold(init)` | Explicit (`init`) | Calls `op(init, 57)` | `init` | Yes |

---

## Gotchas to Remember

- **Silent 32-bit `Int` overflow on products:** Multiplying three `Int` values overflows `Int.MAX_VALUE` (`2,147,483,647`) as soon as inputs exceed `~1,290`. Keep the return type as `Long` instead of casting back with `.toInt()`.
- **`reduce` crashes on empty collections:** Reach for `fold(identity)` whenever you have a natural starting value like `0` or `1L`.
- **`subList(0, k)` vs `take(k)`:** `subList` crashes if `size < k` and retains a view into the full backing list; prefer `take(k)` for safe slicing.
