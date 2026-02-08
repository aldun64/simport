package com.group7.nodes

import com.group7.Node
import com.group7.Simulator
import com.group7.channels.*
import com.group7.policies.queue.FIFOQueuePolicy
import com.group7.policies.queue.QueuePolicy
import com.group7.properties.Container
import com.group7.properties.Queue

class QueueNode<T>(
    label: String,
    source: PushInputChannel<T>,
    private val destination: PullOutputChannel<T>,
    private val policy: QueuePolicy<T> = FIFOQueuePolicy(),
) : Node(label, listOf(source), listOf(destination)), Queue {

    init {
        source.onReceive { onArrive(it) }
        destination.onPull { emit() }
    }

    context(_: Simulator)
    override fun onStart() {
        if (policy.reportOccupancy() > 0) {
            destination.markReady()
        }
    }

    override val occupants
        get() = policy.reportOccupancy()

    context(sim: Simulator)
    private fun onArrive(obj: T) {
        policy.enqueue(obj)
        sim.notifyMetricChange(this as Container, Container::occupants, occupants)

        destination.markReady()
    }

    context(sim: Simulator)
    private fun emit(): T {
        val result = policy.dequeue()
        sim.notifyMetricChange(this as Container, Container::occupants, occupants)

        if (policy.reportOccupancy() == 0) {
            destination.markNotReady()
        }
        return result
    }
}
