# Day 04 — Perilous Pier (String Periodicity with Wildcards & Short-Circuiting)

> **TL;DR:** Find the shortest repeating instruction sequence (minimum period) that reproduces a damaged barcode containing `?` wildcards — per line in Part 1, and across all lines joined into one giant barcode in Part 2 — by pruning candidate periods against position `0` and converging chunks with two-level early exit.
>
> **Tags:** `#strings` `#periodicity` `#wildcards` `#short-circuit` `#kotlin-stdlib`

---

## Visual Intuition

### The Wildcard Trap (Why Adjacent Checks Fail)

With `?` wildcards, compatibility is **not transitive**. Checking only adjacent repetitions (`line[i]` vs `line[i - p]`) gives false positives:

```text
Synthetic example: "r?b" at candidate period p = 1

  Adjacent check:  r == ? (ok),  ? == b (ok)  -> ❌ falsely accepts p = 1!
  Column / fold:   index 0 ('r') and index 2 ('b') share column 0 -> conflict!
```

To handle wildcards correctly, every **residue class** (column `0 .. p - 1` when the string is wrapped into rows of width `p`) must contain at most one distinct known color:

```text
Synthetic example: "r??b???g" (length 8)

Try p = 4 (width 4):             Try p = 5 (width 5):
  col:  0  1  2  3                 col:  0  1  2  3  4
        r  ?  ?  b                       r  ?  ?  b  ?
        ?  ?  ?  g                       ?  ?  g
                 ^                       ✓  ✓  ✓  ✓  ✓
        conflict (b != g) -> bail!       merged: "r?gb?" -> valid! (answer = 5)
```

### Two-Level Short-Circuit Flow

Because any valid period `p < N` requires `line[0]` and `line[p]` to be compatible (`0 ≡ p (mod p)`), incompatible indices can be pruned up front (`line.length` covers the `p = N` fallback). For each remaining candidate `p`, merging chunks stops immediately at both the character level and the chunk level:

```mermaid
flowchart LR
    A["Candidate p (1..N-1)"] -->|"line[0] compatible with line[p]"| B["Split via chunked(p)"]
    B --> C["convergeOrNull(next chunk)"]
    C -->|"First mismatch in buildString"| D["return null -> break -> next p"]
    C -->|"All chunks agree"| E["Return shortest period p"]
```

---

## Complexity

Let `N` = barcode length and `P` = shortest valid period (`1 <= P <= N`).

| Part | Time | Extra Space | Notes |
| --- | --- | --- | --- |
| Part 1 | `O(N * P)` per line (`O(N^2)` worst case) | `O(N)` | Refined from `O(N * P^2)` / `O(N^3)` by replacing `String +=` with `buildString` and adding early exit. |
| Part 2 | `O(N * P)` on joined barcode | `O(N)` | Scaling test (`N = 20,000`). Warm wall time dropped from **10.33s → ~0.85–1.0s** (almost all Gradle startup; tens of ms of Kotlin compute). |

> **Why even the initial `O(N^3)` draft survived Part 2 in ~10s:** Stopping at the first valid period `P ≈ N / 10` cut work by `(P / N)^2 ≈ 100×` (`O(N * P^2)` instead of `O(N^3)`), `potentialSizes` pruned ~28% of candidates, and temporary `< 2 KB` strings stayed hot inside Apple Silicon's L1 cache where JVM Compact Strings + SIMD `arraycopy` chewed through ~13.3 billion byte copies surprisingly fast. Had `P` been near `N`, the same `String +=` loop would have taken 15+ minutes.

---

## What Went Well

- **Wildcard propagation via convergence:** Folding chunks so known colors replace `?` in the accumulator naturally enforces agreement across all positions in a column, avoiding the non-transitivity bug.
- **Sound early pruning (`potentialSizes`):** Filtering `(1 until line.length)` by compatibility with `line[0]` never skips a valid period `p < N` (and the fallback handles `p = N`).
- **Making invalid states unrepresentable:** Replacing the `'-'` sentinel and `isValid` flag with `convergeOrNull(...): Barcode?` ensured a `Barcode` can never hold a corrupted pattern.
- **Zero-duplication Part 2:** Joining the lines and delegating straight to `part1` kept the solution tiny and symmetric.

---

## What Could Be Better

### 1. Evolution — `O(p^2)` string concatenation & sentinel `reduce` → `buildString` + early exit

