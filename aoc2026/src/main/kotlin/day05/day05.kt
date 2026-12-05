package day05

import java.io.File

private fun solve(
    operations: List<(String) -> String>,
    maxIterations: Int = Int.MAX_VALUE,
    maxLength: Int = Int.MAX_VALUE
): Int {
    val solutions = mutableSetOf<String>()
    var toSolve = mutableSetOf("0")

    repeat(maxIterations) {
        if (toSolve.isEmpty()) return@repeat
        val newQueue = mutableSetOf<String>()
        toSolve.forEach { num ->
            solutions += num
            newQueue += operations.mapNotNull { operation -> operation(num).takeIf { it.length <= maxLength && it !in solutions } }
        }
        toSolve = newQueue
    }
    return (solutions + toSolve).sumOf { it.toInt() }
}

fun day05() {
    val input: List<(String) -> String> = File("inputs/aoc26/day05.txt").readLines()[0]
        .split(" ")
        .map {
            val value = it.trim('[', ']')
            when {
                value[0] == '*' -> { { display -> (display.toInt() * value[1].digitToInt()).toString() } }
                value[0] == '/' -> { { display ->  (display.toInt() / value[1].digitToInt()).toString() } }
                value.length > 1 && value[1] == '-' -> { { display ->  display.replace(value[0], value[3]) } }
                value[0] == 'o' -> { { display ->  display.toInt().toString(8) } }
                value[0] == 'b' -> { { display -> if (display.length == 1) "0" else display.dropLast(1) } }
                else -> { { display -> if (display == "0") value[0].toString() else display + value[0].toString() } }
            }
        }
    println(solve(operations = input, maxIterations = 3))
    println(solve(operations = input, maxLength = 4))
}