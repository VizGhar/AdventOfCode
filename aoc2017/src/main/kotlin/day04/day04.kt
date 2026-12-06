package day04

import java.io.File

fun main() {
    val input = File("inputs/aoc17/day04.txt").readLines().map { it.split(" ") }
    println(input.count { it.size == it.distinct().size })
    println(input.count { it.map { it.toCharArray().sorted() }.let { it.size == it.distinct().size }})
}

