package day08

import java.io.File

private tailrec fun getPassChar(
    seed: String,
    at: Long
): Char {
    if (at < seed.length.toLong()) return seed[at.toInt()]

    var seedLength = seed.length.toLong()
    var previousSeedLength = seedLength
    var enlargeBy = 0
    while (seedLength <= at) {
        previousSeedLength = seedLength
        seedLength += ++enlargeBy
    }

    val newAt = 2 * enlargeBy - at - 2 + previousSeedLength

    return getPassChar(seed, newAt)
}

private fun getPass(
    seed: String,
    passwordStart: Long,
    passwordLength: Int
) : String {
    return (0..<passwordLength).joinToString("") { i -> getPassChar(seed, passwordStart + i).toString() }
}

fun day08() {
    val input = File("inputs/aoc26/day08.txt").readLines()
    val seed = input[0].substringAfter(": ")
    val passwordStart = input[1].substringAfter(": ").toInt()
    val passwordLength = input[2].substringAfter(": ").toInt()

    println(getPass(seed, passwordStart.toLong() - 1, passwordLength))
    println(getPass(seed, passwordStart + 100000000000000 - 1, passwordLength))
}
