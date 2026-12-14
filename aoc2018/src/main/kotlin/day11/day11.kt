package day11

import java.io.File
import kotlin.times

private fun powerLevel(x: Int, y: Int, serialNumber: Int): Int {
    val rackId = x + 10
    var powerLevel: Int = rackId  * y
    powerLevel += serialNumber
    powerLevel *= rackId
    powerLevel = if (powerLevel < 100) 0 else (powerLevel / 100) % 10
    powerLevel -= 5
    return powerLevel
}

fun main() {
    val serialNumber = File("inputs/aoc18/day11.txt").readText().toInt()
    var best = Int.MIN_VALUE
    var bestX = 0
    var bestY = 0
    for (y in 1..298) {
        for (x in 1..298) {
            var sum = 0
            for (dy in 0..2) {
                for (dx in 0..2) {
                    sum += powerLevel(x + dx, y + dy, serialNumber)
                }
            }
            if (sum > best) {
                best = sum
                bestX = x
                bestY = y
            }
        }
    }
    println("$bestX,$bestY")

    best = Int.MIN_VALUE
    var bestSize = 0
    for (gridSize in 1..300) {
        val maxStartPos = 300 - gridSize + 1
        for (y in 1..maxStartPos) {
            for (x in 1..maxStartPos) {
                var sum = 0
                for (dy in 0..gridSize) {
                    for (dx in 0..gridSize) {
                        sum += powerLevel(x + dx, y + dy, serialNumber)
                    }
                }
                if (sum > best) {
                    best = sum
                    bestX = x
                    bestY = y
                    bestSize = gridSize + 1
                }
            }
        }
    }
    println("$bestX,$bestY,$bestSize")
}