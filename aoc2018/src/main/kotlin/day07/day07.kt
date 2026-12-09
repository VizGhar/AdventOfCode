package day07

import java.io.File

fun day07() {
    val input = File("inputs/aoc18/day07.txt").readLines().map {
        val a = it.substringAfter(" ").substringBefore(" ")[0]
        val b = it.substringAfter("step ").substringBefore(" ")[0]
        a to b
    }.toMutableList()

    val solving = input.flatMap { listOf(it.first, it.second) }.distinct().toMutableList()
    var solution = ""

    while(solving.isNotEmpty()) {
        val current = solving.filter { it !in input.map { it.second } }.minBy { it.code }
        solving.remove(current)
        solution += current
        input -= input.filter { it.first == current }
    }
    println(solution)
}
