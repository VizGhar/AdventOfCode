package day09

import java.io.File

private val input by lazy { File("inputs/aoc26/day09.txt").readLines() }
private val w get() = input[0].length
private val h get() = input.size
private val fullSize get() = w * h
private val Int.x get() = this % w
private val Int.y get() = this / w

private val Int.left get() = if (x > 0) this - 1 else null
private val Int.top get() = if (y > 0) this - w else null
private val Int.right get() = if (x < w - 1) this + 1 else null
private val Int.bottom get() = if (y < h - 1) this + w else null

private fun localHeuristic(cycleDetector: CycleDetector, id: Int): List<Pair<Int, Int>> {
    val newConnections = mutableListOf<Pair<Int, Int>>()
    val isConnectedTo = cycleDetector.connections(id)
    if (isConnectedTo.size == 2) return newConnections
    val missingConnectionCount = 2 - isConnectedTo.size
    val canConnectTo = listOfNotNull(id.left, id.top, id.right, id.bottom).filter { neighbor ->
        cycleDetector.canConnect(id, neighbor)
    }
    if (canConnectTo.size == missingConnectionCount) {
        for (target in canConnectTo) {
            cycleDetector.connect(id, target)
            newConnections += id to target
            for (t2 in listOfNotNull(target.left, target.top, target.right, target.bottom)) {
                newConnections += localHeuristic(cycleDetector, t2)
            }
        }
    }
    return newConnections
}

private fun fullHeuristic(cycleDetector: CycleDetector): List<Pair<Int, Int>> {
    val newConnections = mutableListOf<Pair<Int, Int>>()
    for (id in 0..<fullSize) {
        newConnections += localHeuristic(cycleDetector, id)
    }
    return newConnections
}

private fun scoreBoard(cycleDetector: CycleDetector): Long {
    return (0..<h).sumOf { y ->
        (0..<w).sumOf { x ->
            val index = y * w + x
            val connections = cycleDetector.connections(index)
            val points = (when {
                index.left in connections && index.top in connections -> 13L
                index.left in connections && index.right in connections -> 3L
                index.left in connections && index.bottom in connections -> 7L
                index.top in connections && index.right in connections -> 11L
                index.top in connections && index.bottom in connections -> 2L
                index.right in connections && index.bottom in connections -> 5L
                else -> 0L
            })
            points * (x * 1000 + y + 1)
        }
    }
}

private fun recurse(cycleDetector: CycleDetector): Boolean {
    val heuristicConnections = fullHeuristic(cycleDetector)
    if (cycleDetector.solved()) return true
    outer@ for (id in 0..<fullSize) {
        val targets = listOfNotNull(id.left, id.top, id.right, id.bottom).filter { cycleDetector.canConnect(id, it) }
        if (targets.isEmpty()) continue
        for (target in targets) {
            cycleDetector.connect(id, target)
            if (recurse(cycleDetector)) return true
            cycleDetector.disconnect(id, target)
        }
        break@outer
    }
    heuristicConnections.forEach { (a, b) -> cycleDetector.disconnect(a, b) }
    return false
}

private fun part1(cycleDetector: CycleDetector): Long {
    cycleDetector.setResolutionMethod(CycleResolutionMethod.MultipleCycles)
    fullHeuristic(cycleDetector)
    return scoreBoard(cycleDetector)
}

private fun part2(cycleDetector: CycleDetector): Long {
    cycleDetector.setResolutionMethod(CycleResolutionMethod.SingleCycle)
    recurse(cycleDetector)
    return scoreBoard(cycleDetector)
}

fun main() {
    val cycleDetector = CycleDetector(w * h, CycleResolutionMethod.MultipleCycles)
    for (y in 0..<h) {
        for (x in 0..<w) {
            val index = y * w + x
            when(input[y][x]) {
                '|' -> { cycleDetector.connect(index, index.bottom!!); cycleDetector.connect(index, index.top!!)    }
                '-' -> { cycleDetector.connect(index, index.left!!);   cycleDetector.connect(index, index.right!!)  }
                'F' -> { cycleDetector.connect(index, index.right!!);  cycleDetector.connect(index, index.bottom!!) }
                '7' -> { cycleDetector.connect(index, index.left!!);   cycleDetector.connect(index, index.bottom!!) }
                'L' -> { cycleDetector.connect(index, index.right!!);  cycleDetector.connect(index, index.top!!)    }
                'J' -> { cycleDetector.connect(index, index.left!!);   cycleDetector.connect(index, index.top!!)    }
                '#' -> { cycleDetector.disableGroup(index) }
            }
        }
    }

    println(part1(cycleDetector))
    println(part2(cycleDetector))
}