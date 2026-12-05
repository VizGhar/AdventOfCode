package day16

import java.io.File

fun String.spin(size: Int) = takeLast(size) + dropLast(size)
fun String.exchange(p1: Int, p2: Int) = CharArray(length) { pos ->
    when(pos) {
        p1 -> this[p2]
        p2 -> this[p1]
        else -> this[pos]
    }
}.concatToString()
fun String.partner(n1: Char, n2: Char) = CharArray(length) { pos ->
    when(this[pos]) {
        n1 -> n2
        n2 -> n1
        else -> this[pos]
    }
}.concatToString()

fun main() {
    var program = "abcdefghijklmnop"
    val input = File("inputs/aoc17/day16.txt").readText().split(",")

    var iteration = 0
    val memo = mutableMapOf(program to iteration)
    while(iteration < 1000000000) {
        input.forEach {
            program = when(it[0]) {
                's' -> program.spin(it.substring(1).toInt())
                'x' -> program.exchange(it.substring(1).substringBefore("/").toInt(), it.substringAfter("/").toInt())
                'p' -> program.partner(it.substring(1).substringBefore("/")[0], it.substringAfter("/")[0])
                else -> error("")
            }
        }
        iteration++

        if (program in memo) {
            val diff = iteration - memo[program]!!
            while (iteration + diff < 1000000000) {
                iteration += diff
            }
        } else {
            memo += program to iteration
        }
    }
    println(program)
}
