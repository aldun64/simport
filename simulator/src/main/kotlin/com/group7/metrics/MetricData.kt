package com.group7.metrics

import com.group7.Simulator
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList

internal sealed interface MetricData {
    val values: List<MetricValue>

    fun add(currentTime: Instant, value: Double)
}

internal fun MetricData(isContinuous: Boolean, downsample: Boolean) =
    if (downsample) {
        DownsampledMetricData(isContinuous)
    } else {
        RawMetricData()
    }

private class DownsampledMetricData(private val isContinuous: Boolean) : MetricData {
    private val chunkMembers = Array(DESIRED_SAMPLES) { mutableListOf<Double>() }
    private val newValues = ArrayList<MetricValue>(DESIRED_SAMPLES)

    override var values = persistentListOf<MetricValue>()
        private set

    override fun add(currentTime: Instant, value: Double) {
        values = values.add(MetricValue(currentTime, value))
        if (values.size >= 2 * DESIRED_SAMPLES) {
            collapse(currentTime)
        }
    }

    private fun collapse(latestTime: Instant) {
        val startTime = Simulator.START_TIME
        val startMillis = startTime.toEpochMilliseconds()
        val endMillis = latestTime.toEpochMilliseconds()
        val durationMillis = endMillis - startMillis

        // Edge case: Time hasn't elapsed. Simply truncate to prevent unbounded growth.
        if (durationMillis <= 0) {
            values = values.takeLast(DESIRED_SAMPLES).toPersistentList()
            return
        }

        val chunkDuration = durationMillis.toDouble() / DESIRED_SAMPLES

        for (item in values) {
            val (time, v) = item
            val timeMillis = time.toEpochMilliseconds()

            // Map the timestamp to its corresponding bucket (0 to DESIRED_SAMPLES - 1)
            val chunkIdx = ((timeMillis - startMillis) / chunkDuration).toInt().coerceIn(0, DESIRED_SAMPLES - 1)

            chunkMembers[chunkIdx].add(v)
        }

        for (i in 0..<DESIRED_SAMPLES) {
            val members = chunkMembers[i]
            if (members.isNotEmpty()) {
                // Collapse non-empty chunks
                val avgElapsed = i * chunkDuration + chunkDuration / 2
                val newValue =
                    if (isContinuous) {
                        members.average()
                    } else {
                        members.random()
                    }
                newValues.add(MetricValue(startTime + avgElapsed.milliseconds, newValue))
            }
            members.clear()
        }

        values = newValues.toPersistentList()
        newValues.clear()
    }

    private companion object {
        private const val DESIRED_SAMPLES = 5000
    }
}

private class RawMetricData : MetricData {
    override var values = persistentListOf<MetricValue>()
        private set

    override fun add(currentTime: Instant, value: Double) {
        values = values.add(MetricValue(currentTime, value))
    }
}
