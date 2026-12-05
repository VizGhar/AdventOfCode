package day20

import java.io.File
import kotlin.math.absoluteValue
import kotlin.math.sqrt

data class Vector(val x: Int, val y: Int, val z: Int)
data class Particle(val p: Vector, var v: Vector, var a: Vector)

// x1 + vx1 * i + ax1 * (i^2 + i) / 2 == x2 + vx2 * i + ax2 * (i^2 + i) / 2
// x1 - x2 + (vx1 - vx2) * i + (ax1 - ax2) * (i^2 + i) / 2 = 0
// x1 - x2 + (vx1 - vx2) * i + (i ^ 2 * ax1 + i * ax1 - i^2 * ax2 - i * ax2) / 2 = 0     // * 2
// 2 * (x1 - x2) + 2 * (vx1 - vx2) * i + i ^ 2 * ax1 + i * ax1 - i^2 * ax2 - i * ax2 = 0
// i^2 (ax1 - ax2) + i (2*vx1 - 2*vx2 + ax1 - ax2) + 2*x1 - 2*x2= 0

// a = (ax1 - ax2)
// b = (2*vx1 - 2*vx2 + ax1 - ax2)
// c = 2*x1 - 2*x

fun hitIn(p1: Particle, p2: Particle): Long? {
    val possibleResults = mutableSetOf<Long>()

    val a = p1.a.x.toLong() - p2.a.x
    val b = 2L * (p1.v.x - p2.v.x) + a
    val c = 2L * (p1.p.x - p2.p.x)

    if (a == 0L) {
        if (b == 0L) {
            if (c != 0L) return null
        } else {
            if ((-c) % b != 0L) return null

            val t = -c / b
            if (t >= 0) possibleResults += t
        }
    } else {
        val d = b * b - 4L * a * c
        if (d < 0L) return null

        val sqrtD = sqrt(d.toDouble()).toLong()

        if (sqrtD * sqrtD != d) return null

        val denominator = 2L * a

        for (numerator in listOf(-b + sqrtD, -b - sqrtD)) {
            if (numerator % denominator == 0L) {
                val t = numerator / denominator
                if (t >= 0) possibleResults += t
            }
        }
    }

    return possibleResults.firstOrNull { t ->
        fun position(p: Int, v: Int, a: Int): Long {
            return p.toLong() + v.toLong() * t +
                    a.toLong() * t * (t + 1) / 2
        }

        position(p1.p.y, p1.v.y, p1.a.y) ==
                position(p2.p.y, p2.v.y, p2.a.y) &&
                position(p1.p.z, p1.v.z, p1.a.z) ==
                position(p2.p.z, p2.v.z, p2.a.z)
    }
}

fun main() {
    val particles = File("inputs/aoc17/day20.txt").readLines().map {
        val (p, v, a) = it.split(", ")
        val (px, py, pz) = p.substringAfter("<").substringBefore(">").split(",").map { it.toInt() }
        val (vx, vy, vz) = v.substringAfter("<").substringBefore(">").split(",").map { it.toInt() }
        val (ax, ay, az) = a.substringAfter("<").substringBefore(">").split(",").map { it.toInt() }
        Particle(Vector(px, py, pz), Vector(vx, vy, vz), Vector(ax, ay, az))
    }.toMutableList()

    // part 1
    val slowest = particles.minBy { particle -> particle.a.x.absoluteValue + particle.a.y.absoluteValue + particle.a.z.absoluteValue }
    println(particles.indexOf(slowest))

    // part 2

    data class Hit(val p1: Int, val p2: Int, val time: Long)

    while (true) {
        val allHits = mutableListOf<Hit>()
        for (i in particles.indices) {
            for (j in i + 1..<particles.size) {
                val p1 = particles[i]
                val p2 = particles[j]
                val hits = hitIn(p1, p2)
                if (hits != null) { allHits += Hit(i, j, hits) }
            }
        }
        if (allHits.isEmpty()) {
            println(particles.size)
            return
        }
        val targetTime = allHits.minOf { it.time }
        val targetIndices = allHits.filter { it.time == targetTime }.map { listOf(it.p1, it.p2) }.flatten().distinct().sortedDescending()
        for (target in targetIndices) {
            particles.removeAt(target)
        }
    }
}
