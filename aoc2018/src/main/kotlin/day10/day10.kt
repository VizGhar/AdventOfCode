package day10

import java.io.File

private data class Point(val x: Int, val y: Int, val dx: Int, val dy: Int) {
    fun moved() = Point(x + dx, y + dy, dx, dy)
}

fun main() {
    var input = File("inputs/aoc18/day10.txt").readLines().map {
        val (x, y) = it.substringAfter("position=<").substringBefore(">").split(",").map { it.trim().toInt() }
        val (vx, vy) = it.substringAfter("velocity=<").substringBefore(">").split(",").map { it.trim().toInt() }
        Point(x, y, vx, vy)
    }

    var count = 0
    while (input.groupBy { it.y }.size > 10) {
        input = input.map { it.moved() }
        count++
    }

    for (y in input.minOf { it.y }..input.maxOf { it.y }) {
        for (x in input.minOf { it.x }..input.maxOf { it.x }) {
            if (input.any { it.x == x && it.y == y }) {
                print("#")
            } else {
                print(".")
            }
        }
        println()
    }
    println(count)
}