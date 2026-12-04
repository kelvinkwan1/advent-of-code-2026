# Day 03 — Foggy Forest (2D Grid Geometry & Canonical Symmetry Breaking)

> **TL;DR:** Count 4-tree (`#`) squares on a 2D map — axis-aligned in Part 1, any rotation in Part 2 — by picking a **canonical starting edge** so every square is counted once with zero deduplication, then verifying the other two corners in `O(1)` using 90° integer vector rotation.
>
> **Tags:** `#2d-grid` `#geometry` `#symmetry-breaking` `#vector-rotation` `#kotlin-stdlib`

---

## Visual Intuition

### Part 1 — Top-Edge Anchor & Sorted Early `break`

Anchor every axis-aligned square by its top-left `(x1, y1)` and top-right `(x2, y1)` with `x2 > x1`. That fixes the side length `d = x2 - x1` and bottom row `y2 = y1 + d`. Because each row's `#` column indices are sorted ascending, the first `x2` that pushes `y2` past the bottom edge guarantees every later `x2` on that row is also out of bounds:

```text
Row y1:     .  #  .  #  .  #
               x1    x2    x2'
               |< d >|
               |     |
Row y1 + d: .  #  .  #  .  .   <- O(1) check: input[y2][x1] == '#' && input[y2][x2] == '#'
               |<--- d' --->|  <- if y1 + d' >= height, break!
```

### Part 2 — Canonical Leftmost-Lowest Anchor & 90° Vector Rotation

To include rotated squares without a deduplication `Set` or dividing by 4, anchor every square at its **leftmost** corner `p1 = (x1, y1)` (breaking ties on `x` by picking the **lower** corner with larger `y`), then pick the clockwise neighbor `p2 = (x2, y2)` strictly above and at the same column or right (`y2 < y1`, `x2 >= x1`):

- **Axis-aligned squares** have `x2 == x1` (vertical upward edge `p1 -> p2`).
- **Rotated squares** have `x2 > x1` (up-right edge `p1 -> p2`).
- Every square maps to **exactly one** `p1 -> p2` edge.

In screen coordinates (`x` right, `y` down), rotating any edge vector `(a, b)` by 90° clockwise produces `(-b, a)`:

```mermaid
flowchart LR
    E1["p1 to p2: (dx, dy)"] -->|"rot 90° CW"| E2["p2 to p3: (-dy, dx)"]
    E2 -->|"rot 90° CW"| E3["p3 to p4: (-dx, -dy)"]
    E3 -->|"rot 90° CW"| E4["p4 to p1: (dy, -dx)"]
```

Trace on a synthetic 5×5 grid with `p1 = (1, 3)` and `p2 = (2, 1)` (`dx = +1`, `dy = -2`):

```text
   x: 0  1  2  3  4
y=0:  .  .  .  .  .
y=1:  .  .  2  .  .    p2 = (2, 1)  <- upper-right (y2 < y1, x2 >= x1)
y=2:  .  .  .  .  3    p3 = (4, 2)  <- always the max x (x3 >= x4 > 0)
y=3:  .  1  .  .  .    p1 = (1, 3)  <- canonical anchor (leftmost, then lowest)
y=4:  .  .  .  4  .    p4 = (3, 4)  <- always the max y (y4 > y3 >= 0)
```

Because `x2 >= x1` and `y2 < y1`, none of `x3, y3, x4, y4` can go negative, and `x3 >= x4` while `y4 > y3` — so checking `x3 < width && y4 < height` covers all four coordinates at once.

---

## Complexity

Let `H` = grid height, `W` = grid width, `k` = average `#` per row, and `T` = total `#` count (`T = H * k <= H * W`).

| Part | Time | Extra Space | Notes |
| --- | --- | --- | --- |
| Part 1 | `O(H * k^2)` | `O(H * k)` | Capped by `O(H * W * min(H, W))` via early `break`. Refined down from `O(H * k^3)` by replacing `List.containsAll` with `O(1)` grid lookups. |
| Part 2 | `O(T^2)` | `O(T)` live | Worst-case `O(H^2 * W^2)` on dense grids. Current `point2s` list creates `O(T^2)` transient `Pair`/list garbage; direct nested loops make inner allocations `O(1)`. |

---

## What Went Well

- **Zero-deduplication canonicalization:** Both parts define a unique canonical edge per square, completely avoiding a `HashSet` of sorted 4-point tuples or dividing counts by 4.
- **Pure integer 90° rotation:** Computing `p3` and `p4` via `next = curr + rot90(curr - prev)` avoids floating-point math, trig, and rounding issues — and the mirrored formulas (`x3/y3` and `x4/y4`) stay visually obvious.
- **Sparse pre-indexing + `O(1)` grid checks:** Iterating only `#` column positions skips `.` cells when generating candidate edges, while `input[y][x] == '#'` checks the opposite corners in constant time.
- **Safe numeric & grid bounds:** Using `Long` for `count` prevents 32-bit overflow on large dense grids, and hoisting `height` and `width` handles rectangular grids cleanly.

