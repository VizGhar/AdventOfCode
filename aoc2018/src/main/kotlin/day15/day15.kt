package day15

import java.io.File
import java.util.PriorityQueue

private val comparator = compareBy<Creature> { it.y }.thenBy { it.x }

private val input = File("inputs/aoc18/day15.txt").readLines()

private val heuristicDistances = Array(input.size) { Array(input[0].length) { Array(input.size) { Array(input[0].length) { Int.MAX_VALUE } } } }

private val lookup = listOf(0 to -1, -1 to 0, 1 to 0, 0 to 1)

private fun findHeuristicDistance(sourceX: Int, sourceY: Int) {
    val solving = ArrayDeque(listOf((sourceX to sourceY) to 0))
    val solved = mutableSetOf<Pair<Int, Int>>()
    while (solving.isNotEmpty()) {
        val (current, depth) = solving.removeFirst()
        if (current in solved) continue
        solved += current

        val (x, y) = current

        heuristicDistances[sourceY][sourceX][y][x] = depth

        solving += lookup.mapNotNull { (dx, dy) ->
            (x + dx to y + dy).takeIf { input[it.second][it.first] != '#' }?.let { it to depth + 1}
        }
    }
}

private fun generateHeatMaps() {
    for (y1 in input.indices) {
        for (x1 in input[0].indices) {
            if (input[y1][x1] == '#') continue
            findHeuristicDistance(x1, y1)
        }
    }
}

private enum class CreatureType { ELF, GOBLIN }

private data class Creature(val id: Int, var x: Int, var y: Int, val type: CreatureType, var hp: Int = 200)

private fun tick(
    creatures: PriorityQueue<Creature>,
    elfAttack: Int
): Pair<PriorityQueue<Creature>, Boolean> {
    val result = mutableListOf<Creature>()
    var roundComplete = true

    data class Node(val x: Int, val y: Int, val initialDirection: Int?)

    outer@ while (creatures.isNotEmpty()) {
        val currentCreature = creatures.poll()
        val creatureObstacles = result + creatures
        if (creatureObstacles.none { it.type != currentCreature.type }) roundComplete = false

        fun isEnemyAdjacent(x: Int, y: Int) = lookup.any { (dx, dy) ->
            creatureObstacles.any { it.type != currentCreature.type && it.x == x + dx && it.y == y + dy }
        }

        var layer = listOf(Node(currentCreature.x, currentCreature.y, null))
        val visited = mutableSetOf(currentCreature.x to currentCreature.y)

        while (layer.isNotEmpty()) {
            val target = layer.filter { isEnemyAdjacent(it.x, it.y) }
                .minWithOrNull(compareBy<Node>({ it.y }, { it.x }))

            if (target != null) {
                val id = target.initialDirection
                val newCreature = id?.let {
                    currentCreature.copy(x = currentCreature.x + lookup[id].first, y = currentCreature.y + lookup[id].second)
                } ?: currentCreature

                result += newCreature

                val toAttack = creatureObstacles.filter { enemy ->
                    enemy.type != newCreature.type && lookup.any { (dx, dy) -> enemy.x == newCreature.x + dx && enemy.y == newCreature.y + dy } }
                    .minWithOrNull(compareBy<Creature>({ it.hp }, { it.y }, { it.x }))

                toAttack?.let {
                    it.hp -= if (currentCreature.type == CreatureType.ELF) elfAttack else 3
                    if (it.hp <= 0) {
                        result -= it
                        creatures -= it
                    }
                }

                continue@outer
            }

            val next = mutableListOf<Node>()
            for ((x, y, id) in layer) {
                for (i in lookup.indices) {
                    val tx = x + lookup[i].first
                    val ty = y + lookup[i].second
                    if (input[ty][tx] == '#' || (tx to ty) in visited) continue
                    if (creatureObstacles.any { it.x == tx && it.y == ty }) continue
                    visited += tx to ty
                    next += Node(tx, ty, id ?: i)
                }
            }
            layer = next
        }

        result += currentCreature
    }
    return PriorityQueue(comparator).apply { this.addAll(result) } to roundComplete
}

fun main() {
    generateHeatMaps()
    var creatures = PriorityQueue(comparator)
    var id = 0
    for (y in input.indices) { for (x in input[0].indices) {
        when(input[y][x]) {
            'G' -> creatures += Creature(id++, x, y, CreatureType.GOBLIN)
            'E' -> creatures += Creature(id++, x, y, CreatureType.ELF)
        }
    }}

    val copy = creatures.map { it.copy() }

    var turn = 0
    while(true) {
        val (next, roundComplete) = tick(creatures, 3)
        creatures = next
        if (roundComplete) turn++
        if (creatures.all { it.type == creatures.first().type }) break
    }
    println(turn * creatures.sumOf { it.hp })


    val requiredElves = copy.count { it.type == CreatureType.ELF }
    var elfAttack = 3
    outer@ while(true) {
        elfAttack++
        creatures.clear()
        creatures += copy.map { it.copy() }
        turn = 0
        while(true) {
            val (next, roundComplete) = tick(creatures, elfAttack)
            creatures = next
            if (roundComplete) turn++
            if (creatures.count { it.type == CreatureType.ELF } < requiredElves) {
                break
            }
            if (creatures.all { it.type == CreatureType.ELF }) {
                break@outer
            }
        }
    }
    println(turn * creatures.sumOf { it.hp })
}
