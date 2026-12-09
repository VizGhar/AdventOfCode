package day09

abstract class DLXSolver<in R : Any, A : Any>(
    requirements: List<R>,
    actions: Map<A, List<R>>,
    optionalRequirements: List<R> = emptyList()
) {

    private val solution: MutableList<A> = mutableListOf()
    private val allSolutions: MutableList<List<A>> = mutableListOf()
    private val matrixRoot = DLXCell(Unit)

    private val optionalRequirements = optionalRequirements.toSet()
    private val columnHeaders = (requirements + optionalRequirements).associateWith { requirement -> DLXCell(requirement) }
    private val rowHeaders = actions.keys.associateWith { action -> DLXCell(action) }

    private val history = mutableListOf(mutableSetOf<Any>())
    private var solutionIsValid = true

    init {
        for (columnHeader in columnHeaders) {
            matrixRoot.attachHorizontal(columnHeader.value)
        }

        for ((action, satisfiedRequirements) in actions) {
            val previousCell = rowHeaders[action] ?: throw IllegalStateException()
            for (requirement in satisfiedRequirements) {
                val cHeader = columnHeaders[requirement]
                val rHeader = previousCell
                val nextCell = DLXCell("${cHeader?.content}/${rHeader.content}").apply {
                    columnHeader = columnHeaders[requirement] ?: throw IllegalStateException("Action - $action expects not specified requirement - $requirement")
                    rowHeader = previousCell
                    columnHeader.attachVertical(this)
                    columnHeader.size++
                }
                previousCell.attachHorizontal(nextCell)
            }
        }
    }

    private var breaking = false

    /** One level of the search: candidate rows of the chosen column and which one is selected now. */
    private class Frame(val candidates: List<DLXCell>) {
        var next = 0
        var selected: DLXCell? = null
    }

    /**
     * Runs the search with an explicit stack instead of recursion, so the depth
     * (number of selected actions) isn't limited by the thread's stack size.
     */
    fun solve() {
        val stack = ArrayDeque<Frame>()
        var descend = true

        while (true) {
            if (descend) {
                descend = false
                val bestColumn = chooseColumn()
                if (bestColumn == null) {
                    if (solutionIsValid) {
                        if (processSolution(solution)) { breaking = true }
                    }
                    allSolutions += solution.map { it }
                    if (breaking) break
                } else {
                    val actions = mutableListOf<DLXCell>()
                    var n = bestColumn.nextY
                    while (n != bestColumn) {
                        actions += n
                        n = n.nextY
                    }
                    history.add(history.last().toMutableSet())
                    stack.addLast(Frame(actions.sortedBy { actionSortCriteria(it, it.rowHeader.content as A) }))
                }
            }

            val frame = stack.lastOrNull() ?: break

            // backtrack from the previously tried row of this level
            frame.selected?.let { previous ->
                deselect(previous)
                solutionIsValid = true
                frame.selected = null
            }

            if (frame.next == frame.candidates.size) {
                // all rows of this level tried
                history.removeAt(history.lastIndex)
                stack.removeLast()
                continue
            }

            val node = frame.candidates[frame.next++]
            select(node)
            frame.selected = node
            if (solutionIsValid) descend = true
        }

        onFinished(allSolutions)
    }

    /** Column with the lowest [requirementSortCriteria], null when no required column is left. */
    private fun chooseColumn(): DLXCell? {
        var bestColumn: DLXCell? = null
        var bestValue = Int.MAX_VALUE

        var n = matrixRoot.nextX
        while (n != matrixRoot) {
            if (n.content !in optionalRequirements) {
                val value = requirementSortCriteria(n, n.content as R)
                if (bestColumn == null || value < bestValue) {
                    bestColumn = n
                    bestValue = value
                }
                n = n.nextX
            } else {
                n = matrixRoot
            }
        }
        return bestColumn
    }

    private fun select(cell: DLXCell) {
        cell.select()
        solution.add(cell.rowHeader.content as? A ?: throw IllegalStateException())
        processRowSelection(cell.rowHeader, cell.rowHeader.content as? A ?: throw IllegalStateException())
    }

    private fun deselect(cell: DLXCell) {
        cell.unselect()
        solution.removeLast()
        processRowDeselection(cell.rowHeader, cell.rowHeader.content as? A ?: throw IllegalStateException())
    }

    /**
     * Call this function during [processRowSelection] in order
     * to remember provided [data]. If there are being same [data]
     * stored in same depth of search, solution is automatically
     * discarded.
     */
    fun remember(data: Any) {
        if (data in history.last()) {
            solutionIsValid = false
        } else {
            history.last().add(data)
        }
    }

    fun markAsInvalid() {
        solutionIsValid = false
    }

    open fun actionSortCriteria(rowHeader: DLXCell, action: A) = 0
    open fun requirementSortCriteria(columnHeader: DLXCell, requirement: R) = columnHeader.size
    open fun processRowSelection(row: DLXCell, action: A) {}
    open fun processRowDeselection(row: DLXCell, action: A) {}

    /**
     * Called when solution is found. If there are multiple solutions
     * this function will be called for each of them.
     *
     * @param solution current solution
     * @return true to stop searching
     */
    open fun processSolution(solution: List<A>): Boolean = false

    /**
     * All solutions found
     *
     * @param solutions found
     */
    open fun onFinished(solutions: List<List<A>>) {}

}

class DLXCell(val content: Any) {

    var prevX: DLXCell = this
    var nextX: DLXCell = this
    var prevY: DLXCell = this
    var nextY: DLXCell = this

    var size: Int = 0
    var columnHeader = this
    var rowHeader = this

    fun removeX() {
        prevX.nextX = nextX
        nextX.prevX = prevX
    }

    fun removeY() {
        prevY.nextY = nextY
        nextY.prevY = prevY
    }

    fun restoreX() {
        prevX.nextX = this
        nextX.prevX = this
    }

    fun restoreY() {
        prevY.nextY = this
        nextY.prevY = this
    }

    fun attachHorizontal(other: DLXCell) {
        val n = prevX
        other.prevX = n
        n.nextX = other
        prevX = other
        other.nextX = this
    }

    fun attachVertical(other: DLXCell) {
        val n = prevY
        other.prevY = n
        n.nextY = other
        prevY = other
        other.nextY = this
    }

    fun removeColumn() {
        removeX()
        var node = nextY
        while (node != this) {
            node.removeRow()
            node = node.nextY
        }
    }

    fun restoreColumn() {
        var node = prevY
        while (node != this) {
            node.restoreRow()
            node = node.prevY
        }
        restoreX()
    }

    fun removeRow() {
        var node = nextX
        while (node != this) {
            node.columnHeader.size--
            node.removeY()
            node = node.nextX
        }
    }

    fun restoreRow() {
        var node = prevX
        while(node != this) {
            node.columnHeader.size++
            node.restoreY()
            node = node.prevX
        }
    }

    fun select() {
        var node = this
        do {
            node.removeY()
            node.columnHeader.removeColumn()
            node = node.nextX
        } while (node != this)
    }

    fun unselect() {
        var node = prevX
        while(node != this) {
            node.columnHeader.restoreColumn()
            node.restoreY()
            node = node.prevX
        }
        node.columnHeader.restoreColumn()
        node.restoreY()
    }
}