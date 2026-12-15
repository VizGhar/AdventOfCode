package day14

import java.io.File

fun main() {
    val input = File("inputs/aoc18/day14.txt").readText().toInt()
    val sinp = input.toString()
    var p1 = 0
    var p2 = 1

    var part2: Int
    val list = mutableListOf(3, 7)
    out@ while (true) {
        val sum = (list[p1] + list[p2]).toString()
        for (c in sum) {
            list.add(c.digitToInt())
            if (list.size > sinp.length) {
                val sub = (sinp.length downTo 1).joinToString("") { list[list.size - it].toString() }
                if (sub == sinp) {
                    part2 = (list.size - sinp.length)
                    break@out
                }
            }
        }
        p1 = (p1 + list[p1] + 1) % list.size
        p2 = (p2 + list[p2] + 1) % list.size
    }
    println(list.drop(input).take(10).joinToString(""))
    println(part2)
}
