package day15

fun main() {
    var a = 722L
    var b = 354L

    var result = 0
    for (i in 0..<40000000) {
        a = (a * 16807 % 2147483647)
        b = (b * 48271 % 2147483647)
        val c = a.and(0b1111111111111111).xor(b.and(0b1111111111111111))
        if (c == 0L) result++
    }
    println(result)
}


fun partb() {
    var a = 722L
    var b = 354L

    var result = 0
    for (i in 0..<5000000) {
        do { a = (a * 16807 % 2147483647) } while (a % 4 != 0L)
        do { b = (b * 48271 % 2147483647) } while (b % 8 != 0L)
        val c = a.and(0b1111111111111111).xor(b.and(0b1111111111111111))
        if (c == 0L) result++
    }
    println(result)
}