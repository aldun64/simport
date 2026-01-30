package com.group7

import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.DurationUnit
import kotlin.time.Instant

/**
 * Collects occupancy metrics and IO events of a node throughout its simulation, and handles outputting metrics at the
 * end of the simulation
 */
internal class NodeLog(private val startTime: Instant) {
    var initialOccupancy: Int = 0
    private lateinit var endTime: Instant

    private val log = mutableListOf<Pair<Instant, MovementDirection>>()
    private lateinit var occupancyLog: List<Pair<Duration, Int>>

    /** Register inbound / outbound action on the node to NodeLogger */
    fun add(instant: Instant, direction: MovementDirection) {
        log.add(instant to direction)
    }

    /** Stops the logger with the end time, and computes the internal occupancy log */
    fun stopLogger(endTime: Instant? = null) {
        var acc = this.initialOccupancy
        this.endTime = endTime ?: log.last().first
        val occupancyTimeLog =
            log.map { (instant, direction) ->
                instant to
                    if (direction == MovementDirection.OUTBOUND) {
                        --acc
                    } else {
                        ++acc
                    }
            }

        this.occupancyLog =
            occupancyTimeLog
                .mapIndexed { index, (instant, occupancy) ->
                    (log.getOrElse(index + 1) { this.endTime to 0 }.first - instant) to occupancy
                }
                .toMutableList()
                .let {
                    it.addFirst((occupancyTimeLog.first().first - startTime) to 0)
                    it
                }
    }

    /** Returns the average occupancy of the node from metrics collected throughout the simulation */
    fun averageOccupancy(): Double {
        return this.occupancyLog.sumOf { (duration, occupancy) ->
            duration.toDouble(DurationUnit.SECONDS) * occupancy
        } / (this.endTime - this.startTime).toDouble(DurationUnit.SECONDS)
    }
}

enum class MovementDirection {
    OUTBOUND,
    INBOUND,
}

fun main() {
    // Short demo of node logger
    val s = Clock.System.now()
    val nl = NodeLog(s)

    // NodeLog assumes legal behaviour, i.e., no vehicles are reported to leave an empty node
    nl.add(s + 5.seconds, MovementDirection.INBOUND)
    nl.add(s + 10.seconds, MovementDirection.INBOUND)
    nl.add(s + 15.seconds, MovementDirection.OUTBOUND)
    nl.add(s + 15.seconds, MovementDirection.OUTBOUND)

    // Simulation ends, so logger is told to stop collecting metrics
    nl.stopLogger(s + 15.seconds)

    // Should print 1.0
    println(nl.averageOccupancy())
}
