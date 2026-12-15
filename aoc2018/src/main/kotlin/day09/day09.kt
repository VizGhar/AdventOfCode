package day09

import java.io.File

fun main() {
    val input = File("inputs/aoc18/day09.txt").readText().split(" ")
    val players = input[0].toInt()
    val marbles = input[6].toInt() * 100
    val board = mutableListOf(0)


    var currentPlayer = 0
    var currentPosition = 0
    var currentMarble = 1
    val scores = Array(players) { 0L }

    repeat(marbles) {
        if (currentMarble % 23 == 0) {
            var targetPosition = currentPosition - 7
            if (targetPosition < 0) {
                targetPosition += board.size
            }
            scores[currentPlayer] += currentMarble
            scores[currentPlayer] += board[targetPosition]
            board.removeAt(targetPosition)
            currentPosition = targetPosition % board.size
        } else {
            var targetPosition = currentPosition + 2
            if (targetPosition > board.size) {
                targetPosition -= board.size
            }
            board.add(targetPosition, currentMarble)
            currentPosition = targetPosition
        }
        currentPlayer = (currentPlayer + 1) % players
        currentMarble++
    }

    println(scores.max())
}
