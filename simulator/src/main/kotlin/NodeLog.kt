package com.group7

import com.group7.nodes.MatchNode
import com.group7.nodes.SplitNode
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.DurationUnit
import kotlin.time.Instant

/**
 * Collects low level occupancy metrics and IO events of a node throughout its simulation, and handles outputting
 * metrics when simulator samples it
 */
open class NodeLog(private val startTime: Instant) {
    protected val initialOccupancy: Int = 0
    protected lateinit var lastSampleTime: Instant

    protected val _log = mutableListOf<Pair<Instant, MovementDirection>>()
    /** Raw log containing all logged movements in and out of the node, and the time when this action was performed */
    val log: List<Pair<Instant, MovementDirection>>
        get() = _log

    protected val _occupancyLog: MutableList<Pair<Duration, Int>> = mutableListOf()
    /** List of the occupancy of the node, and how long that duration was sustained for */
    val occupancyLog: List<Pair<Duration, Int>>
        get() = _occupancyLog

    /** Register inbound / outbound action on the node to NodeLogger */
    fun add(instant: Instant, direction: MovementDirection) {
        _log.add(instant to direction)
    }

    /** Samples the logger with the end time, and computes the internal occupancy log */
    fun sample(time: Instant? = null, clear: Boolean = false) {
        val occupancyTimeLog = this.processLog()
        this.lastSampleTime = time ?: _log.last().first

        // Compute occupancyLog
        try {
            val tempList: List<Pair<Duration, Int>> =
                occupancyTimeLog
                    .mapIndexed { index, (instant, occupancy) ->
                        // Convert from instant / occupancy, to duration / occupancy, representing how long the node has
                        // had this occupancy state for
                        (_log.getOrElse(index + 1) { this.lastSampleTime to 0 }.first - instant) to occupancy
                    }
                    .toMutableList()
                    .let {
                        it.addFirst((occupancyTimeLog.first().first - startTime) to 0)
                        it
                    }
                    .filter { (duration, _) -> duration != 0.seconds }

            var acc: Pair<Duration, Int>? = null
            for ((duration, occupancy) in tempList) {
                if (acc != null) {
                    // Compare with the previous occupancy item.
                    if (occupancy == acc.second) {
                        // If occupancy is the same, then add to accumulator
                        acc = acc.first + duration to acc.second
                    } else {
                        // If occupancy is different, then clear accumulator and load current to the accumulator
                        this._occupancyLog.add(acc)
                        acc = duration to occupancy
                    }
                } else {
                    acc = duration to occupancy
                }
            }
            if (acc != null) {
                this._occupancyLog.add(acc)
            }
        } catch (_: NoSuchElementException) {}

        // Reset internal log
        if (clear) {
            _log.clear()
        }
    }

    /** Processes the internal log non-destructively, and returns the occupancy time log. Custom depending on Logger */
    open fun processLog(): List<Pair<Instant, Int>> {
        var acc = this.initialOccupancy
        return _log.map { (instant, direction) ->
            instant to
                if (direction == MovementDirection.OUTBOUND) {
                    --acc
                } else {
                    ++acc
                }
        }
    }

    /** Returns the average occupancy of the node from metrics collected throughout the simulation */
    fun averageOccupancy(): Double {
        return this._occupancyLog.sumOf { (duration, occupancy) ->
            duration.toDouble(DurationUnit.SECONDS) * occupancy
        } / (this.lastSampleTime - this.startTime).toDouble(DurationUnit.SECONDS)
    }
}

/**
 * Dedicated NodeLog for nodes with multi inputs and multi output, which has a custom definition of occupancy compared
 * to other nodes. It is assumed that all inputs have to be satisfied before an output (to all channels) is generated
 */
class NodeLog_MultiIO(startTime: Instant, private val inputs: Int, private val outputs: Int) : NodeLog(startTime) {
    override fun processLog(): List<Pair<Instant, Int>> {
        // Assumes legal log

        /* State represents the state of the match node.
         *
         * InputState = [0, inputs) represents an occupancy of 1, as the node is considered occupied until it has
         * matched and joined all available inputs. Any further inbound should increment state, but not increment the
         * currentOccupancy. Once InputState reaches this.inputs, then it is reset (as the node is ready to emit)
         *
         * OutputState = [0, outputs) represents an occupancy of 0. The currentOccupancy is only updated once output
         * state is returned, representing that the node is ready for another match operation to be performed.
         *
         * For example, a node that takes 3 inputs, and generates 2 outputs, would see the following configuration in
         * _log:
         *
         * initial => s_i = 0, s_o = 0, occupancy = 0
         *
         * INBOUND => s_i = 1, s_o = 0, occupancy = 1
         *
         * INBOUND => s_i = 2, s_o = 0, occupancy = 1
         *
         * INBOUND => s_i = 3, s_o = 0, occupancy = 1
         *
         * OUTBOUND => s_i = 0, s_o = 1, occupancy = 1 (because the node is not completely cleared yet)
         *
         * OUTBOUND => s_i = 0, s_o = 2, occupancy = 0 (because the node is now entirely cleared, and ready for another
         * match)
         */

        var inputState = 0
        var outputState = 0
        var currentOccupancy = this.initialOccupancy

        return _log.map { (instant, direction) ->
            // Reset state variables
            if (inputState == inputs) {
                inputState = 0
            }

            instant to
                if (direction == MovementDirection.OUTBOUND) {
                    if (++outputState == outputs) {
                        outputState = 0
                        --currentOccupancy
                    } else {
                        currentOccupancy
                    }
                } else {
                    if (inputState == 0) {
                        inputState++
                        ++currentOccupancy
                    } else {
                        currentOccupancy
                    }
                }
        }
    }
}

enum class MovementDirection {
    OUTBOUND,
    INBOUND,
}

context(sim: Simulator)
internal fun defaultNodeLogOf(node: Node): NodeLog {
    return when (node) {
        is MatchNode<*, *, *> -> {
            NodeLog_MultiIO(sim.startTime, 1, 2)
        }
        is SplitNode<*, *, *> -> {
            NodeLog_MultiIO(sim.startTime, 2, 1)
        }
        else -> {
            NodeLog(sim.startTime)
        }
    }
}

fun main() {
    val s = Clock.System.now()
    val nl = NodeLog_MultiIO(s, 3, 2)
    nl.add(s + 5.seconds, MovementDirection.INBOUND)
    nl.add(s + 10.seconds, MovementDirection.INBOUND)
    nl.add(s + 15.seconds, MovementDirection.INBOUND)
    nl.add(s + 20.seconds, MovementDirection.OUTBOUND)
    nl.add(s + 25.seconds, MovementDirection.OUTBOUND)

    nl.sample(s + 30.seconds)
    println(nl.occupancyLog)
}
