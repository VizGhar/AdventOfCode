package aoc16

import measuredNano
import java.io.File

object Day24 {

    val checkpoints = mutableListOf<CheckPoint>()

    val map = File("inputs/aoc16/day24.txt").readLines().also {
        it.forEachIndexed { y, l ->
            l.forEachIndexed { x, c ->
                if (c.isDigit()) {
                    checkpoints += CheckPoint(c.digitToInt(), x, y)
                }
            }
        }
    }

    val connections by lazy {
        mutableMapOf<Pair<Int, Int>, Int>().apply {
            for (i in 0..<checkpoints.size - 1) {
                for (j in i + 1..<checkpoints.size) {
                    val dist = dist(checkpoints[i], checkpoints[j])
                    this[checkpoints[i].a to checkpoints[j].a] = dist
                    this[checkpoints[j].a to checkpoints[i].a] = dist
                }
            }
        }
    }

    data class CheckPoint(val a: Int, val x: Int, val y: Int)
    data class Position(val x: Int, val y: Int)

    fun dist(a: CheckPoint, b: CheckPoint): Int {
        val queue = ArrayDeque<Pair<Position, Int>>()
        val memo = mutableSetOf<Position>()
        queue += Position(a.x, a.y) to 0
        while (queue.isNotEmpty()) {
            val (current, depth) = queue.removeFirst()
            if (current in memo) continue
            if (current.x == b.x && current.y == b.y) return depth
            memo += current
            if (map[current.y][current.x] == '#') continue
            queue += Position(current.x - 1, current.y) to depth + 1
            queue += Position(current.x + 1, current.y) to depth + 1
            queue += Position(current.x, current.y - 1) to depth + 1
            queue += Position(current.x, current.y + 1) to depth + 1
        }
        throw IllegalStateException("No path found from ${a.a} to ${b.a}")
    }

    fun part1(): Int {
        val checkpointNames = checkpoints.map { it.a }
        val toSolve = mutableListOf(listOf(0) to 0)
        while (toSolve.isNotEmpty()) {
            val (currentPath, currentWeight) = toSolve.removeFirst()
            if (currentPath.size == checkpoints.size) { return currentWeight }
            val currentPoint = currentPath.last()
            val targets = checkpointNames.filter { it !in currentPath }
            for (target in targets) { toSolve += (currentPath + target) to currentWeight + (connections[currentPoint to target] ?: throw IllegalStateException()) }
            toSolve.sortBy { it.second }
        }
        throw IllegalStateException()
    }

    fun part2(): Int {
        val checkpointNames = checkpoints.map { it.a }
        val toSolve = mutableListOf(listOf(0) to 0)
        while (toSolve.isNotEmpty()) {
            val (currentPath, currentWeight) = toSolve.removeFirst()
            if (currentPath.size == checkpoints.size + 1) { return currentWeight }
            val currentPoint = currentPath.last()
            val targets = checkpointNames.filter { it !in currentPath }
            for (target in targets) { toSolve += (currentPath + target) to currentWeight + (connections[currentPoint to target] ?: throw IllegalStateException()) }
            if (targets.isEmpty()) { toSolve += (currentPath + 0) to currentWeight + (connections[currentPoint to 0] ?: throw IllegalStateException()) }
            toSolve.sortBy { it.second }
        }
        throw IllegalStateException()
    }
}

fun main() {
    measuredNano { Day24.part1() }
    measuredNano { Day24.part2() }
}
