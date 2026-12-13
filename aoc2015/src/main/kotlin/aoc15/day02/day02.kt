package aoc15.day02

import java.io.File

fun main() {
    val input = File("inputs/aoc15/day02.txt").readLines().map { it.split("x").map { it.toInt() }.sorted() }
    println(input.sumOf { it.let { (a, b, c) -> 3 * a * b + 2 * a * c + 2 * b * c } })
    println(input.sumOf { it.let { (a, b, c) -> 2 * a + 2 * b + a * b * c } })
}
