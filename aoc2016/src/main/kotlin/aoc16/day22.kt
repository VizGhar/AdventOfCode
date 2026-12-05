package aoc16

import measuredNano
import java.io.File

object Day22 {

    data class Node(
        val x: Int,
        val y: Int,
        val size: Int,
        val used: Int,
        val avail: Int)

    val input = File("inputs/aoc16/day22.txt").readLines()
        .drop(2)
        .map {
            Node(
                x = it.substringAfter("x").substringBefore("-").toInt(),
                y = it.substringAfter("y").substringBefore(" ").toInt(),
                size = it.substringBefore("T").substringAfterLast(" ").toInt(),
                used = it.substringAfter("T").substringBefore("T").substringAfterLast(" ").toInt(),
                avail = it.substringBeforeLast("T").substringAfterLast(" ").toInt()
            )
        }

    fun part1(): Int {
        var counter = 0
        for (i in 0..<input.size ) {
            for (j in 0..<input.size) {
                val a = input[i]
                val b = input[j]
                if (a.used == 0) continue
                if (i == j) continue
                if (a.used > b.avail) continue
                counter++
            }
        }
        return counter
    }

    fun part2(): Int {
        val emptyPos = input.first { it.used == 0 }.let { it.x to it.y }
        val deniedPos = input.filter { test ->
            val neighbors = listOfNotNull(
                input.firstOrNull { it.x == emptyPos.first - 1 && it.y == emptyPos.second },
                input.firstOrNull { it.x == emptyPos.first + 1 && it.y == emptyPos.second },
                input.firstOrNull { it.x == emptyPos.first && it.y == emptyPos.second + 1 },
                input.firstOrNull { it.x == emptyPos.first && it.y == emptyPos.second - 1 }
            )
            neighbors.all { it.size < test.used }
        }.map { it.x to it.y }

        val width = input.maxOf { it.x } + 1

        // I printed map based on $emptyPos, $deniedPos
        // map layout is simple, min steps can be simply deduced like this:
        val stepsToLeft = emptyPos.first - deniedPos.minOf { it.first } + 1
        val stepsToTop = emptyPos.second
        val stepsToRight = width - deniedPos.minOf { it.first }
        val toRequired = stepsToLeft + stepsToTop + stepsToRight

        return toRequired + (width - 2) * 5
    }
}

fun main() {
    measuredNano { Day22.part1() }
    measuredNano { Day22.part2() }
}
