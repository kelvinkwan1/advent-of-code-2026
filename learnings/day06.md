# Day 06 — Obscured Airfield (Grid Graphs, Perimeter Cycles & Manhattan Geometry)

> **TL;DR:** Reconstruct structure from an unlabeled orthogonal square grid graph: Part 1 (solved) locates the center light by classifying boundary nodes by degree (`2` = corners, `3` = edges, `4` = interior), walking the perimeter cycle to find two opposite midpoints, and meeting in the middle with dual BFS. Part 2 (captured blueprint) untangles every light into pretend `(r, c)` coordinates using BFS distances from two adjacent corners, then tests the 8 square orientations plus an anchor shift.
>
> **Tags:** `#bfs` `#grid-graph` `#manhattan-geometry` `#symmetries` `#kotlin-stdlib`

---

## Visual Intuition

### 1. Grid Graph Degree Classification & Part 1 Approaches

Even when IDs are scrambled, orthogonal grid structure leaks through **node degree** (number of neighbors):

```text
2 -- 3 -- 3 -- 3 -- 2      2 = corner (4 total)
|    |    |    |    |
3 -- 4 -- 4 -- 4 -- 3      3 = edge (4 * (N - 2) total)
|    |    |    |    |
3 -- 4 -- 4 -- 4 -- 3      4 = interior
|    |    |    |    |
3 -- 4 -- 4 -- 4 -- 3      Steps between corners:
|    |    |    |    |        edgeLength = sqrt(V) - 1
2 -- 3 -- 3 -- 3 -- 2
```

```mermaid
flowchart LR
    A["Parse Bidirectional Graph"] --> B["Classify Boundary (degree < 4)"]
    B --> C["Walk Perimeter Cycle (O(P))"]
    C --> D["Pick Opposite Midpoints"]
    D --> E["Dual Mark-on-Enqueue BFS -> Center"]
```

Three $O(V)$ ways to find the center of an odd $N \times N$ grid ($V = N^2$):

| Approach | How It Works | Nodes Visited | Trade-off |
| --- | --- | --- | --- |
| **Opposite-Midpoint Dual BFS** *(used)* | Walk perimeter cycle, pick midpoints `edgeLength / 2` apart by `2 * edgeLength`, run two BFS waves until they intersect. | **~0.5 V** *(fewest)* | Needs perimeter walk + two separate `visited` sets. |
| **Multi-Source BFS ("Onion Peeling")** | Seed one `frontier` & `visited` with all boundary lights (`degree < 4`); peel inward `while (frontier.size > 1)`. | **1.0 V** | Shortest & cleanest (~10 lines); no perimeter walk or `edgeLength` math. |
| **Two Adjacent Corners** | Run BFS from corner `C1` and adjacent corner `C2` (`dist1[C2] == edgeLength`); center is the unique node at distance `edgeLength` from both. | **1.0 V** | Simple, and `(d1, d2)` recovers full `(r, c)` grid coordinates too. |

---

### 2. Why Grid BFS Explodes When Marking `visited` Too Late

In a 2D grid, multiple cells in wave `d` share neighbors in wave `d + 1`. If you use a `List` frontier and only add nodes to `visited` when **expanding** them on the next iteration (instead of when **enqueuing** them), duplicate entries multiply like Pascal's triangle ($O(2^d)$):

```text
Wave 0:           P=(0,3)
Wave 1:           (1,3)                         size = 1
Wave 2:     (1,2) (2,3) (1,4)                   size = 3
Wave 3: (1,1) (2,2)x2 (3,3) (2,4)x2 (1,5)       size = 7  (should be 5!)
Wave 4: (2,1)x3 (3,2)x3 (4,3) (3,4)x3 (2,5)x3   size = 13 (should be 5!)
```

Marking `visited.add(adjId)` **at enqueue time** ensures every neighbor enters the next wave at most once.

---

### 3. Why Manhattan 3-Point Trilateration Ties (Diamonds vs. Circles)

Unlike Euclidean GPS where 3 curved circles meet at 1 point, Manhattan distance (`|dx| + |dy| = d`) forms **45° diamonds**. Flat 45° edges from three non-collinear anchors can overlap along an entire diagonal segment:

```text
  x: 0  1  2  3  4
y=0: A  B  .  .  .
y=1: .  .  .  *  .    All three '*' cells — (3,1), (2,2), (1,3) —
y=2: .  .  *  .  .    share the exact same Manhattan distances:
y=3: .  *  .  .  .      d(A) = 4,  d(B) = 3,  d(C) = 4
y=4: .  .  .  .  C
```

