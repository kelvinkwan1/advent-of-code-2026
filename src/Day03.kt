fun main() {
  fun part1(input: List<String>): Long {
    // index of '#' positions only.
    val hashesRows: List<List<Int>> = buildList<List<Int>> {
      input.forEach { row ->
        add(row.mapIndexed { x, ch -> if (ch == '#') x else -1 }.filter { it >= 0 })
      }
    }
    // Go from left to right, top to bottom. Get a top-left point (x1).
    // Only check forward to avoid duplicate
    // iterate through all # in the same row. then find the one same spacing in Y.
    var count = 0L
    hashesRows.forEachIndexed { y1, row ->
      row.forEachIndexed { xIndex, x1 ->
        // x1 is top-left. find all x2 (all the x after this position)
        val x2s = row.drop(xIndex + 1)
        // find and Test each side length
        x2s.forEach { x2 ->
          val length = x2 - x1
          // 2 more points to find. They are located in the bottom edge
          val y2 = y1 + length
          // prevent out of bound
          if (y2 < hashesRows.size) {
            if (hashesRows[y2].containsAll(listOf(x1, x2))) {
              count++
            }
          }
        }
      }
    }

    return count
  }

  fun part2(input: List<String>): Long {
    return 0L
  }

  // Read the sample input from the `src/Day03_test.txt` file.
  val testInput = readInput("Day03_test")
  part1(testInput).println()

  // Read the input from the `src/Day03.txt` file.
  val input = readInput("Day03")
  part1(input).println()
  part2(input).println()
}
