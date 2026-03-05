package com.group7.state

import kotlin.time.Instant

data class ProgressBar(val label: String, val startTime: Instant, val endTime: Instant) {
    fun duration() = endTime - startTime

    fun proportionCompleted(currentTime: Instant): Float {
        val totalDuration = endTime - startTime
        val completedDuration = currentTime - startTime
        val percentageOfTimeRemaining = completedDuration / totalDuration
        return percentageOfTimeRemaining.coerceAtLeast(0.0).toFloat()
    }

    fun shouldShow(currentTime: Instant) = currentTime < endTime
}
