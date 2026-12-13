package aoc15.day05

import java.io.File

private val String.isNice: Boolean get() =
    count { it in "aeiou" } >= 3 &&
            windowed(2).any { it[0] == it[1] } &&
            listOf("ab", "cd", "pq", "xy").none { it in this }

fun main() {
    val input =  File("inputs/aoc15/day05.txt").readLines()
    println(input.count { it.isNice })
    println(input.count { text ->
        val variants = text.windowed(2)
        val picked = variants.distinct().filter { a -> variants.count { it == a } > 1 }
        val a = picked.any { pick ->
            Regex(Regex.escape(pick))
                .findAll(text)
                .map { it.range.first }
                .toList()
                .windowed(2)
                .any { it[0] + 1 < it[1] }
        }

        a && text.windowed(3).any { it[0] == it[2] }
    })
}
