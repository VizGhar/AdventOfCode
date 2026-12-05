package day03

import java.io.File

fun day03() {
    val input = File("inputs/aoc26/day03.txt").readLines()
    val size = input.size

    var zeroCount = 0
    var count = 0
    for (y in 0..<size - 1) {
        for (x in 0..<size - 1) {
            for (maxOffset in 1..<minOf(size - x, size - y)) {
                for (offset in 0..<maxOffset) {
                    if (input[y][x + offset] != '#') continue
                    if (input[y + offset][x + maxOffset] != '#') continue
                    if (input[y + maxOffset][x + maxOffset - offset] != '#') continue
                    if (input[y + maxOffset - offset][x] != '#') continue
                    if (offset == 0) zeroCount++
                    count++
                }
            }
        }
    }

    println(zeroCount)
    println(count)
}