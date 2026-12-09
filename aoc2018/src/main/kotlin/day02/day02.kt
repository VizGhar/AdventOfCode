package day02

import java.io.File

fun day02() {
    val input = File("inputs/aoc18/day02.txt").readLines()

    println(
        input.count { it.groupBy { it }.any { it.value.size == 2 } } *
        input.count { it.groupBy { it }.any { it.value.size == 3 } }
    )

    var bestValue = ""
    for (i in input.indices) {
        for (j in i + 1..input.lastIndex) {
            val value = input[i].zip(input[j]).joinToString("") { if (it.first == it.second) it.first.toString() else "" }
            if (value.length > bestValue.length) { bestValue = value }
        }
    }
    println(bestValue)
}