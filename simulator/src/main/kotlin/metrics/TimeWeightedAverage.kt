package com.group7.metrics

import com.group7.Metric
import com.group7.Simulator
import kotlin.time.Instant

class TimeWeightedAverage(initialValue: Int, private val initialTime: Instant) : Metric<Int, Double> {
    private var lastValue = initialValue
    private var lastTime = initialTime
    private var sum = 0.0

    context(sim: Simulator)
    override fun onChange(newValue: Int) {
        val dt = (sim.currentTime - lastTime)
        sum += lastValue * dt.inWholeSeconds
        lastValue = newValue
        lastTime = sim.currentTime
    }

    context(sim: Simulator)
    override fun finalize() {
        val dt = (sim.currentTime - lastTime)
        sum += lastValue * dt.inWholeSeconds
    }

    context(sim: Simulator)
    override fun report(): Double {
        return sum / (sim.currentTime - initialTime).inWholeSeconds
    }
}
