fun main() {
  fun part1(input: List<String>): Long {
    return buildSet {
      val buttons = (listOf("") + input.single().replace("[\\[\\]]".toRegex(), "")
        .split(" ")).map { it.toButtonOp() }
      for (b1 in buttons) {
        for (b2 in buttons) {
          for (b3 in buttons) {
            add(0L.let(b1).let(b2).let(b3))
          }
        }
      }
    }.sum()
  }

  fun part1Bfs(input: List<String>): Long {
    val visited = mutableSetOf(0L)
    var pending: Set<Long> = setOf(0L)
    val buttons = (listOf("") + input.single().replace("[\\[\\]]".toRegex(), "")
      .split(" ")).map { it.toButtonOp() }
    repeat(3) {
      val newSet = buildSet<Long> {
        for (current in pending) {
          for (b in buttons) {
            val next = b(current)
            if (visited.add(next)) add(next)
          }
        }
      }
      pending = newSet
    }
    return visited.sum()
  }

  fun part2(input: List<String>): Long {
    val visited = mutableSetOf(0L)
    var pending: Set<Long> = setOf(0L)
    val buttons = (listOf("") + input.single().replace("[\\[\\]]".toRegex(), "")
      .split(" ")).map { it.toButtonOp() }
    while (true) {
      if (pending.isEmpty()) break
      pending = buildSet {
        for (p in pending) {
          for (b in buttons) {
            val next = b(p)
            if (next < 10000 && visited.add(next)) {
              add(next)
            }
          }
        }
      }
    }
    return visited.sum()
  }

  // Read the sample input from the `src/Day05_test.txt` file.
  val testInput = readInput("Day05_test")
  part1(testInput).println()
  part1Bfs(testInput).println()
  part2(testInput).println()

  // Read the input from the `src/Day05.txt` file.
  val input = readInput("Day05")
  part1(input).println()
  part1Bfs(input).println()
  part2(input).println()
}

fun String.toButtonOp(): (Long) -> Long {
  when {
    this == "" -> return { it } // no button pushed
    this[0] == '+' -> {
      val n = drop(1).toLong()
      return { screen -> screen + n }
    }

    this[0] == '-' -> {
      val n = drop(1).toLong()
      return { screen -> screen - n }
    }

    this[0] == '*' -> {
      val n = drop(1).toLong()
      return { screen -> screen * n }
    }

    this[0] == '/' -> {
      val n = drop(1).toLong()
      return { screen -> screen / n }
    }

    this.length == 1 -> return { (it.toString() + this).toLong() }
    this.contains("->") -> {
      val (from, to) = this.split("->")
      return {
        it.toString().replace(from, to).toLong()
      }
    }

    this == "oct" -> return { "%o".format(it).toLong() }
    this == "bksp" -> return {
      if (it < 10) 0L else it.toString().dropLast(1).toLong()
    }

    else -> error("unknown op")
  }
}
