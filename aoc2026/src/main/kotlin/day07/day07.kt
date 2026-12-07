package day07

import io.ksmt.KContext
import io.ksmt.expr.*
import io.ksmt.solver.KModel
import io.ksmt.solver.z3.KZ3Solver
import io.ksmt.sort.KRealSort
import io.ksmt.utils.mkConst
import java.io.File

fun day07() {
    with(KContext()) {
        val vars = mutableMapOf<String, Pair<KApp<KRealSort, *>, KApp<KRealSort, *>>>()
        fun putVar(name: String) = vars.getOrPut(name) { realSort.mkConst("x_$name") to realSort.mkConst("y_$name") }

        KZ3Solver(this).use { solver ->

            File("inputs/aoc26/day07.txt").readLines().forEach { line ->
                val identifier = line.substringBefore(" ")
                when(line.substringAfter(" is ").substringBefore(" ")){
                    "at" -> {
                        val (x, y) = line.substringAfter(" at ").split(",").map { it.toInt() }
                        val (ex, ey) = putVar(identifier)
                        solver.assert(ex eq mkRealNum(x))
                        solver.assert(ey eq mkRealNum(y))
                    }
                    "between" -> {
                        val (id1, id2) = line.substringAfter(" between ").split(" and ")
                        val (x, y) = putVar(identifier)
                        val (ax, ay) = putVar(id1)
                        val (bx, by) = putVar(id2)
                        solver.assert(x eq (ax + bx) / mkRealNum(2))
                        solver.assert(y eq (ay + by) / mkRealNum(2))
                    }
                    else -> {
                        val (dx, dy) = line.substringAfter(" is ").substringBefore(" ").split(",").map { it.toInt() }
                        val reference = line.substringAfterLast(" ")
                        val (x, y) = putVar(identifier)
                        val (ax, ay) = putVar(reference)
                        solver.assert(x eq ax + mkRealNum(dx))
                        solver.assert(y eq ay + mkRealNum(dy))
                    }
                }
            }

            solver.check()
            val model = solver.model()

            val (shovelX, shovelY) = vars["SHOVEL"]!!
            val (xx, xy) = vars["X"]!!

            println("${model.show(shovelX)},${model.show(shovelY)}")
            println("${model.show(xx)},${model.show(xy)}")
        }
    }
}

private fun KModel.show(expr: KExpr<KRealSort>) = (eval(expr, isComplete = true) as KRealNumExpr).numerator
