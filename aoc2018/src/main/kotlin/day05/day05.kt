package day05

import java.io.File

private fun react(input: String): String {
    var input = input
    var index = 0
    while (index < input.length - 1) {
        val iA = input[index]
        val iB = input[index + 1]
        if (iA.uppercase() != iB.uppercase()) { index++; continue }     // not matching element
        if (iA.isLowerCase() == iB.isLowerCase()) { index++; continue } // not opposite polarity
        input = input.removeRange(index, index+2)
        index = maxOf(0, index - 1)
    }
    return input
}

fun day05() {
    val input = File("inputs/aoc18/day05.txt").readText()
    println(react(input).length)
    println(('a'..'z').minOf { react(input.replace("$it", "", true)).length })
}
