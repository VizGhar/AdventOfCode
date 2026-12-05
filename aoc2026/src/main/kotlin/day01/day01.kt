package day01

import java.io.File

fun day01() {
    val input = File("inputs/aoc26/day01.txt").readLines()
        .groupBy { it }
        .map { it.key.toInt() to it.value.size }
        .sortedBy { it.second }.map { it.first }

    val part1 = input.takeLast(3).fold(1, Int::times)
    val part2 = input.take(3).fold(1, Int::times)

    println(part1)
    println(part2)
}