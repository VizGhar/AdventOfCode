package day13

import java.io.File
import java.util.PriorityQueue

private const val LEFT = 0
private const val UP = 1
private const val RIGHT = 2
private const val DOWN = 3

private const val TURN_LEFT = 0
private const val CONTINUE_STRAIGHT = 1
private const val TURN_RIGHT = 2

private val lookup = listOf(-1 to 0, 0 to -1, 1 to 0, 0 to 1)
private val newDirectionCurve = mapOf(
    // current direction to char returns new direction
    (LEFT to '/') to DOWN, (LEFT to '\\') to UP,
    (UP to '/') to RIGHT, (UP to '\\') to LEFT,
    (RIGHT to '/') to UP, (RIGHT to '\\') to DOWN,
    (DOWN to '/') to LEFT, (DOWN to '\\') to RIGHT
)
private val newDirectionCrossroad = mapOf(
    // current direction to nextTurn returns new direction
    (LEFT to TURN_LEFT) to DOWN, (LEFT to CONTINUE_STRAIGHT) to LEFT, (LEFT to TURN_RIGHT) to UP,
    (UP to TURN_LEFT) to LEFT, (UP to CONTINUE_STRAIGHT) to UP, (UP to TURN_RIGHT) to RIGHT,
    (RIGHT to TURN_LEFT) to UP, (RIGHT to CONTINUE_STRAIGHT) to RIGHT, (RIGHT to TURN_RIGHT) to DOWN,
    (DOWN to TURN_LEFT) to RIGHT, (DOWN to CONTINUE_STRAIGHT) to DOWN, (DOWN to TURN_RIGHT) to LEFT
)

private data class Cart(var x: Int, var y: Int, var orientation: Int, var nextTurn: Int = TURN_LEFT) {
    var crashed = false

    fun move(map: Array<CharArray>) {
        val (destX, destY) = lookup[orientation].let { (dx, dy) -> x + dx to y + dy }
        x = destX
        y = destY
        when(val symbol = map[y][x]) {
            '+' -> { orientation = newDirectionCrossroad[orientation to nextTurn]?:error("Cant resolve crossroad for ${orientation} and $nextTurn"); nextTurn = (nextTurn + 1) % 3 }
            '/', '\\' -> { orientation = newDirectionCurve[orientation to symbol]!! }
        }
    }
}

fun main() {
    val map = File("inputs/aoc18/day13.txt").readLines().map { it.toCharArray() }.toTypedArray()
    val readingOrder = compareBy<Cart> { it.y }.thenBy { it.x }
    val carts = PriorityQueue(readingOrder)
    map.forEachIndexed { y, row ->
        row.forEachIndexed { x, ch ->
            val cart = when (ch) {
                '<' -> { Cart(x, y, LEFT) }
                '^' -> { Cart(x, y, UP) }
                '>' -> { Cart(x, y, RIGHT) }
                'v' -> { Cart(x, y, DOWN) }
                else -> null
            }
            if (cart != null) {
                carts += cart
                if (runCatching { map[y - 1][x] == '|' || map[y + 1][x] == '|'}.getOrDefault(false)) map[y][x] = '|'
                if (runCatching { map[y][x - 1] == '-' || map[y][x + 1] == '-'}.getOrDefault(false)) map[y][x] = '-'
            }
        }
    }

    var iterations = 0
    var firstCrash:Cart? = null
    while (carts.size > 1) {
        carts.sortedWith(readingOrder).forEach { currentCart ->
            if (currentCart.crashed) return@forEach
            carts -= currentCart
            currentCart.move(map)
            val hit = carts.firstOrNull { it.x == currentCart.x && it.y == currentCart.y }
            if (hit != null) {
                carts -= hit
                hit.crashed = true
                currentCart.crashed = true
                if (firstCrash == null) firstCrash = currentCart
            } else {
                carts += currentCart
            }
        }
        iterations++
    }
    println("${firstCrash?.x},${firstCrash?.y}")
    println("${carts.first().x},${carts.first().y}")
}