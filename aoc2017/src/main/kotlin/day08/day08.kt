package day08

import java.io.File

data class Instruction(
    val left: String,
    val operator: String,
    val right: Long,

    val conditionLeft: String,
    val conditionOperator: String,
    val conditionRight: Long,
) {
    fun isSatisfied(registers: MutableMap<String, Long>): Boolean {
        val leftValue = registers.getOrPut(conditionLeft) { 0L }
        val rightValue = conditionRight
        return when (conditionOperator) {
            ">" -> leftValue > rightValue
            "<" -> leftValue < rightValue
            ">=" -> leftValue >= rightValue
            "<=" -> leftValue <= rightValue
            "==" -> leftValue == rightValue
            "!=" -> leftValue != rightValue
            else -> error("Unknown operator $operator")
        }
    }

    fun adjust(registers: MutableMap<String, Long>) {
        val leftValue = registers.getOrPut(left) { 0L }
        val rightValue = right

        when(operator) {
            "inc" -> registers[left] = leftValue + rightValue
            "dec" -> registers[left] = leftValue - rightValue
            else -> error("Unknown operator $operator")
        }
    }
}

fun main() {
    val input = File("inputs/aoc17/day08.txt").readLines().map { line ->
        val (left, op, right) = line.split(' ')
        val (l, s, r) = line.split(' ').subList(4, 7)
        Instruction(left, op, right.toLong(), l, s, r.toLong())
    }

    val registers = mutableMapOf<String, Long>()
    var max = Long.MIN_VALUE

    for (x in input) {
        if (x.isSatisfied(registers)) { x.adjust(registers) }
        max = maxOf(max, registers.maxOf { it.value })
    }

    println(registers.values.max())
    println(max)
}