fun main() {
  fun part1(input: List<String>): Int {
    val map: Map<String, Int> = input.groupingBy { it }.eachCount()
    return map.entries.sortedBy { it.value }.reversed().subList(0, 3).map { it.key.toInt() }
      .reduce { a, b -> a * b }
  }

  fun part2(input: List<String>): Int {
    return input.size
  }

  // Or read a large test input from the `src/Day01_test.txt` file:
  val testInput = readInput("Day01_test")
  part1(testInput).println()

  // Read the input from the `src/Day01.txt` file.
  val input = readInput("Day01")
  part1(input).println()
  part2(input).println()
}
