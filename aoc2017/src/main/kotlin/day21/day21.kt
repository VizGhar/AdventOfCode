package day21

import java.io.File

fun List<String>.rotated() = List(size) { y -> this.map { it[size - y - 1] }.joinToString("") }
fun List<String>.flipped() = List(size) { y -> this[y].reversed() }

fun main() {
    val transMap = mutableMapOf<List<String>, List<String>>()
    File("inputs/aoc17/day21.txt").readLines().forEach { line ->
        val (inp, out) = line.split(" => ")
        val inpLines = inp.split("/")
        val inputs = listOf(
            inpLines,
            inpLines.rotated(),
            inpLines.rotated().rotated(),
            inpLines.rotated().rotated().rotated(),
            inpLines.flipped(),
            inpLines.flipped().rotated(),
            inpLines.flipped().rotated().rotated(),
            inpLines.flipped().rotated().rotated().rotated(),
        ).distinct()
        for (input in inputs) {
            transMap[input] = out.split("/")
        }
    }

    var map = listOf(charArrayOf('.', '#', '.'), charArrayOf('.','.', '#'), charArrayOf('#', '#', '#'))
    for (i in 0..<18) {
        println(map.joinToString(separator = "\n") {it.joinToString("")})
        println("---------------------------")
        if (map.size % 2 == 0) {
            val newMap = List((map.size / 2) * 3) { CharArray((map.size / 2) * 3) { '?' } }

            for (y in map.indices step 2) {
                for (x in map.indices step 2) {
                    val sq = List(2) { dy -> CharArray(2) { dx -> map[y + dy][x + dx] }.joinToString("") }
                    val transformed = transMap[sq] ?: error("")

                    val ty = (y / 2) * 3
                    val tx = (x / 2) * 3
                    for (dy in 0..<3) {
                        for (dx in 0..<3) {
                            newMap[ty + dy][tx + dx] = transformed[dy][dx]
                        }
                    }
                }
            }
            map = newMap
        } else {
            val newMap = List((map.size / 3) * 4) { CharArray((map.size / 3) * 4) { '?' } }

            for (y in map.indices step 3) {
                for (x in map.indices step 3) {
                    val sq = List(3) { dy -> CharArray(3) { dx -> map[y + dy][x + dx] }.joinToString("") }
                    val transformed = transMap[sq] ?: error("")

                    val ty = (y / 3) * 4
                    val tx = (x / 3) * 4
                    for (dy in 0..<4) {
                        for (dx in 0..<4) {
                            newMap[ty + dy][tx + dx] = transformed[dy][dx]
                        }
                    }
                }
            }
            map = newMap
        }
    }
    println(map.sumOf { it.count { it == '#' } })
}
