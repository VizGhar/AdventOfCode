package aoc15.day03

import java.io.File

private fun visits(directions: List<Pair<Int, Int>>) = directions.fold(listOf(0 to 0)) { pos, (dx, dy) -> pos + pos.last().let { it.first + dx to it.second + dy } }

fun main() {
    val directions = mapOf('<' to (-1 to 0), '^' to (0 to -1), '>' to (1 to 0), 'v' to (0 to 1))
    val input =  File("inputs/aoc15/day03.txt").readText().map { directions[it]!! }
    println(visits(input).distinct().size)
    println((
        visits(input.filterIndexed { index, _ -> index % 2 == 0 }) +
        visits(input.filterIndexed { index, _ -> index % 2 == 1 })
    ).distinct().size)
}