---

## What Could Be Better

### 1. Part 1 evolution — `O(1)` corner lookup, zero-copy loop, and early `break`

The initial pass used `buildList` + `-1` sentinels, copied sublists with `row.drop(xIndex + 1)` on every `#`, and scanned `hashesRows[y2]` linearly with `containsAll(listOf(x1, x2))` (`O(k)` per pair + list allocation).

```kotlin
// Before (O(H * k^3) time, repeated tail copies & list allocations)
val hashesRows = buildList {
  input.forEach { row ->
    add(row.mapIndexed { x, ch -> if (ch == '#') x else -1 }.filter { it >= 0 })
  }
}
...
val x2s = row.drop(xIndex + 1)
x2s.forEach { x2 ->
  val y2 = y1 + (x2 - x1)
  if (y2 < hashesRows.size && hashesRows[y2].containsAll(listOf(x1, x2))) count++
}

// After (O(H * k^2) time, O(1) corner lookup, zero copies, early break)
val hashesRows = input.map { row -> row.indices.filter { row[it] == '#' } }
...
for (x2Index in xIndex + 1 until row.size) {
  val x2 = row[x2Index]
  val y2 = y1 + (x2 - x1)
  if (y2 >= input.size) break
  if (input[y2][x1] == '#' && input[y2][x2] == '#') count++
}
```

### 2. Part 2 — stream `p2` directly to skip `Pair` & intermediate list allocations

Building `point2s` with `r.filter { ... }.map { x2 to y2 }` allocates two temporary lists per row above `y1` and boxes every `(x2, y2)` into a `Pair<Int, Int>` for every `#`. Iterating directly avoids all inner allocations (and also enables an early `break`):

```kotlin
// Current (clear two-stage flow, allocates O(T^2) transient Pairs/lists)
val point2s = mutableListOf<Pair<Int, Int>>()
for (y2 in 0 until y1) {
  point2s.addAll(hashesRows[y2].filter { x2 -> x2 >= x1 }.map { x2 -> x2 to y2 })
}
point2s.forEach { (x2, y2) -> ... }

// Zero-allocation alternative
for (y2 in 0 until y1) {
  for (x2 in hashesRows[y2]) {
    if (x2 < x1) continue
    // compute x3, y3, x4, y4 and check bounds + '#'
  }
}
```

---

## Kotlin Tidbits

- **`row.indices.filter { row[it] == '#' }`:** Clean, sentinel-free idiom for collecting matching indices from a `String` in one pass (beats mapping misses to `-1` and filtering them out). When transforming non-index values and skipping misses, use `mapIndexedNotNull`.
- **`map` vs `buildList`:** Use `input.map { ... }` for 1-to-1 transforms; save `buildList { ... }` for loops that emit 0, 1, or multiple elements per iteration.
- **Avoid `drop(...)` inside nested loops:** `List.drop(k)` allocates and copies a new list every call. An indexed `for (j in i + 1 until list.size)` is zero-copy *and* unlocks `break` / `continue`.
- **`List<String>` is already an `O(1)` 2D grid:** Don't call `List.containsAll(listOf(x1, x2))` (`O(k)` scan + allocation) when `input[y][x] == '#'` already gives direct random access.
- **`forEachIndexed` is `inline`:** It compiles with zero lambda overhead — essentially the same speed as `for (i in list.indices)`. Choose `for` when you need `break`/`continue`, `forEachIndexed` when you want concise sequential iteration.

---

## Gotchas to Remember

- **Left-to-right `&&` order matters for bounds checks:** Writing `x3 < input[y3].length && ... && y4 < input.size` crashes on `input[y3]` (`ArrayList.get`) before `y4 < input.size` ever runs. Always place **all** bounds checks (`x3 < width && y4 < height`) *before* any `input[...]` indexing.
- **Never assume `width == height`:** Checking `x` coordinates against `input.size` passes by luck on square maps, then crashes (`W < H`) or silently skips valid answers (`W > H`) on rectangular ones. Always hoist `val height = input.size` and `val width = input[0].length`.
- **Don't apply the same step vector twice when turning corners:** Rotating `p1 -> p2` (`(dx, dy)`) by 90° gives `(-dy, +dx)` for `p2 -> p3`. Adding `(-dy, +dx)` again at `p3` walks straight in an L-shape instead of turning 90° to `(-dx, -dy)` for `p3 -> p4`!
- **Watch copy-paste & same-letter typos:** Easy traps encountered while refactoring included checking `input[y2][x1]` twice instead of `x1`/`x2`, writing `y2 - x1` instead of `y2 - y1` (producing negative coordinates), and leaving swapped `x`/`y` draft comments behind.
