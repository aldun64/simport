package com.group7.metrics

import com.group7.NodeGroup
import com.group7.Simulator
import com.group7.properties.Container
import com.group7.utils.suffix
import kotlin.time.DurationUnit

sealed class Throughput : RateMetric() {

    context(sim: Simulator)
    protected fun notify() {
        notify(sim.currentTime)
    }

    class Local(container: Container<*>) : Throughput() {
        init {
            container.onLeave { notify() }
        }
    }

    companion object : MetricFactory<Container<*>> {
        override fun create(node: Container<*>): MetricGroup = create(node, DurationUnit.HOURS)

        fun create(node: Container<*>, unit: DurationUnit): MetricGroup {
            val raw = Local(node)
            val cis = RateConfidenceIntervals(raw, R5Instantaneous(InterDepartureTime.Local(node, unit)))
            return MetricGroup("Throughput (objects / ${unit.suffix})", node as NodeGroup, null, cis.moments())
        }
    }
}
