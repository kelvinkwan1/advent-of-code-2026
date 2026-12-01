fun main() {
  fun part1(input: List<String>): Int {
    val map: Map<Long, Int> = input.groupingBy { it.toLong() }.eachCount()
    return map.entries.sortedByDescending { it.value }.take(3).map { it.key }
      .reduce { a, b -> a * b }.toInt()
  }

  fun part2(input: List<String>): Int {
    val map: Map<Long, Int> = input.groupingBy { it.toLong() }.eachCount()
    return map.entries.sortedBy { it.value }.take(3).map { it.key }
      .reduce { a, b -> a * b }.toInt()
  }

  // Or read a large test input from the `src/Day01_test.txt` file:
  val testInput = readInput("Day01_test")
  part1(testInput).println()

  // Read the input from the `src/Day01.txt` file.
  val input = readInput("Day01")
  part1(input).println()
  part2(input).println()
}
