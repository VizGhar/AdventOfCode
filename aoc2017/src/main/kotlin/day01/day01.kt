package day01

import java.io.File

fun main() {
    val input = File("inputs/aoc17/day01.txt").readText()
    println((input + input[0]).windowed(2).sumOf { if (it[0] == it[1]) it[0].digitToInt() else 0 })
    println((0..<input.length/2).sumOf { i -> if (input[i] == input[i + input.length / 2]) 2 * input[i].digitToInt() else 0 })
}