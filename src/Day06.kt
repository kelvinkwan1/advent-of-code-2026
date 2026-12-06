fun main() {
  fun part1(input: List<String>): Long {
    val lights = mutableMapOf<Int, Light>()
    input.forEach { line ->
      line.split("-").apply {
        val id = first().toInt()
        val adjacents = drop(1).single().split(",").map { it.toInt() }
        val light = lights.getOrPut(id) { Light(id) }
        light.adjacents.addAll(adjacents)

        adjacents.forEach {
          lights.getOrPut(it) { Light(it) }.adjacents.add(id)
        }
      }
    }
    val corners = lights.values.filter { it.adjacents.size == 2 }
    val edges = lights.values.filter { it.adjacents.size == 3 }
    val edgesOrCorners = edges + corners
    // transverse from one corner. pick one side. always go forward through corner or side.
    // Should reach back the starting node
    val paths = mutableListOf<Light>(corners[0])
    var next = requireNotNull(lights[corners[0].adjacents.toList()[0]])
    while (true) {
      paths.add(next)
      val nextId = next.adjacents
        .filter { lights[it] !in paths && lights[it] in edgesOrCorners }
        .singleOrNull() ?: break
      next = requireNotNull(lights[nextId])
    }
    // find the 2 middle points between 2 edges. then perform BFS from each point.
    // the first point they meet is the center of the square
    // This assumes the edge has single number of elements otherwise there is no answer
    val edgeLength = paths.size / 4

    val point1Index = edgeLength / 2
    val point2Index = 2 * edgeLength + edgeLength / 2
    val point1 = paths[point1Index]
    val point2 = paths[point2Index]

    var list1 = listOf(point1)
    var list2 = listOf(point2)
    // visited can be shared. and can add all known non path to optimize a bit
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

private class Light(val id: Int) {

  var adjacents = mutableSetOf<Int>()

  override fun toString(): String {
    return id.toString()
//    return "$id${adjacents}"
  }
}
