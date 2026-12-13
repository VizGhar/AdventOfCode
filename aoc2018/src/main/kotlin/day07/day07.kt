package day07

import java.io.File

private val input by lazy {
    File("inputs/aoc18/day07.txt").readLines().map {
        val a = it.substringAfter(" ").substringBefore(" ")[0]
        val b = it.substringAfter("step ").substringBefore(" ")[0]
        b to a
    }
}

private fun part1(): String {
    val input = input.toMutableList()
    val nodeNames = input.flatMap { listOf(it.first, it.second) }.toMutableSet()
    val solution = StringBuilder()
    while(nodeNames.isNotEmpty()) {
        val solve = nodeNames.minBy { node -> node + if (node in day07.input.map { it.first }) 10000 else 0 }
        solution.append(solve)
        nodeNames.remove(solve)
        input.removeIf { it.second == solve }
    }
    return solution.toString()
}

private fun part2(): Int {
    val missingNodes = input.flatMap { listOf(it.first, it.second) }.filter { it !in input.map { it.first } }.toSet()
    val nodes = input.groupBy { it.first }.mapValues { it.value.map { it.second } } + missingNodes.map { it to emptyList() }
    val solved = mutableSetOf<Char>()

    val remainingTimes = Array(5) { 0 }
    val solving = Array(5) { '?' }
    var timer = 0

    while (solved.size != nodes.size) {
        // if any work is done take a note
        remainingTimes.indices.forEach { i -> if (solving[i] != '?' && remainingTimes[i] == 0) solved += solving[i] }

        // new solvable key (or null)
        val solvable = nodes.filter { (key, blocks) -> key !in (solved + solving) && blocks.all { it in solved } }.minByOrNull { it.key }?.key

        // assign work if possible
        if (solvable != null && remainingTimes.any { it == 0 }) {
            val index = remainingTimes.indexOf(0)
            remainingTimes[index] = solvable.code - 'A'.code + 1 + 60
            solving[index] = solvable
            continue
        }

        // cant assign work -> move time
        val delta = remainingTimes.filter { it != 0 }.minOrNull() ?: continue
        timer += delta
        remainingTimes.indices.forEach { remainingTimes[it] = maxOf(0, remainingTimes[it] - delta) }
    }

    return timer
}

fun main() {
    val order = part1()
    println(order)
    println(part2())
}
