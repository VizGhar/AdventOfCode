package aoc16

import measuredNano
import java.io.File
import java.lang.IllegalStateException

object Day25 {

    val instructions = File("inputs/aoc16/day25.txt").readLines().map { it.split(" ") }

    val registers = setOf("a", "b", "c", "d")
    val toggles = mapOf("cpy" to "jnz", "inc" to "dec", "dec" to "inc", "jnz" to "cpy", "tgl" to "inc")

    fun isRegister(t: String) = t in registers
    fun getValue(registers: IntArray, t: String) = t.toIntOrNull() ?: registers[t[0] - 'a']

    fun cpy(registers: IntArray, cpy: Array<String>) {
        if (!isRegister(cpy[2])) return
        registers[cpy[2][0] - 'a'] = getValue(registers, cpy[1])
    }

    fun inc(registers: IntArray, cpy: Array<String>) {
        if (!isRegister(cpy[1])) return
        registers[cpy[1][0] - 'a']++
    }

    fun dec(registers: IntArray, cpy: Array<String>) {
        if (!isRegister(cpy[1])) return
        registers[cpy[1][0] - 'a']--
    }

    fun jnz(registers: IntArray, cpy: Array<String>): Int {
        val a = getValue(registers, cpy[1])
        val b = getValue(registers, cpy[2])
        return if (a != 0) b else 1
    }

    fun List<Array<String>>.toggle(position: Int, registers: IntArray, cpy: Array<String>) {
        val pos = position + getValue(registers, cpy[1])
        if (pos !in 0..<size) return
        this[pos][0] = toggles[get(pos)[0]] ?: throw IllegalStateException()
    }

    fun part1(): Int {
        for (a in 0..Int.MAX_VALUE) {
            val r = intArrayOf(a, 0, 0, 0)
            var ip = 0
            val instructions = instructions.map { it.toTypedArray() }
            var checker = ""
            while (ip < instructions.size) {
                val i = instructions[ip]
                when (instructions[ip][0]) {
                    "cpy" -> { cpy(r, i); ip++ }
                    "inc" -> { inc(r, i); ip++ }
                    "dec" -> { dec(r, i); ip++ }
                    "jnz" -> { ip += jnz(r, i) }
                    "tgl" -> { instructions.toggle(ip, r, i); ip++ }
                    "out" -> { checker += getValue(r, i[1]); ip++}
                }
                if (!"01".repeat(50).startsWith(checker)) { break }
                if (checker.length == 100) { println(a); return a }
            }
        }
        return -1
    }
}

fun main() {
    measuredNano { Day25.part1() }
}
