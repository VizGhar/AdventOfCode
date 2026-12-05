package day18

import java.io.File

//data class Processor(
//    val registers: MutableMap<String, Long> = mutableMapOf(),
//    var currentInstruction: Long = 0L,
//    var memory: Long = 0
//) {
//
//    fun get(value: String): Long =
//        value.toLongOrNull() ?:
//        registers.getOrPut(value) { 0L }
//
//}
//
//sealed interface Inst {
//
//    fun invoke(processor: Processor)
//
//    data class Snd(val x: String) : Inst { override fun invoke(processor: Processor) { processor.memory = processor.get(x); processor.currentInstruction++ } }
//    data class Set(val x: String, val y: String): Inst { override fun invoke(processor: Processor) { processor.registers[x] = processor.get(y); processor.currentInstruction++ } }
//    data class Add(val x: String, val y: String): Inst { override fun invoke(processor: Processor) { processor.registers[x] = processor.get(x) + processor.get(y); processor.currentInstruction++ } }
//    data class Mul(val x: String, val y: String): Inst { override fun invoke(processor: Processor) { processor.registers[x] = processor.get(x) * processor.get(y); processor.currentInstruction++ } }
//    data class Mod(val x: String, val y: String): Inst { override fun invoke(processor: Processor) { processor.registers[x] = processor.get(x) % processor.get(y); processor.currentInstruction++ } }
//    data class Rcv(val x: String): Inst { override fun invoke(processor: Processor) { if (processor.get(x) != 0L) { println(processor.memory); exitProcess(0) }; processor.currentInstruction++ } }
//    data class Jgz(val x: String, val y: String): Inst { override fun invoke(processor: Processor) { if (processor.get(x) > 0) { processor.currentInstruction += processor.get(y) } else processor.currentInstruction++ } }
//
//}
//
//fun main() {
//    val processor = Processor()
//    val input = File("inputs/aoc17/day18.txt").readLines().map { line ->
//        val split = line.split(" ")
//        when (split[0]) {
//            "snd" -> Inst.Snd(split[1])
//            "set" -> Inst.Set(split[1], split[2])
//            "add" -> Inst.Add(split[1], split[2])
//            "mul" -> Inst.Mul(split[1], split[2])
//            "mod" -> Inst.Mod(split[1], split[2])
//            "rcv" -> Inst.Rcv(split[1])
//            "jgz" -> Inst.Jgz(split[1], split[2])
//            else -> error("Unknown input")
//        }
//    }
//
//    while (true) {
//        if (processor.currentInstruction < Int.MIN_VALUE || processor.currentInstruction > Int.MAX_VALUE) {
//            error("Instruction must be greater than Int.MIN_VALUE or greater than Int.MAX_VALUE")
//        }
//        input[processor.currentInstruction.toInt()].invoke(processor)
//    }
//}

data class Processor(
    val registers: MutableMap<String, Long> = mutableMapOf(),
    var currentInstruction: Long = 0L,
    var memory: Long = 0
) {

    fun get(value: String): Long =
        value.toLongOrNull() ?:
        registers.getOrPut(value) { 0L }

    val queue = mutableListOf<Long>()

    var sends = 0
}

sealed interface Inst {

    fun invoke(current: Processor, sibling: Processor)

    data class Snd(val x: String) : Inst { override fun invoke(current: Processor, sibling: Processor) { sibling.queue += current.get(x); current.sends++; current.currentInstruction++ } }
    data class Rcv(val x: String): Inst { override fun invoke(current: Processor, sibling: Processor) { current.registers[x] = current.queue.removeAt(0); current.currentInstruction++ } }

    data class Set(val x: String, val y: String): Inst { override fun invoke(current: Processor, sibling: Processor) { current.registers[x] = current.get(y); current.currentInstruction++ } }
    data class Add(val x: String, val y: String): Inst { override fun invoke(current: Processor, sibling: Processor) { current.registers[x] = current.get(x) + current.get(y); current.currentInstruction++ } }
    data class Mul(val x: String, val y: String): Inst { override fun invoke(current: Processor, sibling: Processor) { current.registers[x] = current.get(x) * current.get(y); current.currentInstruction++ } }
    data class Mod(val x: String, val y: String): Inst { override fun invoke(current: Processor, sibling: Processor) { current.registers[x] = current.get(x) % current.get(y); current.currentInstruction++ } }
    data class Jgz(val x: String, val y: String): Inst { override fun invoke(current: Processor, sibling: Processor) { if (current.get(x) > 0) { current.currentInstruction += current.get(y) } else current.currentInstruction++ } }

}

fun main() {
    val processor0 = Processor(registers = mutableMapOf("p" to 0L))
    val processor1 = Processor(registers = mutableMapOf("p" to 1L))
    val input = File("inputs/aoc17/day18.txt").readLines().map { line ->
        val split = line.split(" ")
        when (split[0]) {
            "snd" -> Inst.Snd(split[1])
            "set" -> Inst.Set(split[1], split[2])
            "add" -> Inst.Add(split[1], split[2])
            "mul" -> Inst.Mul(split[1], split[2])
            "mod" -> Inst.Mod(split[1], split[2])
            "rcv" -> Inst.Rcv(split[1])
            "jgz" -> Inst.Jgz(split[1], split[2])
            else -> error("Unknown input")
        }
    }

    while (true) {
        var executed = false
        while (true) {
            val instruction = input[processor0.currentInstruction.toInt()]
            if (processor0.queue.isEmpty() && instruction is Inst.Rcv) break
            instruction.invoke(processor0, processor1)
            executed = true
        }
        while (true) {
            val instruction = input[processor1.currentInstruction.toInt()]
            if (processor1.queue.isEmpty() && instruction is Inst.Rcv) break
            instruction.invoke(processor1, processor0)
            executed = true
        }
        if (!executed) break
    }

    println(processor1.sends)
}
