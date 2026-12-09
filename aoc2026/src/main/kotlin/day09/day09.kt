package day09

import java.io.File

private val map by lazy { File("inputs/aoc26/day09.txt").readLines() }

private sealed interface Requirement {
    data class ConnectionMade(val x1: Int, val y1: Int, val x2: Int, val y2: Int) : Requirement
    data class CellFilled(val x: Int, val y: Int) : Requirement
}

data class PlaceAction(val x: Int, val y: Int, val tile: Char)

private val up = 0 to -1
private val down = 0 to 1
private val left = -1 to 0
private val right = 1 to 0

private val tiles = mapOf(
    '|' to listOf(up, down),
    '-' to listOf(left, right),
    'F' to listOf(down, right),
    '7' to listOf(down, left),
    'J' to listOf(up, left),
    'L' to listOf(up, right),
)

private val basePrintTime = mapOf(
    '|' to 2L,
    '-' to 3L,
    'F' to 5L,
    '7' to 7L,
    'L' to 11L,
    'J' to 13L,
)

private typealias Cell = Pair<Int, Int>

private class Day09Solver(
    required: List<Requirement>,
    actions: Map<PlaceAction, List<Requirement>>
) : DLXSolver<Requirement, PlaceAction>(required, actions) {

    override fun processSolution(solution: List<PlaceAction>): Boolean {
        println(solution.sumOf { action -> basePrintTime[action.tile]!! * (1L + action.y + 1000L * action.x) })
        return true
    }

    private val openCells = map.sumOf { row -> row.count { it != '#' } }

    private val placed = mutableMapOf<Cell, Char>()

    private val parent = mutableMapOf<Cell, Cell>()
    private val setSize = mutableMapOf<Cell, Int>()

    private val unions = ArrayDeque<List<Pair<Cell, Cell>>>()

    private fun find(cell: Cell): Cell {
        var c = cell
        while (true) c = parent[c] ?: return c
    }

    private fun sizeOf(root: Cell) = setSize[root] ?: 1

    private val width = map.maxOf { it.length }

    private val fittingTiles = IntArray(width * map.size) { -1 }

    private fun invalidateAround(x: Int, y: Int) {
        for ((dx, dy) in listOf(0 to 0, up, down, left, right)) {
            val nx = x + dx
            val ny = y + dy
            if (ny in map.indices && nx in 0 until width) fittingTiles[ny * width + nx] = -1
        }
    }

    private fun fits(place: PlaceAction): Boolean {
        val directions = tiles.getValue(place.tile)
        for (direction in listOf(up, down, left, right)) {
            val (dx, dy) = direction
            val neighbourTile = placed[(place.x + dx) to (place.y + dy)] ?: continue
            val neighbourPointsHere = (-dx to -dy) in tiles.getValue(neighbourTile)
            if (neighbourPointsHere != (direction in directions)) return false
        }
        return true
    }

    override fun requirementSortCriteria(columnHeader: DLXCell, requirement: Requirement): Int =
        when (requirement) {
            is Requirement.CellFilled -> {
                val index = requirement.y * width + requirement.x
                if (fittingTiles[index] < 0) {
                    var count = 0
                    var node = columnHeader.nextY
                    while (node != columnHeader) {
                        if (fits(node.rowHeader.content as PlaceAction)) count++
                        node = node.nextY
                    }
                    fittingTiles[index] = count
                }
                fittingTiles[index]
            }
            is Requirement.ConnectionMade -> columnHeader.size
        }

    override fun actionSortCriteria(rowHeader: DLXCell, action: PlaceAction): Int =
        if (fits(action)) 0 else 1

    override fun processRowSelection(row: DLXCell, action: PlaceAction) {
        super.processRowSelection(row, action)
        val place = action as PlaceAction
        val cell = place.x to place.y

        if (!fits(place)) markAsInvalid()

        placed[cell] = place.tile
        invalidateAround(place.x, place.y)

        val merged = mutableListOf<Pair<Cell, Cell>>()
        for ((dx, dy) in tiles.getValue(place.tile)) {
            val neighbour = (place.x + dx) to (place.y + dy)
            val neighbourTile = placed[neighbour] ?: continue

            if ((-dx to -dy) !in tiles.getValue(neighbourTile)) {
                markAsInvalid()
                continue
            }

            val a = find(cell)
            val b = find(neighbour)
            if (a == b) {
                if (sizeOf(a) != openCells) markAsInvalid()
            } else {
                val (small, big) = if (sizeOf(a) < sizeOf(b)) a to b else b to a
                parent[small] = big
                setSize[big] = sizeOf(big) + sizeOf(small)
                merged += small to big
            }
        }
        unions.addLast(merged)
    }

    override fun processRowDeselection(row: DLXCell, action: PlaceAction) {
        super.processRowDeselection(row, action)
        for ((small, big) in unions.removeLast().asReversed()) {
            parent.remove(small)
            setSize[big] = sizeOf(big) - sizeOf(small)
        }
        placed.remove(action.x to action.y)
        invalidateAround(action.x, action.y)
    }

}

private fun createSolver() : Day09Solver {
    val requirements = mutableListOf<Requirement>()
    val actions = mutableMapOf<PlaceAction, List<Requirement>>()

    fun isOpen(x: Int, y: Int) = y in map.indices && x in map[y].indices && map[y][x] != '#'

    for (y in map.indices) {
        for (x in map[y].indices) {
            if (!isOpen(x, y)) continue
            requirements += Requirement.CellFilled(x, y)
            if (isOpen(x + 1, y)) {
                requirements += Requirement.ConnectionMade(x, y, x + 1, y)
            }
            if (isOpen(x, y + 1)) {
                requirements += Requirement.ConnectionMade(x, y, x, y + 1)
            }
        }
    }

    val allDirections = listOf(up, down, left, right)

    for (y in map.indices) {
        for (x in map[y].indices) {
            val candidates = when (val cell = map[y][x]) {
                '#' -> emptyMap()
                '.' -> tiles
                in tiles -> mapOf(cell to tiles.getValue(cell))
                else -> throw IllegalStateException("Unknown map cell '$cell' at $x,$y")
            }
            for ((tile, directions) in candidates) {
                if (directions.any { (dx, dy) -> !isOpen(x + dx, y + dy) }) continue

                val satisfied = mutableListOf<Requirement>(Requirement.CellFilled(x, y))
                for (direction in allDirections) {
                    val (dx, dy) = direction
                    val nx = x + dx
                    val ny = y + dy
                    if (!isOpen(nx, ny)) continue
                    val pointsThere = direction in directions
                    if (dx + dy > 0) {
                        if (pointsThere) satisfied += Requirement.ConnectionMade(x, y, nx, ny)
                    } else {
                        if (!pointsThere) satisfied += Requirement.ConnectionMade(nx, ny, x, y)
                    }
                }
                actions[PlaceAction(x, y, tile)] = satisfied
            }
        }
    }

    return Day09Solver(requirements, actions)
}

fun main() {
    createSolver().solve()
}
