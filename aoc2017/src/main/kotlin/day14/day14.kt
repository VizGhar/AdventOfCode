package day14

import day10.knotHash
fun List<CharArray>.clear(x: Int, y: Int) {
    if (this[y][x] == '0') return
    this[y][x] = '0'
    if (x > 0) clear(x - 1, y)
    if (x < 127) clear(x + 1, y)
    if (y > 0) clear(x, y - 1)
    if (y < 127) clear(x, y + 1)
}

fun main() {
    val input = "wenycdww"

    val map = (0..127).map { "$input-$it".knotHash.joinToString("") { it.toString(2).padStart(8, '0') }.toCharArray() }
    println(map.sumOf { it.count { it == '1' } })

    var count = 0
    while (map.any { it.any { it == '1' } }) {
        val y = map.indexOfFirst { '1' in it }
        val x = map[y].indexOfFirst { it == '1' }
        map.clear(x, y)
        count++
    }

    println(count)
}
