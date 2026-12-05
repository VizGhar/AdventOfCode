package day22

//import java.io.File
//
//fun main() {
//    val file = File("inputs/aoc17/day22.txt").readLines()
//    val input = file
//        .flatMapIndexed { y, line -> line.mapIndexedNotNull { x, ch -> if (ch == '#') x to y else null } }
//        .toMutableSet()
//
//    var x = file[0].length / 2
//    var y = file.size / 2
//    var direction = 0
//
//    var count = 0
//    for(i in 0..<10000) {
//        val infected = (x to y) in input
//        direction = (direction + 4 + if (infected) 1 else -1) % 4
//        if (infected) { input -= (x to y) } else { input += (x to y); count++ }
//        when(direction) {
//            0 -> y-- // up
//            1 -> x++ // right
//            2 -> y++ // down
//            3 -> x-- // left
//        }
//    }
//
//    println(count)
//}

import java.io.File

enum class Status { Clean, Weakened, Infected, Flagged }

fun main() {
    val file = File("inputs/aoc17/day22.txt").readLines()
    val input = file
        .flatMapIndexed { y, line -> line.mapIndexedNotNull { x, ch -> if (ch == '#') x to y else null } }
        .toMutableSet()
        .associateWith { Status.Infected }
        .toMutableMap()

    var x = file[0].length / 2
    var y = file.size / 2
    var direction = 0

    var count = 0
    for(i in 0..<10000000) {
        val status = input[x to y] ?: Status.Clean
        when(status) {
            Status.Clean -> { direction--; input[x to y] = Status.Weakened }
            Status.Weakened -> { count++; input[x to y] = Status.Infected }
            Status.Infected -> { direction++; input[x to y] = Status.Flagged }
            Status.Flagged -> { direction+=2; input.remove(x to y) }
        }
        direction = (direction + 4) % 4
        when(direction) {
            0 -> y-- // up
            1 -> x++ // right
            2 -> y++ // down
            3 -> x-- // left
        }
    }

    println(count)
}
