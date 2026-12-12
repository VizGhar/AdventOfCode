package day09

internal enum class CycleResolutionMethod {
    NoCycles, SingleCycle, MultipleCycles
}

/**
 * Helper class for handling continuous stream of connecting/disconnecting pairs of nodes based on their Integer IDs from
 * interval <0, size)
 *
 * To join 2 nodes with id of 'a' and 'b'
 * - find the groups where those ids belong to based on 'references' list
 * - merge those 2 groups into single one
 * - update 'references' so that ids points to correct group
 * - if group become closed store the flag about it
 *
 * To disconnect 2 neighboring nodes with ids of 'a' and 'b'
 * - closed cycle: it is reopened as a path, rotated so the removed edge lies between its ends
 * - open path: it is split in two; the smaller piece moves to a group with a free id
 *
 * Group ids are taken from <0, size). An id whose group becomes empty after a merge goes to 'freeIds'
 * and is reused for the next split. There are never more than 'size' non-empty groups, so a free id always exists.
 */
internal class CycleDetector(
    size: Int,
    private var resolutionMethod: CycleResolutionMethod
) {

    fun setResolutionMethod(method: CycleResolutionMethod) {
        this.resolutionMethod = method
    }

    val references: IntArray = IntArray(size) { it }
    private val groups: Array<ArrayDeque<Int>> = Array(size) { ArrayDeque(listOf(it)) }
    private val closedGroups: MutableSet<Int> = mutableSetOf()
    private val freeGroupIds = ArrayDeque<Int>()

    fun solved(): Boolean {
        return when(resolutionMethod) {
            CycleResolutionMethod.NoCycles -> true
            CycleResolutionMethod.SingleCycle -> closedGroups.size == 1 && closedGroups.first().let { id -> references.all { it == -1 || it == id } }
            CycleResolutionMethod.MultipleCycles -> references.all { it == -1 || isClosed(it) }
        }
    }

    fun disableGroup(id: Int) {
        references[id] = -1
    }

    fun connections(id: Int): List<Int> {
        val gid = references[id]; if (gid == -1) return emptyList()
        val group = groups[gid]
        if (group.size == 1) return emptyList()
        if (group.first() == id) return listOf(group[1])
        if (group.last() == id) return listOf(group[group.size - 2])

        val index = group.indexOf(id)
        return listOf(group[index - 1], group[index + 1])
    }

    fun canConnect(a: Int, b: Int): Boolean {
        val ga = references[a]; if (ga == -1) return false  // nonexistent point
        val gb = references[b]; if (gb == -1) return false  // nonexistent point
        if (ga in closedGroups || gb in closedGroups) return false  // already in closed groups
        val groupA = groups[ga]
        val groupB = groups[gb]
        if ((a != groupA.first() && a != groupA.last()) || (b != groupB.first() && b != groupB.last())) return false
        return when(resolutionMethod) {
            CycleResolutionMethod.NoCycles -> ga != gb
            CycleResolutionMethod.SingleCycle -> ga != gb || references.all { it == -1 || it == ga }
            CycleResolutionMethod.MultipleCycles -> true
        }
    }

    fun isClosed(node: Int): Boolean = references[node] in closedGroups
    
    fun connect(a: Int, b: Int) {
        if (a == b) throw IllegalArgumentException("Cant connect $a with itself")
        if (a < 0 || b < 0 || a >= references.size || b >= references.size) { throw IllegalArgumentException("$a or $b must be within <0,size)") }
        
        val groupAid = references[a]
        val groupBid = references[b]
        
        if (groupAid in closedGroups || groupBid in closedGroups) { return }
        
        val groupA = groups[groupAid]
        val groupB = groups[groupBid]
        
        when {
            groupAid == groupBid && groupA.size < 3 -> throw IllegalArgumentException("Duplicate edge $a-$b, cycle needs at least 3 nodes")
            groupAid == groupBid && groupA.first() == a && groupA.last() == b-> { closedGroups += groupAid }
            groupAid == groupBid && groupA.last() == a && groupA.first() == b-> { closedGroups += groupAid }
            groupAid == groupBid -> return  // aleady connected
            groupA.first() == a && groupB.first() == b -> {
                if (groupA.size < groupB.size) {
                    for (item in groupA) { references[item] = groupBid }
                    repeat(groupA.size) { groupB.addFirst(groupA.removeFirst()) }
                } else {
                    for (item in groupB) { references[item] = groupAid }
                    repeat(groupB.size) { groupA.addFirst(groupB.removeFirst()) }
                }
            }
            groupA.first() == a && groupB.last() == b -> {
                if (groupA.size < groupB.size) {
                    for (item in groupA) { references[item] = groupBid }
                    repeat(groupA.size) { groupB.addLast(groupA.removeFirst()) }
                } else {
                    for (item in groupB) { references[item] = groupAid }
                    repeat(groupB.size) { groupA.addFirst(groupB.removeLast()) }
                }
            }
            groupA.last() == a && groupB.first() == b -> {
                if (groupA.size < groupB.size) {
                    for (item in groupA) { references[item] = groupBid }
                    repeat(groupA.size) { groupB.addFirst(groupA.removeLast()) }
                } else {
                    for (item in groupB) { references[item] = groupAid }
                    repeat(groupB.size) { groupA.addLast(groupB.removeFirst()) }
                }
            }
            groupA.last() == a && groupB.last() == b -> {
                if (groupA.size < groupB.size) {
                    for (item in groupA) { references[item] = groupBid }
                    repeat(groupA.size) { groupB.addLast(groupA.removeLast()) }
                } else {
                    for (item in groupB) { references[item] = groupAid }
                    repeat(groupB.size) { groupA.addLast(groupB.removeLast()) }
                }
            }
            else -> throw IllegalArgumentException("Can't connect $groupA and $groupB in the middle")
        }

        if (groupA.isEmpty()) freeGroupIds.addLast(groupAid)
        else if (groupB.isEmpty()) freeGroupIds.addLast(groupBid)
    }

    fun disconnect(a: Int, b: Int) {
        if (a == b) throw IllegalArgumentException("Cant disconnect $a with itself")
        if (a < 0 || b < 0 || a >= references.size || b >= references.size) { throw IllegalArgumentException("$a or $b must be within <0,size)") }

        val groupAid = references[a]
        val groupBid = references[b]

        if (groupAid != groupBid) return
        val group = groups[groupAid]
        val ia = group.indexOf(a)
        val ib = group.indexOf(b)
        val imin = if (ia < ib) ia else ib
        val imax = if (ia > ib) ia else ib
        val isClosed = groupAid in closedGroups

        when {
            isClosed && imin == 0 && imax == group.size - 1 -> { closedGroups -= groupAid }
            isClosed && imin == imax - 1 -> {
                closedGroups -= groupAid
                if (imax <= group.size - imax) {
                    repeat(imax) { group.addLast(group.removeFirst()) }
                } else {
                    repeat(group.size - imax) { group.addFirst(group.removeLast()) }
                }
            }
            imin != imax - 1 -> throw IllegalArgumentException("Can't disconnect $a and $b")
            else -> {
                // Split [0 .. imin | imax .. n-1], moving the smaller piece into a free group
                val newId = freeGroupIds.removeLast()
                val newGroup = groups[newId]
                if (imax <= group.size - imax) {
                    repeat(imax) {
                        val x = group.removeFirst()
                        references[x] = newId
                        newGroup.addLast(x)
                    }
                } else {
                    repeat(group.size - imax) {
                        val x = group.removeLast()
                        references[x] = newId
                        newGroup.addFirst(x)
                    }
                }
            }
        }
    }
}