The initial version built `newColors` with `+=` inside a loop (`O(p^2)` per merge), boxed characters via `line.toList()`, and used a `'-'` sentinel so `reduce` could keep running across all chunks:

```kotlin
// Before (O(N * P^2) time, sentinel '-', no early exit)
val potentialStarts =
  line.toList().indices.filter { line[0] == '?' || line[it] == '?' || line[it] == line[0] }
val potentialSizes = potentialStarts.map { it - 0 }.filter { it > 0 }
val windows = line.windowed(size = windowSize, step = windowSize, partialWindows = true)
val convergeBarcode = windows.map { Barcode(it) }.reduce { acc, b -> acc.converge(b) }
// inside converge: var newColors = ""; for (...) { newColors += ... }

// After (O(N * P) worst-case, two-level early exit, no sentinel)
val potentialSizes =
  (1 until line.length).filter { line[0] == '?' || line[it] == '?' || line[it] == line[0] }
val chunks = line.chunked(windowSize)
var convergeBarcode: Barcode? = Barcode(chunks[0])
for (i in 1 until chunks.size) {
  convergeBarcode = convergeBarcode?.convergeOrNull(Barcode(chunks[i]))
  if (convergeBarcode == null) break
}
return convergeBarcode?.length?.toLong() ?: continue
```

### 2. Optional next step — Zero-allocation column scan (`O(1)` extra space)

Even with early exit, `line.chunked(windowSize)` allocates all substrings up front before discovering a conflict on column 0. Because neither part needs the reconstructed `Barcode` string, a small `hasPeriod(line, period): Boolean` helper scanning `for (i in col until line.length step period)` directly on `line` eliminates all allocations and cuts Part 2 compute to `< 1 ms`.

| Approach | Worst-Case Time | Extra Space | Trade-off |
| --- | --- | --- | --- |
| Chunk-fold (`buildString` + early exit) | `O(N * P)` | `O(N)` | Keeps the `Barcode` domain model & reconstructed pattern |
| Direct column scan (`step period`) | `O(N * P)` (fast fail) | `O(1)` | Zero allocations, fastest for AoC-scale inputs |
| Conflict-distance sieve (bitsets / FFT) | `O(N^2 / 64)` or `O(N log N)` | `O(N)` | Overkill here, scales to `N >= 10^5` |

---

## Kotlin Tidbits

- **`buildString(capacity)` + non-local `return`:** Pre-sizes the backing `StringBuilder` to avoid `O(k^2)` `+=` copying. Because `buildString` is `inline`, `else -> return null` inside its lambda exits the enclosing function immediately.
- **`chunked(size)`:** Built-in stdlib shorthand for `windowed(size = n, step = n, partialWindows = true)`.
- **`getOrNull(i)`:** Safe bounds-checked indexing on `String`/`List`, ideal for handling trailing partial chunks cleanly inside a `when` expression.
- **`reduce` / `fold` vs `for` loop:** Use `reduce`/`fold` when every element must be visited; reach for a `for` loop (or a small helper with `return null`) as soon as you want early exit.
- **`Nothing` expressions with Elvis (`?:`):** `return convergeBarcode?.length?.toLong() ?: continue` works because `continue`, `break`, and `return` have type `Nothing` in Kotlin.
- **Avoid `line.toList()` just to get indices:** `String` already supports `line.indices` and `1 until line.length` directly without boxing every `Char` into a `List<Char>`.

---

## Gotchas to Remember

- **Wildcards break transitivity:** Comparing only neighbors (`s[i]` vs `s[i - p]`) misses conflicts separated by `?` (like `"r?b"`). Track the resolved color per residue class instead.
- **`String +=` in a loop is quietly `O(k^2)`:** Fast hardware and small L1-resident strings can disguise a cubic bottleneck on `P << N`, making it a ticking time bomb on harder inputs.
- **Beware `acc = expr ?: break`:** When `expr` returns `null`, `?: break` exits the loop *before* assigning `acc`, leaving `acc` holding its previous non-null value! Either assign first and check `if (acc == null) break`, use a labeled `continue@outer`, or extract a helper function with `?: return null`.
- **Safe calls (`?.`) skip the call, not the loop:** `acc = acc?.convergeOrNull(...)` avoids calling the method once `acc` is `null`, but the enclosing `for` loop still spins over remaining indices unless you explicitly `break` or `return`.
