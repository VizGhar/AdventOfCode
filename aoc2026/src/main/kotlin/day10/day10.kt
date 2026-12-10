package day10

import java.io.File
import java.util.PriorityQueue
import kotlin.collections.plusAssign

private fun solveRobot(startX: Int, startY: Int, labyrinth: List<String>): Long {
    val visited = mutableSetOf<Pair<Int, Int>>()
    val solve = mutableListOf(listOf(startX to startY))

    while (solve.isNotEmpty()) {
        val currentPath = solve.removeAt(0)
        val currentNode = currentPath.last()
        if (currentNode in visited) continue
        visited += currentNode

        val (x, y) = currentNode
        if (labyrinth[y][x] == 'S') {
            return currentPath.size - 1L
        }
        if (labyrinth[y][x] == '#') { continue }
        solve += listOf(currentPath + (x - 1 to y), currentPath + (x to y - 1), currentPath + (x + 1 to y), currentPath + (x to y + 1))
    }
    return Long.MIN_VALUE
}

private fun part1Solver(labyrinth: List<String>): Long {
    val robots = mutableListOf<Pair<Int, Int>>()
    for (y in labyrinth.indices) {
        for (x in labyrinth[y].indices) {
            when (labyrinth[y][x]) {
                '@' -> robots += x to y
            }
        }
    }
    return robots.sumOf { (x, y) -> solveRobot(x, y, labyrinth) }
}

private fun part2Solver(labyrinth: List<String>): Long {
    val width = labyrinth[0].length
    val robots = mutableListOf<Int>()
    val shelters = mutableListOf<Int>()

    for (y in labyrinth.indices) {
        for (x in labyrinth[y].indices) {
            when (labyrinth[y][x]) {
                '@' -> robots += y * width + x
                'S' -> shelters += y * width + x
            }
        }
    }

    fun isWall(cell: Int) = labyrinth[cell / width][cell % width] == '#'

    val distToShelter = IntArray(labyrinth.size * width) { Int.MAX_VALUE }
    val bfs = ArrayDeque<Int>()
    for (s in shelters) { distToShelter[s] = 0; bfs.addLast(s) }
    while (bfs.isNotEmpty()) {
        val cell = bfs.removeFirst()
        for (next in intArrayOf(cell - 1, cell + 1, cell - width, cell + width)) {
            if (!isWall(next) && distToShelter[next] == Int.MAX_VALUE) {
                distToShelter[next] = distToShelter[cell] + 1
                bfs.addLast(next)
            }
        }
    }

    fun IntArray.encode() = joinToString("") { it.toChar().toString() }

    fun heuristic(state: String): Int = state.maxOf { distToShelter[it.code] }

    val moves = intArrayOf(-1, 1, -width, width)
    val start = robots.toIntArray().encode()
    val bestCost = hashMapOf(start to 0)

    val open = PriorityQueue(compareBy<Triple<Int, Int, String>> { it.first }.thenByDescending { it.second })
    open += Triple(heuristic(start), 0, start)

    while (open.isNotEmpty()) {
        val (_, cost, state) = open.poll()
        if (cost > bestCost.getValue(state)) continue     // stale queue entry
        if (heuristic(state) == 0) return cost.toLong()   // every robot on an 'S'

        for (move in moves) {
            val next = IntArray(state.length) { i ->
                val cell = state[i].code
                if (isWall(cell + move)) cell else cell + move
            }
            val nextState = next.encode()
            val nextCost = cost + 1
            if (nextCost < (bestCost[nextState] ?: Int.MAX_VALUE)) {
                bestCost[nextState] = nextCost
                open += Triple(nextCost + heuristic(nextState), nextCost, nextState)
            }
        }
    }

    return Long.MIN_VALUE
}

private fun part1(labyrinths: List<List<String>>) = labyrinths.fold(1L) { acc, labyrinth -> acc * part1Solver(labyrinth) }
private fun part2(labyrinths: List<List<String>>) = labyrinths.fold(1L) { acc, labyrinth -> acc * part2Solver(labyrinth) }

fun main() {
    val labyrinths = mutableListOf(mutableListOf<String>())
    File("inputs/aoc26/day10.txt").readLines().forEach { line ->
        if (line.isEmpty()) { labyrinths += mutableListOf<String>(); return@forEach }
        labyrinths.last() += line
    }

    println(part1(labyrinths))
    println(part2(labyrinths))
}
