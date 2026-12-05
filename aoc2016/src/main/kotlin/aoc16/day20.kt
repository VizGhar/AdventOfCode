package aoc16

import measuredNano
import java.io.File
import kotlin.math.PI

object Day20 {

    val input = File("inputs/aoc16/day20.txt").readLines()
        .map { listOf(it.substringBefore("-").toUInt(), it.substringAfter("-").toUInt()) }
        .sortedBy { it[0] }
        .let {
            var oldFrom = 0U
            var oldTo = 0U

            val intervals = mutableListOf<List<UInt>>()

            for ((from, to) in it) {
                if (from <= oldTo + 1U) { oldTo = maxOf(oldTo, to) }
                else { intervals += listOf(oldFrom, oldTo); oldFrom = from; oldTo = to }
            }
            intervals
        }

    fun part1() = input[0][1] + 1U

    fun part2(): UInt {
        var sum = 0U
        for (i in 0 until input.size - 1) {
            sum += input[i + 1][0] - input[i][1] - 1U
        }
        val last = input.last()
        if (last[1] < UInt.MAX_VALUE)
            sum += UInt.MAX_VALUE - last[1]
        return sum
    }

}

fun main() {
    measuredNano { Day20.part1() }
    measuredNano { Day20.part2() }
}
