fun main() {
  fun part1(input: List<String>): Long {
    val program = ("r" + input.single()).asSequence()
    val waypoints = "roygbv"
    return program.zipWithNext { from, to ->
      if (from == to) {
        waypoints.length
      } else {
        (waypoints.indexOf(to) - waypoints.indexOf(from)).mod(waypoints.length)
      }
    }.sumOf { it.toLong() }
  }

  fun part2(input: List<String>): Long {
    val order = "rvbgyo"
    val newProgram = input.single().toList().sortedBy {
      order.indexOf(it)
    }.joinToString(separator = "")
    return part1(listOf(newProgram))
  }

// Read the sample input from the `src/Day02_test.txt` file.
  val testInput = readInput("Day02_test")
  part1(testInput).println()

// Read the input from the `srcÍ/Day02.txt` file.
  val input = readInput("Day02")
  part1(input).println()
  part2(input).println()
}
