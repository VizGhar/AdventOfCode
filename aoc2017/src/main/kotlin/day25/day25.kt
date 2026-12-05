package day25

import java.io.File

data class Instruction(
    val valueToWrite: Int,
    val moveTo: Int,
    val nextState: Char
)

data class State(
    val instruction0: Instruction,
    val instruction1: Instruction
)

fun List<String>.toInstruction(): Instruction {
    return Instruction(
        valueToWrite = this[0][this[0].length - 2].digitToInt(),
        moveTo = if (this[1].endsWith("right.")) 1 else -1,
        nextState = this[2][this[2].length - 2]
    )
}

fun main() {
    val input = File("inputs/aoc17/day25.txt").readLines()
    var currentStateId = input[0][input[0].length - 2]
    val requiredSteps = input[1].substringAfter("after ").substringBefore(" steps").toInt()

    val mapping = input.drop(2).chunked(10).associate {
        val stateId = it[1][it[1].length - 2]
        stateId to State(
            instruction0 = it.drop(3).take(3).toInstruction(),
            instruction1 = it.takeLast(3).toInstruction()
        )
    }


    var currentPosition = 0
    val notes = mutableSetOf<Int>()
    repeat(requiredSteps) {
        val state = mapping[currentStateId]!!
        val isSet = notes.contains(currentPosition)

        val instruction = if (isSet) state.instruction1 else state.instruction0

        if (instruction.valueToWrite == 1) notes += currentPosition else notes.remove(currentPosition)
        currentPosition += instruction.moveTo
        currentStateId = instruction.nextState
    }

    println(notes.size)
}