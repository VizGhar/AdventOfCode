package day12

import java.io.File

fun main() {
    val input = File("inputs/aoc17/day12.txt").readLines().map {
        val key = it.substringBefore(" ")
        val targets = it.substringAfter("> ").split(", ")
        key to targets
    }

    // separated groups
    val groups = mutableListOf<Set<String>>()
    input.forEach { line -> groups += setOf(line.first) }

    // merging groups
    input.forEach { (key, targets) ->
        val containing = groups.first { it.contains(key) }
        val toMerge = groups.filter { group -> targets.any { it in group } }
        groups.removeAll(toMerge)
        groups.remove(containing)
        groups.add(containing + toMerge.flatten().toSet())
    }

    println(groups.first { "0" in it }.size)
    println(groups.size)
}