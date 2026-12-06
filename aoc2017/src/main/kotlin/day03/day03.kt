package day03

import java.io.File
import kotlin.math.absoluteValue

private fun Map<Pair<Int, Int>, Int>.neighborSum(x: Int, y: Int) =
    (x - 1..x + 1).sumOf { x ->
        (y - 1..y + 1).sumOf { y ->
            getOrDefault(x to y, 0)
        }
    }

fun main() {
    var input = File("inputs/aoc17/day03.txt").readText().toInt()
    var x = 0
    var y = 0
    var counter = 1
    var dir = 0
    var id = 1

    val part2Data = mutableMapOf((0 to 0) to 1)
    var part2Result = 0

    out@ while(true) {
        repeat(2) {
            repeat(counter) {
                when (dir) {
                    0 -> x += 1; 1 -> y -= 1; 2 -> x -= 1; 3 -> y += 1
                }
                val sum = part2Data.neighborSum(x, y)
                part2Data[x to y] = sum
                if (part2Result == 0 && sum > input) part2Result = sum
                if (++id == input) {
                    break@out
                }
            }
            dir = (dir + 1) % 4
        }
        counter++
    }

    println(x.absoluteValue + y.absoluteValue)
    println(part2Result)
}
