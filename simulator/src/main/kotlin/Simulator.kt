package com.group7

import java.util.*
import kotlin.time.Duration
import kotlin.time.Instant

sealed interface Simulator {
    val isFinished: Boolean
    val currentTime: Instant
    val startTime: Instant

    val nextEventTime: Instant?

    val nodeLogs: Map<Node, NodeLog>

    fun nextStep()

    fun log(message: () -> String)

    /**
     * Informs internal node metric loggers to generate metrics since the last time the loggers were sampled. The
     * loggers are then cleared for the next simulator run
     */
    fun sampleLoggers()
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
    override val startTime: Instant = defaultStartTime,
    private val trackedNodes: Set<Node> = emptySet(),
) : Simulator {
    private val diary = PriorityQueue<Event>()

    private val _nodeLogs = mutableMapOf<Node, NodeLog>()

    override val nodeLogs: Map<Node, NodeLog>
        get() = _nodeLogs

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

    override fun sampleLoggers() {
        this._nodeLogs.values.forEach { nl -> nl.sample(currentTime) }
    }

    fun scheduleDelayed(delay: Duration, callback: () -> Unit) {
        diary.add(Event(currentTime + delay, callback))
    }

    fun <T> notifySend(from: Node, to: Node, data: T) {
        // Log to internal node log
        if (from in trackedNodes) {
            _nodeLogs.getOrPut(from) { defaultNodeLogOf(from) }.add(currentTime, MovementDirection.OUTBOUND)
        }

        if (to in trackedNodes) {
            _nodeLogs.getOrPut(to) { defaultNodeLogOf(to) }.add(currentTime, MovementDirection.INBOUND)
        }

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
