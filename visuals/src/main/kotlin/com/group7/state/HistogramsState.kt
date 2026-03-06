package com.group7.state

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.dynatrace.dynahist.Histogram
import com.dynatrace.dynahist.layout.LogQuadraticLayout
import com.group7.metrics.InstantaneousMetric
import com.group7.metrics.Metric
import com.group7.metrics.MetricsTracker
import kotlin.time.Instant
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.trySendBlocking
import kotlinx.coroutines.flow.receiveAsFlow

/**
 * Maintains per-metric dynahist histograms for instantaneous metrics.
 *
 * Because histogram updates arrive from the simulation thread, mutations are enqueued via an unbounded [Channel] and
 * later drained on the UI thread — either continuously by [updateLive] (live mode) or in bulk by [flushUpdates]
 * (batch/step mode).
 */
class HistogramsState(metricsTracker: MetricsTracker) {
    var latestTimeSeen by mutableStateOf(Instant.DISTANT_PAST)
        private set

    /** Per-metric histograms for instantaneous metrics, recorded incrementally via onFire. */
    private val histograms =
        metricsTracker.allMetrics.filterIsInstance<InstantaneousMetric>().associateWith {
            Histogram.createDynamic(LogQuadraticLayout.create(1e-5, 1e-2, -1e15, 1e15))
        }

    private val updateActions = Channel<() -> Unit>(Channel.UNLIMITED)

    init {
        metricsTracker.allMetrics.filterIsInstance<InstantaneousMetric>().forEach { metric ->
            metric.onFire { _, value ->
                val histogram = histograms.getValue(metric)
                // Histograms are not thread-safe, so we enqueue updates which will later be performed on the UI
                // thread
                updateActions.trySendBlocking { histogram.addValue(value) }
            }
        }
    }

    // Must be called on the UI thread
    fun getHistogram(metric: Metric) = histograms[metric]

    suspend fun updateLive() {
        updateActions.receiveAsFlow().collect { it() }
    }

    fun flushUpdates(currentTime: Instant) {
        while (true) {
            val action = updateActions.tryReceive().getOrNull() ?: break
            action()
        }
        latestTimeSeen = currentTime
    }

    fun updateTime(currentTime: Instant) {
        latestTimeSeen = currentTime
    }
}
