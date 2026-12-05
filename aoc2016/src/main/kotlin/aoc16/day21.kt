package aoc16

import measuredNano
import java.io.File

object Day21 {

    val input = File("inputs/aoc16/day21.txt").readLines().map { it.split(" ") }

    val rotateMap = intArrayOf(1, 2, 3, 4, 6, 7, 0, 1)
    val inverseRotateMap = intArrayOf(1, 1, 6, 2, 7, 3, 0, 4)

    fun CharArray.swap(a: Int, b: Int) { val help = this[a]; this[a] = this[b]; this[b] = help }
    fun CharArray.swap(a: Char, b: Char) = swap(indexOf(a), indexOf(b))
    fun CharArray.rotatedRight(n: Int) = (takeLast(n) + dropLast(n)).toCharArray()
    fun CharArray.rotatedLeft(n: Int) = (drop(n) + take(n)).toCharArray()
    fun CharArray.reversed(from: Int, to: Int) = (take(from) + drop(from).take(to-from+1).reversed() + drop(to+1)).toCharArray()
    fun CharArray.moved(from: Int, to: Int): CharArray { val char = get(from); val a = (take(from) + drop(from + 1)).toCharArray(); return (a.take(to) + char + a.drop(to)).toCharArray() }
    fun CharArray.rotated(c: Char): CharArray = rotatedRight(rotateMap[indexOf(c)])
    fun CharArray.inverseRotated(c: Char): CharArray = rotatedLeft(inverseRotateMap[indexOf(c)])

    fun part1(): String {
        var password = "abcdefgh".toCharArray()
        for (line in input) {
            when {
                line[0] == "swap" && line[1] == "position" -> password.swap(line[2].toInt(), line[5].toInt())
                line[0] == "swap" && line[1] == "letter" -> password.swap(line[2][0], line[5][0])
                line[0] == "rotate" && line[1] == "left" -> password = password.rotatedLeft(line[2].toInt())
                line[0] == "rotate" && line[1] == "right" -> password = password.rotatedRight(line[2].toInt())
                line[0] == "rotate" && line[1] == "based" -> password = password.rotated(line[6][0])
                line[0] == "reverse" -> password = password.reversed(line[2].toInt(), line[4].toInt())
                line[0] == "move" -> password = password.moved(line[2].toInt(), line[5].toInt())
            }
        }
        return password.joinToString("")
    }


    fun part2(): String {
        var password = "fbgdceah".toCharArray()
        for (line in input.reversed())
            when {
                line[0] == "swap" && line[1] == "position" -> password.swap(line[2].toInt(), line[5].toInt())
                line[0] == "swap" && line[1] == "letter" -> password.swap(line[2][0], line[5][0])
                line[0] == "rotate" && line[1] == "left" -> password = password.rotatedRight(line[2].toInt())
                line[0] == "rotate" && line[1] == "right" -> password = password.rotatedLeft(line[2].toInt())
                line[0] == "rotate" && line[1] == "based" -> password = password.inverseRotated(line[6][0])
                line[0] == "reverse" -> password = password.reversed(line[2].toInt(), line[4].toInt())
                line[0] == "move" -> password = password.moved(line[5].toInt(), line[2].toInt())
            }
        return password.joinToString("")
    }
}

fun main() {
    measuredNano { Day21.part1() }
    measuredNano { Day21.part2() }
}
