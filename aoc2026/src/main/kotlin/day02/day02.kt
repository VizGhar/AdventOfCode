package day02

import java.io.File

private const val route = "roygbv"
private const val priorityRoute = "rvbgyo"

fun result(input: String) = ("r$input").windowed(2)
    .fold(0) { a, b -> a + (route.indexOf(b[1]) - route.indexOf(b[0]) + 5) % 6 + 1 }

fun day02() {
    val input = File("inputs/aoc26/day02.txt").readText()
    println(result(input))
    println(result(input.toCharArray().sortedBy(priorityRoute::indexOf).joinToString("")))
}