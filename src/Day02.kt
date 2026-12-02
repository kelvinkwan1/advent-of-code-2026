import kotlin.math.min

fun main() {
  fun part1(input: List<String>): Long {
    val program = input.single().toCharArray()
    val fromTos =
      program.mapIndexed { index, ch -> "$ch${program[min(program.size - 1, index + 1)]}" }
        .dropLast(1)
    val waypoints = "roygbv"
    val waypoints2 = waypoints.repeat(2)
    val distances = mutableMapOf<String, Int>() // fromTo, distance
    return waypoints.indexOf(program[0]) + fromTos.sumOf { fromTo ->
      distances.computeIfAbsent(fromTo) {
        val from = fromTo[0]
        val to = fromTo[1]
        if (from == to) {
          // transfer to self = full length
          waypoints.length
        } else {
          // distance between fromTo
          waypoints2.drop(waypoints.indexOf(from)).indexOf(to)
        }
      }
    }.toLong()
  }

  fun part2(input: List<String>): Long {
    return 0L
  }

  // Read the sample input from the `src/Day02_test.txt` file.
  val testInput = readInput("Day02_test")
  part1(testInput).println()

  // Read the input from the `srcÍ/Day02.txt` file.
  val input = readInput("Day02")
  part1(input).println()
  part2(input).println()
}
