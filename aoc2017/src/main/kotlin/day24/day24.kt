package day24

import java.io.File
//import java.io.File
//
//fun strongestBridge(
//    connectTo: Int,
//    connections: List<Pair<Int, Int>>,
//    currentScore: Int
//): Int {
//    val possibleConnections = connections.filter { it.first == connectTo || it.second == connectTo }
//    if (possibleConnections.isEmpty()) { return currentScore }
//
//    return possibleConnections.maxOf { connection ->
//        strongestBridge(
//            connectTo = if (connection.first == connectTo) connection.second else connection.first,
//            connections = connections - connection,
//            currentScore = currentScore + connection.first + connection.second
//        )
//    }
//}
//
//val longestBridges = mutableListOf<List<Pair<Int, Int>>>(listOf())
//
//fun longestBridges(
//    connectTo: Int,
//    connections: List<Pair<Int, Int>>,
//    usedConnections: List<Pair<Int, Int>>
//) {
//    val possibleConnections = connections.filter { it.first == connectTo || it.second == connectTo }
//    if (possibleConnections.isEmpty()) {
//        if (longestBridges[0].size == usedConnections.size) { longestBridges += usedConnections }
//        if (longestBridges[0].size < usedConnections.size) { longestBridges.clear(); longestBridges += usedConnections }
//        return
//    }
//
//    possibleConnections.forEach { connection ->
//        longestBridges(
//            connectTo = if (connection.first == connectTo) connection.second else connection.first,
//            connections = connections - connection,
//            usedConnections = usedConnections + connection
//        )
//    }
//}
//
//fun main() {
//    val input = File("inputs/aoc17/day24.txt").readLines().map { line ->
//        val (a, b) = line.split("/").map { it.toInt() }
//        a to b
//    }
//    println(strongestBridge(0, input, currentScore = 0))
//    longestBridges(0, input, emptyList())
//    println(longestBridges.maxOf { bridge -> bridge.sumOf { it.first + it.second } })
//}