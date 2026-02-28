package com.group7.metrics

import com.group7.NodeGroup
import com.group7.Simulator
import com.group7.properties.Container
import com.group7.utils.suffix
import kotlin.time.DurationUnit

sealed class ArrivalRate : RateMetric() {

    context(sim: Simulator)
    protected fun notify() {
        notify(sim.currentTime)
    }

    class Local(container: Container<*>) : ArrivalRate() {
        init {
            container.onEnter { notify() }
        }
    }

    companion object : MetricFactory<Container<*>> {
        override fun create(node: Container<*>): MetricGroup = create(node, DurationUnit.HOURS)

        fun create(node: Container<*>, unit: DurationUnit): MetricGroup {
            val raw = Local(node)
            val cis = RateConfidenceIntervals(raw, R5Instantaneous(InterArrivalTime.Local(node, unit)))
            return MetricGroup("Arrival rate (objects / ${unit.suffix})", node as NodeGroup, null, cis.moments())
        }
    }
}
