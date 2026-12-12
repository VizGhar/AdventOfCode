package day12

import java.io.File
import java.util.PriorityQueue
import kotlin.comparisons.compareBy

private const val LEFT = 1 shl 0
private const val TOP = 1 shl 1
private const val RIGHT = 1 shl 2
private const val BOTTOM = 1 shl 3

private val input by lazy { File("inputs/aoc26/day12.txt").readLines() }
private var roomSize = 0

private data class Room(val recursiveMode: List<String>, val distances: Map<Int, Long>)

private fun solveRoom(mundaneMode: List<String>): Map<Int, Long> {
    val distances = mutableMapOf<Int, Long>()

    val doors = listOf(
        LEFT to (0 to mundaneMode.size/2),
        TOP to (mundaneMode[0].length/2 to 0),
        RIGHT to (mundaneMode[0].length - 1 to mundaneMode.size/2),
        BOTTOM to (mundaneMode[0].length/2 to mundaneMode.size - 1)
    )

    for (d in doors) {
        val (mark, initialPosition) = d
        val solve = ArrayDeque<Pair<Pair<Int, Int>, Int>>()
        solve.add(initialPosition to 0)
        val visited = mutableSetOf<Pair<Int, Int>>()
        while (solve.isNotEmpty()) {
            val (current, depth) = solve.removeAt(0)
            val (x, y) = current
            if (x !in mundaneMode[0].indices || y !in mundaneMode.indices) { continue }
            if (visited.contains(current)) continue
            if (mundaneMode[y][x] == '#') continue
            visited += current

            for (door in doors) {
                if (door == d) continue
                if (current == door.second) {
                    val id = mark or door.first
                    distances[id] = minOf(depth.toLong() + 1, distances.getOrElse(id) { Long.MAX_VALUE })
                }
            }

            solve.add((x - 1 to y) to depth + 1)
            solve.add((x + 1 to y) to depth + 1)
            solve.add((x to y - 1) to depth + 1)
            solve.add((x to y + 1) to depth + 1)
        }
    }
    return distances
}

private val rooms by lazy {
    val result = mutableMapOf<Char, Room>()
    var i = 0
    while (i < input.size) {
        val roomName = input[i].substringAfter('"')[0]
        val recursiveMode = input.drop(i + 2).takeWhile { it.isNotBlank() }
        val mundaneMode = input.drop(i + 3 + recursiveMode.size).takeWhile { it.isNotBlank() }
        result += roomName to Room(recursiveMode, solveRoom(mundaneMode))
        roomSize = recursiveMode.size
        i += 5 + recursiveMode.size + mundaneMode.size
    }
    result
}

private data class MemoObject(val roomId: Char, val depth: Int, val sideFrom: Int, val sideTo: Int)
private val memo = mutableMapOf<MemoObject, Long>()

private data class Position(val x: Int, val y: Int, val sourceDirection: Int)

private fun shortestDistance(
    roomId: Char = 'T',
    currentDepth: Int = 0,
    sideFrom: Int = LEFT,
    sideTo: Int = RIGHT,
    maxDepth: Int = 9
): Long {
    val currentRoom = rooms[roomId] ?: error("No such room (roomID: $roomId)")
    if (currentDepth == maxDepth) return currentRoom.distances[sideFrom or sideTo] ?: Long.MAX_VALUE

    val memoObject = MemoObject(roomId, currentDepth, sideFrom, sideTo)
    memo[memoObject]?.let { return  it }

    val map = currentRoom.recursiveMode

    // position at this depth to its distance
    val solve = PriorityQueue(compareBy<Pair<Position, Long>> { it.second })
    val visited = mutableSetOf<Position>()

    if (sideFrom == LEFT) map.indices.forEach { solve.add(Position(0, it, LEFT) to 0L) }
    if (sideFrom == TOP) map[0].indices.forEach { solve.add(Position(it, 0, TOP) to 0L) }
    if (sideFrom == RIGHT) map.indices.forEach { solve.add(Position(map[0].length - 1, it, RIGHT) to 0L) }
    if (sideFrom == BOTTOM) map[0].indices.forEach { solve.add(Position(it, map.size - 1, BOTTOM) to 0L) }

    val targetX = if (sideTo == LEFT) -1 else if (sideTo == RIGHT) map[0].length else Int.MAX_VALUE
    val targetY = if (sideTo == TOP) -1 else if (sideTo == BOTTOM) map.size else Int.MAX_VALUE

    while (solve.isNotEmpty()) {
        val (currentPos, distance) = solve.poll()
        if (currentPos in visited) continue
        val (x, y, from) = currentPos

        if (x == targetX || y == targetY) { return distance.also { memo[memoObject] = it } } // x and y can be outside grid because im heading there
        if (x !in map[0].indices || y !in map.indices) { continue }                          // but not when expanding

        val currentRoomId = currentRoom.recursiveMode[y][x]

        shortestDistance(currentRoomId, currentDepth + 1, from, LEFT, maxDepth).takeIf { it != Long.MAX_VALUE }
            ?.let { solve.add(Position(x - 1, y, RIGHT) to distance + it) }
        shortestDistance(currentRoomId, currentDepth + 1, from, TOP, maxDepth).takeIf{ it != Long.MAX_VALUE }
            ?.let { solve.add(Position(x, y - 1, BOTTOM) to distance + it) }
        shortestDistance(currentRoomId, currentDepth + 1, from, RIGHT, maxDepth).takeIf { it != Long.MAX_VALUE }
            ?.let { solve.add(Position(x + 1, y, LEFT) to distance + it) }
        shortestDistance(currentRoomId, currentDepth + 1, from, BOTTOM, maxDepth).takeIf { it != Long.MAX_VALUE }
            ?.let { solve.add(Position(x, y + 1, TOP) to distance + it) }
    }

    return Long.MAX_VALUE.also { memo[memoObject] = it; }
}

fun main() {
    println(shortestDistance() - 1)
}
