package aoc15.day01

import java.io.File

fun main() {
    val input = File("inputs/aoc15/day01.txt").readText()
    var floor = 0

    println(input.fold(0) { a, b -> a + if (b == '(') 1 else -1 })
    println(input.indexOfFirst { c -> floor += if (c == '(') 1 else -1; floor == -1 } + 1)
}
