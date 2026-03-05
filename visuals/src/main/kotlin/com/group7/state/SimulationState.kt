package com.group7.state

import com.group7.MetricReporter
import com.group7.Scenario
import com.group7.metrics.MetricsTracker
import kotlin.time.Instant

class SimulationState(val scenario: Scenario) : MetricReporter {
    private var isBatching = false
    private var lastUpdateTime = Instant.DISTANT_PAST

    private val metricsTracker = MetricsTracker(scenario)
    val chartsState = ChartsState(metricsTracker)
    val histogramsState = HistogramsState(metricsTracker)
    val progressBarsState = ProgressBarsState(scenario)

    val metricGroups
        get() = metricsTracker.metricGroups

    override fun report(currentTime: Instant) {
        lastUpdateTime = currentTime

        metricsTracker.report(currentTime)
        if (!isBatching) {
            chartsState.update(currentTime, false)
            progressBarsState.update(currentTime)
        }
    }

    fun beginBatch() {
        isBatching = true
    }

    fun endBatch() {
        isBatching = false
        chartsState.update(lastUpdateTime, true)
        progressBarsState.update(lastUpdateTime)
    }
}
