package day19

import java.io.File

enum class Direction(val dx: Int, val dy: Int, val alts: List<String>) {
    LEFT(-1, 0, listOf("UP", "DOWN")),
    UP(0, -1, listOf("LEFT", "RIGHT")),
    RIGHT(1, 0, listOf("UP", "DOWN")),
    DOWN(0, 1, listOf("LEFT", "RIGHT"))
}

fun main() {
    val map = File("inputs/aoc17/day19.txt").readLines().map { it.padEnd(210, ' ') } + " ".repeat(2000)
    var y = map.indexOfFirst { '|' in it }
    var x = map[y].indexOfLast { it == '|' }
    var direction = Direction.DOWN
    var steps = 0

    while(true) {
        if (map[y][x].isLetter()) print(map[y][x])
        if (map[y + direction.dy][x + direction.dx] != ' ') {
            x += direction.dx
            y += direction.dy
            steps++
        } else {
            val directionChange = direction.alts.map { Direction.valueOf(it) }
                .firstOrNull { newDirection -> map[y + newDirection.dy][x + newDirection.dx] != ' ' }
            direction = directionChange ?: break
        }
    }

    println()
    println(steps + 1)
}
