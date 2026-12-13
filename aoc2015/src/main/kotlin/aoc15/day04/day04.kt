package aoc15.day04

import java.io.File
import java.security.MessageDigest

fun main() {
    val input =  File("inputs/aoc15/day04.txt").readText()
    val md = MessageDigest.getInstance("MD5")

    fun find(from: Int, size: Int) =
        (from..Int.MAX_VALUE).first{ md.digest("$input$it".toByteArray()).toHexString().startsWith("0".repeat(size)) }

    println(find(0, 5))
    println(find(0, 6))
}
