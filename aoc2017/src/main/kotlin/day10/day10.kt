package day10

import java.io.File
import kotlin.collections.iterator
import kotlin.div
import kotlin.io.iterator
import kotlin.rem
import kotlin.text.iterator

private const val listSize = 256

//fun main() {
//    val input = File("inputs/aoc17/day10.txt").readLines()[0].split(",").map { it.toInt() }
//
//    val list = MutableList(listSize) { it }
//
//    var currentPosition = 0
//    var skipSize = 0
//
//    for (length in input) {
//        for (i in 0..<length / 2) {
//            // swap i with currentPosition + length
//            val h = list[(currentPosition + i) % listSize]
//            list[(currentPosition + i) % listSize] = list[(currentPosition + length - i - 1) % listSize]
//            list[(currentPosition + length - i - 1) % listSize] = h
//        }
//        currentPosition += length + skipSize
//        skipSize++
//    }
//
//    println(list[0] * list[1])
//}

val String.knotHash: List<Int> get() {
    val input = (map { it.code }
        .joinToString(",") + ",17,31,73,47,23")
        .split(",").map { it.toInt() }

    val list = MutableList(listSize) { it }

    var currentPosition = 0
    var skipSize = 0

    repeat(64) {
        for (length in input) {
            for (i in 0..<length / 2) {
                // swap i with currentPosition + length
                val h = list[(currentPosition + i) % listSize]
                list[(currentPosition + i) % listSize] = list[(currentPosition + length - i - 1) % listSize]
                list[(currentPosition + length - i - 1) % listSize] = h
            }
            currentPosition += length + skipSize
            skipSize++
        }
    }

    val reduced = list.chunked(16).map { it.reduce { a, b -> a.xor(b) } }
    return reduced
}

fun main() {
    val knotHash = File("inputs/aoc17/day10.txt").readText().knotHash
    println(knotHash.joinToString("") { it.toString(16).padStart(2, '0') })
}