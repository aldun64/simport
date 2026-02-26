package com.group7.metrics

import com.group7.NodeGroup
import com.group7.Simulator
import com.group7.properties.Container
import kotlin.time.Instant

sealed class ArrivalRate() : InstantaneousMetric() {

    private var firstTime: Instant? = null
    private var seen: Int = 0

    context(sim: Simulator)
    protected fun notifySeen() {
        val currentTime = sim.currentTime
        if (firstTime == null) {
            firstTime = currentTime
        } else {
            seen++
            notify(currentTime, seen.toDouble() / (currentTime.epochSeconds - firstTime!!.epochSeconds))
        }
    }

    class Local(container: Container<*>) : ArrivalRate() {
        init {
            container.onEnter { notifySeen() }
        }
    }

    companion object : MetricFactory<Container<*>> {
        override fun create(node: Container<*>): MetricGroup {
            val raw = Local(node)
            val cis = InstantaneousConfidenceIntervals(raw)
            return MetricGroup("Arrival rate (objects / s)", node as NodeGroup, raw, cis.moments())
        }
    }
}
