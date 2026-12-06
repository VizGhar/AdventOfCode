package day02

import java.io.File

fun main() {
    val input = File("inputs/aoc17/day02.txt").readLines()
        .map { line -> line.split("\t").map { it.toInt() } }

    println(input.sumOf { line -> line.max() - line.min() })
    println(input.sumOf { line ->
        for (i in line.indices) {
            for (j in line.indices) {
                if (i != j && line[i] % line[j] == 0) {
                    return@sumOf line[i]/line[j]
                }
            }
        }
        0
    })
}

