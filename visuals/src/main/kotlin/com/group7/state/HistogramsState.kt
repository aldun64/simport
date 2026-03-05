package com.group7.state

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.dynatrace.dynahist.Histogram
import com.dynatrace.dynahist.layout.LogQuadraticLayout
import com.group7.metrics.InstantaneousMetric
import com.group7.metrics.Metric
import com.group7.metrics.MetricsTracker
import java.util.concurrent.ConcurrentLinkedQueue
import kotlin.time.Instant

class HistogramsState(metricsTracker: MetricsTracker, private val isBatching: () -> Boolean) {
    var latestTimeSeen by mutableStateOf(Instant.DISTANT_PAST)
        private set

    /** Per-metric histograms for instantaneous metrics, recorded incrementally via onFire. */
    private val histograms =
        metricsTracker.allMetrics.filterIsInstance<InstantaneousMetric>().associateWith {
            Histogram.createDynamic(LogQuadraticLayout.create(1e-5, 1e-2, -1e15, 1e15))
        }

    private val updateActions = ConcurrentLinkedQueue<() -> Unit>()

    init {
        metricsTracker.allMetrics.filterIsInstance<InstantaneousMetric>().forEach { metric ->
            metric.onFire { currentTime, value ->
                val histogram = histograms.getValue(metric)
                // Histograms are not thread-safe, so we enqueue updates which will later be performed on the UI
                // thread
                updateActions.add { histogram.addValue(value) }
                latestTimeSeen = currentTime
            }
        }
    }

    // Must be called on the UI thread
    fun getHistogram(metric: Metric): Histogram? {
        if (!isBatching()) {
            update()
        }
        return histograms[metric]
    }

    // Must be called on the UI thread
    fun update() {
        val toUpdate = updateActions.size
        repeat(toUpdate) {
            val action = updateActions.poll()
            action()
        }
    }
}
