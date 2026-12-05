package day13

import java.io.File

fun Map<Int, Int>.hits(
    delay: Int = 0
) = filter { (depth, range) ->
    val passedIterations = depth + delay
    val cycleSize = (range - 1) * 2
    passedIterations % cycleSize == 0
}.toList()

fun main() {
    val input = File("inputs/aoc17/day13.txt").readLines().associate {
        val depth = it.substringBefore(":").toInt()
        val range = it.substringAfter(": ").toInt()
        depth to range
    }

    println(input.hits().sumOf { (depth, range) -> depth * range })

    var delay = 0
    while(input.hits(delay++).isNotEmpty());
    println(delay - 1)
}