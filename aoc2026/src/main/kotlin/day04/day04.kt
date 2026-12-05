package day04

import java.io.File

fun String.score(): Int {
    for (chunkSize in 1 until length) {
        val chunks = chunked(chunkSize)
        if ((0..<chunkSize).any { i ->
                chunks.mapNotNull { if (i >= it.length || it[i] == '?') null else it[i] }.distinct().size > 1
            }
        ) continue
        return chunkSize
    }
    return length
}

fun day04() {
    val input = File("inputs/aoc26/day04.txt").readLines()
    println(input.sumOf { it.score() })
    println(input.joinToString("").score())
}