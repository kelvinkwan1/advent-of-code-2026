fun main() {

  fun part1Line(line: String): Long {
    val potentialSizes =
      (1 until line.length).filter { line[0] == '?' || line[it] == '?' || line[it] == line[0] }
    for (windowSize in potentialSizes) {
      val chunks =
        line.chunked(windowSize) // same as .windowed(size = windowSize, step = windowSize, partialWindows = true)
      var convergeBarcode: Barcode? = Barcode(chunks[0])
      for (i in 1 until chunks.size) {
        convergeBarcode = convergeBarcode?.convergeOrNull(Barcode(chunks[i]))
        if (convergeBarcode == null) break
      }
      return convergeBarcode?.length?.toLong() ?: continue
    }
    return line.length.toLong()
  }

  fun part1(input: List<String>): Long {
    return input.sumOf { part1Line(it) }
  }

  fun part2(input: List<String>): Long {
    return part1(listOf(input.joinToString("")))
  }

  // Read the sample input from the `src/Day04_test.txt` file.
  val testInput = readInput("Day04_test")
  part2(testInput).println()

  // Read the input from the `src/Day04.txt` file.
  val input = readInput("Day04")
  part1(input).println()
  part2(input).println()
}

private class Barcode(private val colors: String) {

  val length = colors.length

  fun convergeOrNull(other: Barcode): Barcode? {
    val newColors = buildString(colors.length) {
      for (i in colors.indices) {
        val c1 = colors[i]
        val c2 = other.colors.getOrNull(i)
        append(
          when {
            c2 == null || c2 == '?' || c2 == c1 -> c1
            c1 == '?' -> c2
            else -> return null
          }
        )
      }
    }
    return Barcode(newColors)
  }
}

