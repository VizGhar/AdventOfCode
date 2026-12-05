package day07

import java.io.File

fun getWeight(
    tree: Map<String, Pair<Int, List<String>>>,
    node: String
): Int {
    val metadata = tree[node]!!
    if (metadata.second.isEmpty()) return metadata.first
    else return metadata.first + metadata.second.sumOf { getWeight(tree, it) }
}

fun main() {
    val visited = mutableSetOf<String>()
    val input = File("inputs/aoc17/day07.txt").readLines().associate {
        val id = it.substringBefore(" ")
        val weight = it.substringAfter("(").substringBefore(")").toInt()
        val subnodes = it.substringAfter(")").substringAfter("-> ").split(", ")
        visited += subnodes
        id to (weight to subnodes.filter { it.isNotEmpty() })
    }

    // part A
    println((input.keys - visited).first())

    // node -> subnode + diff
    val unbalanced = mutableMapOf<String, Pair<String, Int>>()
    for ((node, value) in input) {
        if (value.second.isEmpty()) continue

        val weights = mutableListOf<Int>()
        for (subnodeName in value.second) {
            weights += getWeight(input, subnodeName)
        }
        // 1232
    }
}