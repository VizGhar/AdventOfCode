package day05

import java.io.File

private fun part1(input: List<Int>): Int {
    val p1 = input.toMutableList()
    var pos = 0
    var counter = 0
    while (pos in p1.indices) {
        val nextPos = pos + p1[pos]
        p1[pos]++
        counter++
        pos = nextPos
    }
    return counter
}

private fun part2(input: List<Int>): Int {
    val p = input.toMutableList()
    var pos = 0
    var counter = 0
    while (pos in p.indices) {
        val nextPos = pos + p[pos]
        p[pos] += if (p[pos] >= 3) -1 else 1
        counter ++
        pos = nextPos
    }
    return counter
}

fun main() {
    val input = File("inputs/aoc17/day05.txt").readLines().map { it.toInt() }
    println(part1(input))
    println(part2(input))
}