By contrast, BFS waves from **two adjacent corners** `C1 = (0, 0)` and `C2 = (0, edgeLength)` form perpendicular `/` and `\` diagonals (`d1 = r + c` and `d2 = r + edgeLength - c`), which always intersect at **1 unique point**:

```text
r = (d1 + d2 - edgeLength) / 2
c = d1 - r
```

---

### 4. Part 2 Blueprint (Untangle First, Then Test 8 Orientations)

1. **Untangle locally:** Pick *any* corner `C1` and an adjacent corner `C2` (`dist1[C2] == edgeLength`), run 2 BFS passes, and map lights `1`, `2`, `3`, and target `2026` to pretend `(r, c)`.
2. **Align via 8 symmetries + subtraction:** Loop over the **8** square dihedral orientations `(±r, ±c)` and `(±c, ±r)`. For each, anchor Light `1` by subtraction (`dx = target1.x - tx1`, `dy = target1.y - ty1` — no coordinate search needed!), check whether Lights `2` and `3` land on their targets, and apply the winning transform + shift to `2026`.

---

## Complexity

Let $V = N^2$ be the number of lights and $P = 4(N - 1) = O(\sqrt{V})$ be the perimeter length.

| Part | Time | Space | Notes |
| --- | --- | --- | --- |
| Part 1 (used) | `O(V)` | `O(V)` | `O(V)` parse; `O(P)` perimeter walk using `!= prev` + `while (next != corners[0])`; dual BFS visits `~0.5 V` nodes. |
| Part 2 (blueprint) | `O(V)` | `O(V)` | Two BFS traversals (`O(V)`) + `O(1)` loop over 8 orientations. |

---

## What Went Well

- **Degree-based boundary detection:** Using neighbor counts (`2` for corners, `3` for edges, `4` for interior) cleanly separated the grid frame without guessing coordinates.
- **$O(P)$ perimeter cycle walk:** Replacing `lights[it] !in paths` with `lights[it] != prev` plus `while (next != corners[0])` turned an $O(P^2)$ list scan into a linear walk.
- **Fast falsification in Part 2:** Testing the 3-distance Manhattan intersection hypothesis early exposed the multi-node tie immediately, pointing straight to the two-corner untangling approach.

---

## What Could Be Better

### 1. Mark `visited` on enqueue and keep two `visited` sets for meet-in-the-middle

In dual BFS, a single shared `visited` set causes whichever wave runs first to claim the meeting node so `list1.intersect(list2)` never finds it; separate sets (`visited1`, `visited2`) are required here, and marking at enqueue prevents exponential blowup.

```kotlin
// Before (marks visited one iteration too late -> exponential duplicates)
visited2.addAll(list2.map { it.id })
list2 = buildList {
  list2.forEach { it.adjacents.filter { id -> id !in visited2 }.forEach { ... } }
}

// After (marks visited immediately upon discovery)
list2 = buildList {
  list2.forEach {
    it.adjacents.forEach { id ->
      val a = requireNotNull(lights[id])
      if (visited2.add(a.id)) add(a)
    }
  }
}
```

### 2. Multi-Source BFS ("Onion Peeling") simplifies Part 1

If you only need the center node (not the midpoint coordinates), peeling inward from all `adjacents.size < 4` nodes at once removes the perimeter walk and midpoint index math:

```kotlin
var frontier = lights.values.filter { it.adjacents.size < 4 }
val visited = frontier.mapTo(mutableSetOf()) { it.id }
while (frontier.size > 1) {
  frontier = buildList {
    for (light in frontier) {
      for (adjId in light.adjacents) {
        if (visited.add(adjId)) add(requireNotNull(lights[adjId]))
      }
    }
  }
}
return frontier.single().id.toLong()
```

### 3. `Map<Int, MutableSet<Int>>` vs. `class Light`

`Light` relies on reference equality (`lights[it]`) because it doesn't override `equals`/`hashCode`, which is safe here while `lights` is the single source of truth — and **much safer than making `Light` a `data class`**, since `data class` signals an immutable value and `.copy()` silently drops body properties like `adjacents`. For pure ID-and-neighbors graphs, `Map<Int, MutableSet<Int>>` avoids wrapping `Int` IDs altogether.

---

## Kotlin Tidbits

- **Destructuring `split()`:** `val (idStr, adjStr) = line.split("-")` replaces `first()` + `drop(1).single()`.
- **`.first()` over `.toList()[0]`:** Reads the first element of a `Set` without allocating a temporary `List`.
- **`.single { predicate }` over `.filter { predicate }.single()`:** Finds the unique matching element in one pass without building an intermediate list.
- **`mapTo(mutableSetOf()) { ... }`:** Maps directly into a `MutableSet` in a single allocation.
- **`val` for mutable collections:** `val adjacents = mutableSetOf<Int>()` keeps the reference immutable even though its contents change.

---

## Gotchas to Remember

- **Mark `visited` on enqueue, not on expand:** On grids, multiple shortest paths to the same cell cause un-deduplicated waves to grow like Pascal's triangle ($O(2^d)$).
- **Don't share `visited` in meet-in-the-middle `intersect`:** Sharing one `Set` lets wave 1 claim the center first, so wave 2 skips it and `intersect` stays empty.
- **Cycle walk termination:** Replacing `!in paths` with `!= prev` stops backtracking, which removes the cycle's natural stop condition — you must add `while (next != start)` or it loops forever.
- **Fencepost off-by-one:** On an $N \times N$ grid, $\sqrt{V} = N$ is the number of *lights* per side, whereas the *step distance* between adjacent corners is $\text{edgeLength} = \sqrt{V} - 1$.
- **Manhattan diamonds vs. Euclidean circles:** Three non-collinear Manhattan distance constraints can still tie along a shared 45° diagonal edge.
