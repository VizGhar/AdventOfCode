package day11

import java.io.File
import kotlin.math.absoluteValue

// a -> x - 1; y
// b -> x - 1; y + 1
// c -> x; y + 1
// d -> x + 1; y
// e -> x; y - 1
// f -> x - 1; y - 1

val m = mapOf(
    "n" to (0 to -2),
    "s" to (0 to 2),

    "nw" to (-1 to -1),
    "ne" to (1 to -1),

    "se" to (1 to 1),
    "sw" to (-1 to 1)
)

fun main() {
    var max = 0
    val input = File("inputs/aoc17/day11.txt")
        .readLines()[0]
        .split(",")
        .fold(0 to 0) { a, input ->
            val b = m[input] ?: error("unknown direction $input")
            ((a.first + b.first) to (a.second + b.second)).also {
                val dist = (it.first.absoluteValue + it.second.absoluteValue) / 2
                if (dist > max) max = dist
            }
        }

    println((input.first.absoluteValue + input.second.absoluteValue) / 2)
    println(max)
}