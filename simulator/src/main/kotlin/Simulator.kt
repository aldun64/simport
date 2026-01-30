package com.group7

import java.util.*
import kotlin.time.Duration
import kotlin.time.Instant

sealed interface Simulator {
    val isFinished: Boolean
    val currentTime: Instant

    val nextEventTime: Instant?

    fun nextStep()

    fun log(message: () -> String)

    /** Informs internal node metric loggers to stop */
    fun stopMetricLoggers()
}

fun Simulator(log: EventLog, scenario: Scenario): Simulator = SimulatorImpl(log, scenario)

internal fun Simulator.asImpl() =
    when (this) {
        is SimulatorImpl -> this
    }

private val defaultStartTime = Instant.parse("2000-01-01T00:00:00Z")

internal class SimulatorImpl(
    private val log: EventLog,
    private val scenario: Scenario,
    private val startTime: Instant = defaultStartTime,
) : Simulator {
    private val diary = PriorityQueue<Event>()

    private val _nodeLog = mutableMapOf<Node, NodeLog>()

    override var currentTime = startTime
        private set

    init {
        startNodes()
    }

    override val isFinished
        get() = diary.isEmpty()

    override val nextEventTime: Instant?
        get() = diary.peek()?.time

    override fun nextStep() {
        val nextEvent = diary.poll() ?: return
        currentTime = nextEvent.time
        nextEvent.action()
    }

    override fun stopMetricLoggers() {
        this._nodeLog.values.forEach { nl -> nl.stopLogger(currentTime) }
    }

    fun scheduleDelayed(delay: Duration, callback: () -> Unit) {
        diary.add(Event(currentTime + delay, callback))
    }

    fun <T> notifySend(from: Node, to: Node, data: T) {
        // Log to internal node log
        _nodeLog.getOrDefault(from, NodeLog(startTime)).add(currentTime, MovementDirection.OUTBOUND)
        _nodeLog.getOrDefault(to, NodeLog(startTime)).add(currentTime, MovementDirection.INBOUND)

        // Pass to logger
        log.log(currentTime) { "Sending $data from $from to $to" }
    }

    /** Channel notifies the simulator that it is now open. */
    fun notifyOpened(channel: OutputChannel<*>) {
        log.log(currentTime) { "Channel opened: $channel" }
    }

    fun notifyClosed(channel: OutputChannel<*>) {
        log.log(currentTime) { "Channel closed: $channel" }
    }

    /** Node policies can log any arbitrary events with the simulator, usually internal changes */
    override fun log(message: () -> String) {
        log.log(currentTime, message)
    }

    private fun startNodes() {
        val stack = scenario.sources.toMutableList<Node>()
        val visited = stack.toMutableSet()

        while (stack.isNotEmpty()) {
            val node = stack.removeLast()

            node.onStart()
            for (outgoing in node.outgoing) {
                val downstream = outgoing.downstreamNode
                if (visited.add(downstream)) {
                    stack.add(downstream)
                }
            }
        }
    }
}

private data class Event(val time: Instant, val action: () -> Unit) : Comparable<Event> {
    override fun compareTo(other: Event): Int = time.compareTo(other.time)
}
