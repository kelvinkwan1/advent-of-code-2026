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
    // index of '#' positions only.
    val hashesRows: List<List<Int>> = input.map { row -> row.indices.filter { row[it] == '#' } }
    // Go from left to right, top to bottom. Get a top-left point (x1).
    // Only check forward to avoid duplicate
    // iterate through all # in the same row. then find the one same spacing in Y.
    var count = 0L
    hashesRows.forEachIndexed { y1, row ->
      row.forEachIndexed { xIndex, x1 ->
        // find a point, then check all points at the top right area, including same y, but excluding same x
        // then the point (x1,y1) of the square. x1 is the left-most x from the square. if there is 2 x that has have value, then the y1 has a larger y (lower). then go clockwise
        // if all 4 points are '#', (x1,y1) -> (x2,y2) -> (x3,y3) -> (x4,y4) are all '#', then this is a square
        // once we located the (x1,y1), then we can test all the '#' in the area (x2,y2) and get the displacement. then can compute (x3,y3) then (x4,y4)

        // now we have point x1,y1. iterate through all top right area with '#'. Get all potential point 2
        val point2s = mutableListOf<Pair<Int, Int>>()
        for (y2 in 0 until y1) {
          val r = hashesRows[y2]
          point2s.addAll(r.filter { x2 -> x2 >= x1 }.map { x2 -> x2 to y2 })
        }

        // for each point 2, check point 3 and point 4 (using while true until it go back to point 1
        point2s.forEach { (x2, y2) ->
          // rotate the displacement 90 degree => if the displacement is a,b , then add -b,a to point 2, it becomes point 3
          val x3 = x2 - (y2 - y1)
          val y3 = y2 + (x2 - x1)
          val x4 = x3 - (y3 - y2)
          val y4 = y3 + (x3 - x2)

          if (maxOf(x3, y3, x4, y4) >= input.size) {
            // Out of bound. do nothing to skip.
          } else if (input[y3][x3] == '#' && input[y4][x4] == '#') {
            // point 3 and point 4 are also '#'. so this is a square
            count++
          }
        }
      }
    }

    return count
  }

  // Read the sample input from the `src/Day03_test.txt` file.
  val testInput = readInput("Day03_test")
  part1(testInput).println()

  // Read the input from the `src/Day03.txt` file.
  val input = readInput("Day03")
  part1(input).println()
  part2(input).println()
}
