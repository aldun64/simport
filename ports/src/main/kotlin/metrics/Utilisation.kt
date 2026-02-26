package com.group7.metrics

import com.group7.NodeGroup
import com.group7.properties.CapacityBound
import kotlin.time.Instant

sealed class Utilisation : ContinuousMetric() {

    protected abstract val current: Double

    override fun reportImpl(previousTime: Instant, currentTime: Instant) = current

    class Local(private val container: CapacityBound<*>) : Utilisation() {
        override val current
            get() = container.utilisation
    }

    companion object : MetricFactory<CapacityBound<*>> {
        override fun create(node: CapacityBound<*>): MetricGroup {
            val raw = Local(node)
            val cis = ContinuousConfidenceIntervals(raw)
            return MetricGroup("Utilisation", node as NodeGroup, raw, cis.moments())
        }
    }
}
