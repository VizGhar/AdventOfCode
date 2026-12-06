package day06

import java.io.File
import kotlin.math.roundToInt

private typealias Pos = Pair<Int, Int>
private fun <T> Array<Array<T>>.find(value: T): Pair<Int, Int> {
    val y = indexOfFirst { it.contains(value) }
    return get(y).indexOf(value) to y
}

private val Pos.x get() = first
private val Pos.y get() = second
private val Pos.string get() = "$x,$y"

private fun affineProjection(p1: Pos, p2: Pos, p3: Pos, p1N: Pos, p2N: Pos, p3N: Pos, p: Pos): Pos {
    val denominator: Int = (p2.y - p3.y) * (p1.x - p3.x) + (p3.x - p2.x) * (p1.y - p3.y)
    val w1 = ((p2.y - p3.y) * (p.x - p3.x) + (p3.x - p2.x) * (p.y - p3.y)).toDouble() / denominator
    val w2 = ((p3.y - p1.y) * (p.x - p3.x) + (p1.x - p3.x) * (p.y - p3.y)).toDouble() / denominator
    val w3 = 1.0 - w1 - w2
    val newX = w1 * p1N.x + w2 * p2N.x + w3 * p3N.x
    val newY = w1 * p1N.y + w2 * p2N.y + w3 * p3N.y
    return newX.roundToInt() to newY.roundToInt()
}

fun day06() {
    val connections = mutableMapOf<String, MutableSet<String>>()
    File("inputs/aoc26/day06.txt").readLines().forEach { line ->
        val source = line.substringBefore("-")
        val targets = line.substringAfter("-").split(",")
        targets.forEach { target ->
            connections.getOrPut(source) { mutableSetOf() }.also { it += target }
            connections.getOrPut(target) { mutableSetOf() }.also { it += source }
        }
    }

    val size = kotlin.math.sqrt(connections.size.toDouble()).toInt()
    val corner = connections.filter { it.value.size == 2 }.toList()[0]
    val (cornerA, cornerNeighbors) = corner
    val (cornerB, cornerC) = cornerNeighbors.toList()

    val result = Array(size) { Array(size) { "" } }

    fun removeConnection(a: String, b: String) { connections[a]?.let {it -= b}; connections[b]?.let{ it -= a } }
    fun unresolvedConnections(x: Int, y: Int) = if (x < 0 || y < 0) emptySet() else connections[result[y][x]] ?: emptySet()

    result[0][0] = cornerA; result[1][0] = cornerB; result[0][1] = cornerC
    removeConnection(cornerA, cornerB)
    removeConnection(cornerA, cornerC)

    for (i in 3..<size*size) {
        val y = if (i < size * 2) i % 2 else 2 + (i - size * 2) / size
        val x = if (i < size * 2) i / 2 else i % size

        val top = unresolvedConnections(x, y - 1)
        val left = unresolvedConnections(x - 1, y)

        val candidates = when {
            top.isEmpty() -> left
            left.isEmpty() -> top
            else -> top intersect left
        }

        val c = candidates.single()

        if (x > 0) removeConnection(c, result[y][x - 1])
        if (y > 0) removeConnection(c, result[y - 1][x])

        result[y][x] = c
    }

    println(result[size / 2][size / 2])
    println(affineProjection(result.find("1"), result.find("2"), result.find("3"), 47 to 30, 29 to 59, 56 to 35, result.find("2026")).string)
}
