fun main() {
  fun part1(input: List<String>): Long {
    val lights = parseLights(input)

    val corners = lights.values.filter { it.adjacents.size == 2 }
    val edges = lights.values.filter { it.adjacents.size == 3 }
    // Traverse from one corner along the perimeter cycle until returning to the start.
    val paths = mutableListOf(corners[0])
    var next = requireNotNull(lights[corners[0].adjacents.first()])
    while (next != corners[0]) {
      val prev = paths.last()
      paths.add(next)
      val nextId = next.adjacents
        .single { lights[it] != prev && (lights[it]?.adjacents?.size ?: 0) < 4 }
      next = requireNotNull(lights[nextId])
    }
    // Find the two opposite edge midpoints, then run BFS from each;
    // the first node where both waves meet is the center of the odd-sized square.
    val edgeLength = paths.size / 4

    val point1Index = edgeLength / 2
    val point2Index = 2 * edgeLength + edgeLength / 2
    val point1 = paths[point1Index]
    val point2 = paths[point2Index]

    var list1 = listOf(point1)
    var list2 = listOf(point2)
    val visited1 = mutableSetOf<Int>().apply {
      addAll(corners.map { it.id })
      addAll(edges.map { it.id })
    }
    val visited2 = mutableSetOf<Int>().apply {
      addAll(corners.map { it.id })
      addAll(edges.map { it.id })
    }
    var intersect = list1.intersect(list2)
    while (intersect.isEmpty()) {
      list1 = buildList {
        list1.forEach {
          it.adjacents.forEach {
            val a = requireNotNull(lights[it])
            if (visited1.add(a.id)) {
              add(a)
            }
          }
        }
      }
      list2 = buildList {
        list2.forEach {
          it.adjacents.forEach {
            val a = requireNotNull(lights[it])
            if (visited2.add(a.id)) {
              add(a)
            }
          }
        }
      }
      intersect = list1.intersect(list2)
    }
    return intersect.single().id.toLong()
  }

  fun part2(input: List<String>): Long {
    // Plan: BFS from two adjacent corners to assign local (r, c) coordinates,
    // then test the 8 square orientations + anchor shift against the target lights.
    return 0L
  }

  // Read the sample input from the `src/Day06_test.txt` file.
  val testInput = readInput("Day06_test")
  part1(testInput).println()

  // Read the input from the `src/Day06.txt` file.
  val input = readInput("Day06")
  part1(input).println()
  part2(input).println()
}

private fun parseLights(input: List<String>): Map<Int, Light> {
  val lights = mutableMapOf<Int, Light>()
  input.forEach { line ->
    val (idStr, adjStr) = line.split("-")
    val id = idStr.toInt()
    val adjacents = adjStr.split(",").map { it.toInt() }
    val light = lights.getOrPut(id) { Light(id) }
    light.adjacents.addAll(adjacents)

    adjacents.forEach {
      lights.getOrPut(it) { Light(it) }.adjacents.add(id)
    }
  }
  return lights
}

private class Light(val id: Int) {

  val adjacents = mutableSetOf<Int>()

  override fun toString(): String = id.toString()
}
