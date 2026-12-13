package day08

import java.io.File

data class Node(val size: Int, val price: Int, val metadata: List<Int>)

var sum = 0

fun readData(
    position: Int,
    input: List<Int>
): Node {
    val childNodes = input[position]
    val metadataEntries = input[position + 1]

    var offset = 2
    var price = 0
    val children = (0..<childNodes).map {
        val childNode = readData( position + offset, input)
        offset += childNode.size
        childNode
    }

    if (children.isEmpty()) {
        price = input.subList(position + offset, position + offset + metadataEntries).sum()
    } else {
        for (i in 0..<metadataEntries) {
            val id = input[position + offset + i] - 1
            price += children.getOrNull(id)?.price ?: 0
        }
    }

    return Node(
        price = price,
        size = offset + metadataEntries,
        metadata = input.subList(position + offset, position + offset + metadataEntries).also { sum += it.sum() }
    )
}

fun main() {
    val input = File("inputs/aoc18/day08.txt").readText().split(" ").map { it.toInt() }
    val root = readData(0, input)
    println(sum)
    println(root.price)
}
