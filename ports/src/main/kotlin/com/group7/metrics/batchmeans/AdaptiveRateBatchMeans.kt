package com.group7.metrics.batchmeans

import com.group7.Simulator
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.DurationUnit
import kotlin.time.Instant

class AdaptiveRateBatchMeans(
    private val durationUnit: DurationUnit,
    initialBatchInterval: Duration = 1.milliseconds,
    targetBatches: Int = 32,
) : AdaptiveBatchMeans(targetBatches) {
    private var batchInterval = initialBatchInterval

    private var currentBatchCount = 0L
    private var currentBatchStart = Simulator.START_TIME

    private var lastUpdateTime = Simulator.START_TIME

    fun update(currentTime: Instant) {
        if (currentTime < lastUpdateTime) {
            throw IllegalArgumentException("Time cannot go backwards")
        }

        updateBatches(currentTime)
        lastUpdateTime = currentTime
    }

    private fun updateBatches(currentTime: Instant) {
        var processTime = lastUpdateTime

        while (processTime < currentTime) {
            val batchEnd = currentBatchStart + batchInterval
            val segmentEnd = minOf(batchEnd, currentTime)

            processTime = segmentEnd

            if (processTime >= batchEnd) {
                closeBatch()
            }
        }

        currentBatchCount++
    }

    private fun closeBatch() {
        val rate = currentBatchCount / batchInterval.toDouble(durationUnit)
        currentBatchCount = 0
        currentBatchStart += batchInterval

        if (addBatchAndCollapse(rate)) {
            batchInterval *= 2
        }
    }
}
