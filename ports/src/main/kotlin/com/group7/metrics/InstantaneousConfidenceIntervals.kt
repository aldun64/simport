package com.group7.metrics

import com.group7.metrics.batchmeans.AdaptiveSampleBatchMeans

class InstantaneousConfidenceIntervals(
    private val metric: InstantaneousMetric,
    alpha: Double = 0.05, // 95% CI
    steadyStateDetector: SteadyStateDetector = R5Instantaneous(metric),
) : ConfidenceIntervals(metric, alpha, steadyStateDetector, AdaptiveSampleBatchMeans()) {
    init {
        metric.onFire { currentTime, value ->
            if (steadyStateDetector.isSteady(currentTime)) {
                (batchMeans as AdaptiveSampleBatchMeans).add(value)
            }
        }
    }
}
