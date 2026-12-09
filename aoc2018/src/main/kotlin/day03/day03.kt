package day03

import java.awt.Rectangle
import java.io.File

fun day03() {
    val input = File("inputs/aoc18/day03.txt").readLines().map {
        val id = it.substringAfter("#").substringBefore(" ").toInt()
        val x = it.substringAfter(" @ ").substringBefore(',').toInt()
        val y = it.substringAfter(",").substringBefore(':').toInt()
        val w = it.substringAfterLast(" ").substringBefore('x').toInt()
        val h = it.substringAfter("x").toInt()
        id to Rectangle(x, y, w, h)
    }

    val overlaps = mutableSetOf<Pair<Int, Int>>()
    val nonOverlappingIds = input.map { it.first }.toMutableSet()
    for (i in input.indices) {
        val r1 = input[i].second
        for (j in i + 1..input.lastIndex) {
            val r2 = input[j].second
            val intersection = r1.intersection(r2)
            if (intersection.width <= 0 || intersection.height <= 0) { continue }
            nonOverlappingIds -= setOf(input[i].first, input[j].first)
            for (x in intersection.x..<intersection.x + intersection.width) {
                for (y in intersection.y..<intersection.y + intersection.height) {
                    overlaps += x to y
                }
            }
        }
    }

    println(overlaps.size)
    println(nonOverlappingIds.single())

}
