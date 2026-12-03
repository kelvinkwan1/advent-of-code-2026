fun main() {
  fun part1(input: List<String>): Long {
    // index of '#' positions only.
    val hashesRows: List<List<Int>> = input.map { row -> row.indices.filter { row[it] == '#' } }
    // Go from left to right, top to bottom. Get a top-left point (x1).
    // Only check forward to avoid duplicate
    // iterate through all # in the same row. then find the one same spacing in Y.
    var count = 0L
    hashesRows.forEachIndexed { y1, row ->
      row.forEachIndexed { xIndex, x1 ->
        // x1 is top-left. find all x2 (all the x after this position)
        // find and Test each side length
        for (x2Index in xIndex + 1 until row.size) {
          val x2 = row[x2Index]
          val length = x2 - x1
          // 2 more points to find. They are located in the bottom edge
          val y2 = y1 + length
          // prevent out of bound. Early break also skip all meaningless condition checks as no square can be formed
          if (y2 >= input.size) break
          if (input[y2][x1] == '#' && input[y2][x2] == '#') {
            count++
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
