package day06

import java.io.File
import kotlin.math.absoluteValue

fun List<Pair<Int, Int>>.indexOfClosestTo(x: Int, y: Int): Int? {
    var closestDistance = Int.MAX_VALUE
    var closestIndex = -1
    var duplicity = false
    for (i in indices) {
        val it = this[i]
        val distance = (it.first - x).absoluteValue + (it.second - y).absoluteValue
        if (distance < closestDistance) {
            closestDistance = distance
            closestIndex = i
            duplicity = false
        } else if (distance == closestDistance) {
            duplicity = true
        }
    }
    return if (duplicity) null else closestIndex
}

fun List<Pair<Int, Int>>.distanceFrom(x: Int, y: Int): Long = sumOf { ((it.first - x).absoluteValue + (it.second - y).absoluteValue).toLong() }

fun day06() {
    val input = File("inputs/aoc18/day06.txt").readLines().map { line -> line.split(", ").map { it.toInt() }.let{ it[0] to it[1] } }

    val scores = mutableMapOf<Int, Int>()

    val minX = input.minOf { it.first }
    val maxX = input.maxOf { it.first }
    val minY = input.minOf { it.second }
    val maxY = input.maxOf { it.second }

    val discard = mutableSetOf<Int>()
    var p2 = 0

    for (y in minY..maxY) {
        for (x in minX..maxX) {
            val totalDistance = input.distanceFrom(x, y)
            if (totalDistance < 10000) p2++

            val id = input.indexOfClosestTo(x, y)
            id?.let { scores[it] = scores.getOrPut(it) { 0 } + 1 } ?: continue
            if (x == minX || x == maxX || y == minY || y == maxY) { discard += id }
        }
    }

    println((scores - discard).maxOf { it.value })
    println(p2)
}
