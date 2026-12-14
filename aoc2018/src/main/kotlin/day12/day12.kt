package day12

import java.io.File

fun main() {
    val input = File("inputs/aoc18/day12.txt").readLines()
    var state = input[0].substringAfter(": ")
        .mapIndexedNotNull { index, s -> if (s == '#') index else null }
        .toSet()
    val stateChanges = input.drop(2).associate { val (from, to) = it.split(" => "); from to to[0] }

    var iteration = 0
    var part1 = 0
    while (true) {
        val newState = mutableSetOf<Int>()
        state.forEach { index ->
            val neighbourhood = (index - 4..index + 4).map { if (it in state) '#' else '.' }
            val templates = neighbourhood.windowed(5).map { it.joinToString("") }
            templates.forEachIndexed { i, chars ->
                if (stateChanges[chars] == '#') {
                    newState.add(index - 2 + i)
                }
            }
        }
        if (newState.map { it - 1 }.toSet() == state) break
        if (iteration == 20) part1 = state.sum()
        state = newState
        iteration++
    }
    println(part1)

    val addIterations = 50000000000L - iteration
    println(state.sum() + addIterations * state.count())

}