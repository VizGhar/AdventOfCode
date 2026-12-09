package day04

import java.io.File

private val daysInMonth = listOf(0, 31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)

private data class Date(val y: Int, val m: Int, val d: Int)
private data class Time(val date: Date, val hr: Int, val mi: Int)

private sealed interface Event {
    val t: Time
    val d: Date
    data class Asleep(val time: Time) : Event { override val t = time; override val d = time.date }
    data class Awake(val time: Time) : Event { override val t= time; override val d = time.date }
}

fun day04() {
    val protocols = mutableMapOf<Int, MutableList<Date>>()
    val input = File("inputs/aoc18/day04.txt").readLines().map {
        var y = it.substringAfter("[").substringBefore("-").toInt()
        var m = it.substringAfter("-").substringBefore("-").toInt()
        var d = it.substringAfterLast("-").substringBefore(" ").toInt()
        var hr = it.substringBefore(":").substringAfter(" ").toInt()
        var mi = it.substringAfter(":").substringBefore("]").toInt()
        if (hr != 0) { d++; hr = 0; mi = 0 }
        if (d > daysInMonth[m]) { m++; d = 1 }
        if (m > 12) { m = 0; y++ }
        val date = Date(y, m, d)
        val time = Time(date, hr, mi)
        when {
            it.substringAfter("] ").startsWith("falls") -> Event.Asleep(time)
            it.substringAfter("] ").startsWith("wakes") -> Event.Awake(time)
            else -> {
                val id = it.substringAfter("#").substringBefore(" ").toInt()
                protocols.getOrPut(id) { mutableListOf() }.add(date)
                Event.Awake(time)
            }
        }
    }.sortedBy {
        it.d.y * 10000 + it.d.m * 100 + it.d.d
    }

    var bestSleepScore = -1
    var bestSleeper = -1
    var bestMinute = -1

    var mostSleepsScore = -1
    var mostFrequentSleepMinute = -1
    var mostFrequentSleepMinuteSleeper = -1

    protocols.forEach { (id, dates) ->
        var total = 0
        val s = Array(60) { 0 }
        for (date in dates) {
            val day = input.filter { it.d == date }.sortedBy { it.t.hr * 100 + it.t.mi } + Event.Awake(Time(date, 1, 0))
            val sleepPeriods = day.windowed(2).filter { it[0] is Event.Asleep }
            val sleepTime = sleepPeriods.sumOf { (e1, e2) -> e2.t.mi - e1.t.mi }
            sleepPeriods.forEach { (e1, e2) -> for (i in e1.t.mi..<e2.t.mi) s[i]++ }
            total += sleepTime
        }

        val mostSleeps = s.max()
        val bestSleepMinute = s.indexOf(mostSleeps)
        if (total > bestSleepScore) {
            bestSleeper = id
            bestMinute = bestSleepMinute
            bestSleepScore = total
        }

        if (mostSleeps > mostSleepsScore) {
            mostSleepsScore = mostSleeps
            mostFrequentSleepMinuteSleeper = id
            mostFrequentSleepMinute = bestSleepMinute
        }
    }

    println(bestSleeper * bestMinute)
    println(mostFrequentSleepMinuteSleeper * mostFrequentSleepMinute)
}
