package com.group7.metrics

import com.group7.NodeGroup
import com.group7.Simulator
import com.group7.properties.Container
import kotlin.time.DurationUnit
import kotlin.time.Instant

sealed class Throughput() : ContinuousMetric() {

    private var seen: Int = 0
    private var startTime: Instant? = null

    override fun reportImpl(previousTime: Instant, currentTime: Instant): Double {
        if (startTime == null) {
            return 0.0
        }

        return seen.toDouble() / (currentTime - startTime!!).toDouble(DurationUnit.SECONDS)
    }

    context(sim: Simulator)
    protected fun notifySeen() {
        if (startTime == null) {
            startTime = sim.startTime
        }
        seen++
    }

    class Local(container: Container<*>) : Throughput() {
        init {
            container.onLeave { notifySeen() }
        }
    }

    companion object : MetricFactory<Container<*>> {
        override fun create(node: Container<*>): MetricGroup {
            val raw = Local(node)
            val cis = ContinuousConfidenceIntervals(raw)
            return MetricGroup("Throughput (objects / s)", node as NodeGroup, raw, cis.moments())
        }
    }
}
