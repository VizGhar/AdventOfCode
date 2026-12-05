package day06

import java.io.File

fun List<Int>.redistribute(): List<Int> {
    val size = max()
    var index = indexOf(size)
    val ml = mapIndexed { i, v -> if (index == i) 0 else v }.toMutableList()
    repeat(size) {
        ml[(index + it + 1) % this.size]++
    }
    return ml
}

fun main() {
    var input = File("inputs/aoc17/day06.txt").readLines()[0].split("\t").map { it.toInt() }
    val memory = mutableMapOf<List<Int>, Int>()
    var c = 0
    while (input !in memory) {
        memory += input to c
        c++
        input = input.redistribute()
    }
    println(c)
    println(c - memory[input]!!)
}

