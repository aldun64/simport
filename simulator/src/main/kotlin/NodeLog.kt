package com.group7

import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.DurationUnit
import kotlin.time.Instant

/**
 * Collects occupancy metrics and IO events of a node throughout its simulation, and handles outputting metrics at the
 * end of the simulation
 */
class NodeLog(private val startTime: Instant) {
    private val initialOccupancy: Int = 0
    private lateinit var endTime: Instant

    private val _log = mutableListOf<Pair<Instant, MovementDirection>>()
    val log: List<Pair<Instant, MovementDirection>>
        get() = _log

    private val _occupancyLog: MutableList<Pair<Duration, Int>> = mutableListOf()
    val occupancyLog: List<Pair<Duration, Int>>
        get() = _occupancyLog

    /** Register inbound / outbound action on the node to NodeLogger */
    fun add(instant: Instant, direction: MovementDirection) {
        _log.add(instant to direction)
    }

    /** Stops the logger with the end time, and computes the internal occupancy log */
    fun sampleAndClear(endTime: Instant? = null) {
        var acc = this.initialOccupancy
        this.endTime = endTime ?: _log.last().first
        val occupancyTimeLog =
            _log.map { (instant, direction) ->
                instant to
                    if (direction == MovementDirection.OUTBOUND) {
                        --acc
                    } else {
                        ++acc
                    }
            }

        try {
            val tempList: List<Pair<Duration, Int>> =
                occupancyTimeLog
                    .mapIndexed { index, (instant, occupancy) ->
                        (_log.getOrElse(index + 1) { this.endTime to 0 }.first - instant) to occupancy
                    }
                    .toMutableList()
                    .let {
                        it.addFirst((occupancyTimeLog.first().first - startTime) to 0)
                        it
                    }
                    .filter { (duration, _) -> duration != 0.seconds }

            var acc2: Pair<Duration, Int>? = null
            for ((duration, occupancy) in tempList) {
                if (acc2 != null) {
                    // Compare with the previous occupancy item.
                    if (occupancy == acc2.second) {
                        // If occupancy is the same, then add to accumulator
                        acc2 = acc2.first + duration to acc2.second
                    } else {
                        // If occupancy is different, then clear accumulator and load current to the accumulator
                        this._occupancyLog.add(acc2)
                        acc2 = duration to occupancy
                    }
                } else {
                    acc2 = duration to occupancy
                }
            }
            if (acc2 != null) {
                this._occupancyLog.add(acc2)
            }
        } catch (_: NoSuchElementException) {}

        // Reset internal log
        this._log.clear()
    }

    /** Returns the average occupancy of the node from metrics collected throughout the simulation */
    fun averageOccupancy(): Double {
        return this._occupancyLog.sumOf { (duration, occupancy) ->
            duration.toDouble(DurationUnit.SECONDS) * occupancy
        } / (this.endTime - this.startTime).toDouble(DurationUnit.SECONDS)
    }
}

enum class MovementDirection {
    OUTBOUND,
    INBOUND,
}
