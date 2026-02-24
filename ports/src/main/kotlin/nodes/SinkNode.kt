package com.group7.nodes

import com.group7.Simulator
import com.group7.channels.PushInputChannel
import com.group7.channels.onReceive
import com.group7.properties.Sink

/**
 * Controls how metrics view this sink node. If the sink is a GLOBAL_SINK, then items arriving into this sink would be
 * considered "leaving" the network properly and contribute to global throughput and other global metrics. Whereas a
 * metric labelled an INTERMEDIATE_SINK would hide the sink node from the metric system, and items entering it will be
 * lost.
 */
enum class SinkNodeType {
    GLOBAL_SINK,
    INTERMEDIATE_SINK,
}

class SinkNode<InputT>(
    label: String,
    source: PushInputChannel<InputT>,
    val type: SinkNodeType = SinkNodeType.GLOBAL_SINK,
) : ContainerNode<InputT>(label, listOf(source), emptyList()), Sink<InputT> {

    private val results = mutableMapOf<InputT, Int>()

    override var occupants = 0
        private set

    init {
        source.onReceive {
            results.compute(it) { _, count -> (count ?: 0) + 1 }
            occupants++
            notifyEnter(it)
        }
    }

    override fun onLeave(
        callback:
            context(Simulator)
            (InputT) -> Unit
    ) {}
}
