package day09

import java.io.File

fun main() {
    val input = File("inputs/aoc17/day09.txt").readLines()

    val c1 = input.map { line ->
        var ignoreNext = false
        var inGarbage = false
        var depth = 0
        var score = 0
        var removal = 0
        for (c in line) {
            when {
                ignoreNext -> ignoreNext = false
                c == '!' -> ignoreNext = true
                inGarbage && c == '>' -> inGarbage = false
                inGarbage -> { removal++ }
                c == '<' -> inGarbage = true
                c == '{' -> depth++
                c == '}' -> score += depth--
            }
        }
        score to removal
    }[0]

    println(c1.first)
    println(c1.second)
}