package day11

import java.io.File

private val input by lazy { File("inputs/aoc26/day11.txt").readLines() }

fun part1(): Long {
    var acc = 2026L
    input.forEach { line ->
        val data = line.split(" ").drop(2)
        val operation = when {
            data[0] == "acc" -> { { acc += data[2].toLong() } }
            else -> { { acc = data[0].toLong() - acc} }
        }
        val condition = if (data.size > 3) {
            when {
                data[5] == "<" -> { { acc < data[6].toLong() } }
                else -> { { acc > data[6].toLong() } }
            }
        } else null

        if (condition?.invoke() ?: true) {
            operation()
        }
    }
    return acc
}

data class Interval(val from: Long, val to: Long) {
    fun beforeIncl(point: Long) = Interval(from, minOf(point, to)).takeIf { it.from <= it.to }
    fun afterIncl(point: Long) = Interval(maxOf(point, from), to).takeIf { it.from <= it.to }
    fun contains(point: Long) = point in from..to

    fun overlapsOrTouches(that: Interval) =
        this.from in that.from..that.to + 1 || this.to in that.from - 1..that.to

    val size = to - from + 1
}

fun List<Interval>.mergeOverlaps() : List<Interval> {
    val result = mutableListOf<Interval>()
    for (interval in this) {
        val overlaps = result.filter { it.overlapsOrTouches(interval) }
        val newInterval = Interval(
            from = minOf(interval.from, overlaps.minOfOrNull { it.from } ?: interval.from),
            to = maxOf(interval.to, overlaps.maxOfOrNull { it.to } ?: interval.to)
        )
        result -= overlaps.toSet()
        result += newInterval
    }
    return result
}

fun part2(): Long {
    var currentIntervals = listOf(Interval(2026L, 2026L))
    input.reversed().forEach { line ->
        val data = line.split(" ").drop(2)
        val operation = when {
            data[0] == "acc" -> { { num: Long -> num - data[2].toLong() } }
            else -> { { num: Long -> data[0].toLong() - num } }
        }

        if (data.size == 3) {
            currentIntervals = currentIntervals.map {
                val a = operation(it.from)
                val b = operation(it.to)
                Interval(minOf(a, b), maxOf(a, b))
            }
        } else {
            val newList = mutableListOf<Interval>()
            val splitPoint: Long = data[6].toLong()
            val lt = data[5] == "<"
            for (interval in currentIntervals) {
                val a = operation(interval.from)
                val b = operation(interval.to)
                val sourceInterval = Interval(minOf(a, b), maxOf(a, b))
                if (lt) {
                    sourceInterval.beforeIncl(splitPoint - 1)?.let { newList += it }
                    interval.afterIncl(splitPoint)?.let { newList += it }
                } else {
                    sourceInterval.afterIncl(splitPoint + 1)?.let { newList += it }
                    interval.beforeIncl(splitPoint)?.let { newList += it }
                }
            }
            currentIntervals = newList.mergeOverlaps()
        }
    }
    return currentIntervals.sumOf { it.size }
}

fun main() {
    println(part1())
    println(part2())
}
