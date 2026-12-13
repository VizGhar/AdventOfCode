package aoc15.day06

import java.io.File

private data class Entry(
    val x1: Int,
    val y1: Int,
    val x2: Int,
    val y2: Int,
    val action: (Boolean) -> Boolean,
    val action2: (Int) -> Int,
)

fun main() {
    val input =  File("inputs/aoc15/day06.txt").readLines()
        .map {
            Entry(
                x1 = it.substringBefore(",").substringAfterLast(" ").toInt(),
                y1 = it.substringAfter(",").substringBefore(" ").toInt(),
                x2 = it.substringBeforeLast(",").substringAfterLast(" ").toInt(),
                y2 = it.substringAfterLast(",").toInt(),
                action = if (it.startsWith("turn on")) { { true } } else if (it.startsWith("turn off")) { { false } } else { { !it } },
                action2 = if (it.startsWith("turn on")) { { it + 1 } } else if (it.startsWith("turn off")) { { maxOf(0, it - 1) } } else { { it + 2 } },
            )
        }

    val map1 = Array(1000) { Array(1000) { false } }
    val map2 = Array(1000) { Array(1000) { 0 } }
    input.forEach {
        for (x in it.x1..it.x2) {
            for (y in it.y1..it.y2) {
                map1[y][x] = it.action(map1[y][x])
                map2[y][x] = it.action2(map2[y][x])
            }
        }
    }
    println(map1.sumOf { it.count { it } })
    println(map2.sumOf { it.sum() })
}
