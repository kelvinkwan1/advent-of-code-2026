fun main() {
  fun part1(input: List<String>): Long {
    return buildSet {
      val buttons = listOf("") + input.single().replace("[\\[\\]]".toRegex(), "").split(" ")
      for (i in buttons.indices) {
        for (j in buttons.indices) {
          for (k in buttons.indices) {
            add(0L.operation(buttons[i]).operation(buttons[j]).operation(buttons[k]))
          }
        }
      }
    }.sum()
  }

  fun part2(input: List<String>): Long {
    return 0L
  }

  // Read the sample input from the `src/Day05_test.txt` file.
  val testInput = readInput("Day05_test")
  part1(testInput).println()

  // Read the input from the `src/Day05.txt` file.
  val input = readInput("Day05")
  part1(input).println()
  part2(input).println()
}

val arith = listOf('+', '-', '*', '/')

fun Long.operation(button: String): Long {
  return when {
    button == "" -> this // no button pushed
    button[0] == '+' -> this + button.drop(1).toLong()
    button[0] == '-' -> this - button.drop(1).toLong()
    button[0] == '*' -> this * button.drop(1).toLong()
    button[0] == '/' -> this / button.drop(1).toLong()
    button.length == 1 -> (this.toString() + button).toLong()
    button.contains("->") -> {
      val (from, to) = button.split("->")
      this.toString().replace(from, to).toLong()
    }

    button == "oct" -> "%o".format(this).toLong()
    button == "bksp" -> if (this < 10) 0L else this.toString().dropLast(1).toLong()
    else -> error("unknown op")
  }
}
