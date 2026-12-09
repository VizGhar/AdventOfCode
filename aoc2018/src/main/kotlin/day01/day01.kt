package day01

import java.io.File

fun day01() {
    val input = File("inputs/aoc18/day01.txt").readLines().map { it.toInt() }

    val read = mutableSetOf<Int>()
    var i = 0
    var num = 0
    while (true) {
        if(!read.add(num)) break
        num += input[i++ % input.size]
    }

    println(input.sum())
    println(num)
}