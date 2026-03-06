package com.group7.metrics

import com.group7.MetricReporter
import com.group7.Scenario
import kotlin.time.Instant

data class MetricValue(val time: Instant, val value: Double)

class MetricsTracker(scenario: Scenario, downsample: Boolean) : MetricReporter {
    val metricGroups = scenario.metrics.groupBy { it.name }
    val allMetrics = metricGroups.values.asSequence().flatten().flatMap { it.allMetrics }.toList()
    private val buffers = allMetrics.associateWithTo(mutableMapOf()) { MetricData(it is ContinuousMetric, downsample) }
    private val continuousMetrics =
        allMetrics.asSequence().filterIsInstance<ContinuousMetric>().map { it to buffers.getValue(it) }.toList()

    fun getMetricDataPoints(currentTime: Instant, metric: Metric): List<MetricValue> {
        val recorded = buffers.getValue(metric).values
        if (metric is ContinuousMetric && recorded.isNotEmpty() && recorded.last().time != currentTime) {
            // End the downsampled sample
            return recorded.add(MetricValue(currentTime, recorded.last().value))
        }
        return recorded
    }

    init {
        for (metric in allMetrics) {
            if (metric is InstantaneousMetric) {
                val buffer = buffers.getValue(metric)
                metric.onFire { currentTime, value ->
                    if (!value.isNaN()) {
                        buffer.add(currentTime, value)
                    }
                }
            }
        }
    }

    override fun report(currentTime: Instant) {
        for ((metric, buffer) in continuousMetrics) {
            val value = metric.report(currentTime)
            if (value.isNaN()) {
                continue
            }
            buffer.add(currentTime, value)
        }
    }
}
