fun main() {

  fun part1Line(line: String): Long {
    val potentialStarts =
      line.toList().indices.filter { line[0] == '?' || line[it] == '?' || line[it] == line[0] }
    val potentialSizes = potentialStarts.map { it - 0 }.filter { it > 0 }
    for (windowSize in potentialSizes) {
      val windows = line.windowed(size = windowSize, step = windowSize, partialWindows = true)
      val convergeBarcode = windows.map { Barcode(it) }.reduce { acc: Barcode, barcode: Barcode ->
        acc.converge(barcode)
      }
      if (convergeBarcode.isValid) {
        return convergeBarcode.length.toLong()
      }
    }
    return line.length.toLong()
  }

  fun part1(input: List<String>): Long {
    return input.sumOf { part1Line(it) }
  }

  fun part2(input: List<String>): Long {
    return 0L
  }

  // Read the sample input from the `src/Day04_test.txt` file.
  val testInput = readInput("Day04_test")
  part1(testInput).println()

  // Read the input from the `src/Day04.txt` file.
  val input = readInput("Day04")
  part1(input).println()
  part2(input).println()
}

private class Barcode(private val colors: String) {

  val isValid = !colors.contains("-")
  val length = colors.length

  fun converge(other: Barcode): Barcode {
    var newColors = ""
    for (i in 0 until this.colors.length) {
      if (i >= other.colors.length) {
        newColors += this.colors[i]
      } else if (this.colors[i] == '?') {
        newColors += other.colors[i]
      } else if (other.colors[i] == '?') {
        newColors += this.colors[i]
      } else if (this.colors[i] == other.colors[i]) {
        newColors += this.colors[i]
      } else {
        // invalid color. Keep non null to be able to reduce
        newColors += "-"
      }
    }
    return Barcode(newColors)
  }

}
