package day23

import java.io.File
//import java.io.File
//import kotlin.math.absoluteValue
//import kotlin.math.sqrt
//
//class Processor {
//    val registers = "abcdefgh".associateWith { 0L }.toMutableMap()
//    operator fun get(valueOf: String) = valueOf.toLongOrNull() ?: registers[valueOf[0]] ?: 0L
//    operator fun set(key: String, value: Long) { registers[key[0]] = value }
//    var line = 0L
//}
//
//sealed interface Instruction {
//    data class Set(val x: String, val y: String): Instruction { override fun act(processor: Processor) { processor[x] = processor[y]; processor.line++ }}
//    data class Sub(val x: String, val y: String): Instruction { override fun act(processor: Processor) { processor[x] = processor[x] - processor[y]; processor.line++ }}
//    data class Mul(val x: String, val y: String): Instruction { override fun act(processor: Processor) { processor[x] = processor[x] * processor[y]; processor.line++ }}
//    data class Jnz(val x: String, val y: String): Instruction { override fun act(processor: Processor) { if (processor[x] != 0L) processor.line += processor[y] else processor.line++ }}
//
//    fun act(processor: Processor)
//}
//
//fun isPrimeUsingUsingIteration(num: Int): Boolean {
//    if (num < 2) return false
//    val sqrt = sqrt(num.toDouble()).toInt()
//    for (i in 2..sqrt) {
//        if (num % i == 0) {
//            return false        }
//    }
//    return true
//}
//
//fun main() {
//    // {a=1, b=109900, c=126900, d=2, e=54950, f=1, g=0, h=0}
//    println((109900..126900 step 17).count { num -> !isPrimeUsingUsingIteration(num) })
//
//    val processor = Processor()
//    val instructions = File("inputs/aoc17/day23.txt").readLines().map { line ->
//        val (inst, a, b) = line.split(" ")
//        when(inst) {
//            "set" -> Instruction.Set(a, b)
//            "sub" -> Instruction.Sub(a, b)
//            "mul" -> Instruction.Mul(a, b)
//            "jnz" -> Instruction.Jnz(a, b)
//            else -> error("Unknown operation")
//        }
//    }
//    processor.registers['a'] = 1L
//    while (processor.line in 0..<instructions.size) {
//        val instruction = instructions[processor.line.toInt()]
//        instruction.act(processor)
//        if (processor.line == 14L && 0L == processor.registers['g']!!) {
//            println(processor.registers)
//        }
//    }
//    println(processor.registers['h']!!)
//}
