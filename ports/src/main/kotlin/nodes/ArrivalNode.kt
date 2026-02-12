package com.group7.nodes

import com.group7.Simulator
import com.group7.SourceNode
import com.group7.channels.PushOutputChannel
import com.group7.channels.send
import com.group7.generators.DelayProvider
import com.group7.generators.Generator
import com.group7.properties.HasDelayProvider
import com.group7.properties.HasGenerator

/**
 * Simulates connection to the outside world, generates based on some script (Generator) and sends this traffic
 * generated to its Output channel
 */
class ArrivalNode<OutputT>(
    label: String,
    private val destination: PushOutputChannel<OutputT>,
    private val generator: Generator<OutputT>,
) : SourceNode(label, listOf(destination)), HasGenerator, HasDelayProvider {

    override val getGenerator: Generator<OutputT>
        get() = generator

    override val getDelayProvider: DelayProvider
        get() = generator.delayProvider

    context(_: Simulator)
    override fun onStart() {
        scheduleNext()
    }

    context(_: Simulator)
    private fun scheduleNext() {
        if (generator.hasNext()) {
            val (obj, delay) = generator.next()
            scheduleDelayed(delay) {
                scheduleNext()
                destination.send(obj)
            }
        }
    }
}
