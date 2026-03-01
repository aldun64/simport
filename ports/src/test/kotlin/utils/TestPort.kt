package com.group7.utils

import com.group7.Scenario
import com.group7.dsl.*
import com.group7.generators.Delays
import com.group7.generators.Generators
import com.group7.generators.take
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

/**
 * A test port for golden data for metrics testing, is designed to have enough queues and buffers to draw data and
 * analyse data from.
 */
fun deterministicTestPort(): Scenario = buildScenario {
    arrivalsWithLoss(
            "Arriving into port",
            Generators.constant({ TestVehicle }, Delays.fixed(40.seconds)).take(NUM_VEHICLES),
        )
        .thenBoundedQueue("Buffer 1", 15)
        .thenFork("Fork", 10) { i, lane -> lane.thenService("ASC $i", Delays.fixed(5.minutes)) }
        .thenJoin("Join")
        .thenService("Exit gate", Delays.fixed(3.minutes), 6)
        .thenSink("Leaving port")
}

/**
 * Test port for non-deterministic tests, that tests whether tools converge to some golden value with some epsilon
 * error.
 */
fun nonDeterministicTestPort(): Scenario = buildScenario {
    arrivalsWithLoss(
            "Arriving into port",
            Generators.constant({ TestVehicle }, Delays.exponentialWithMean(50.seconds)).take(NUM_VEHICLES),
        )
        .thenBoundedQueue("Buffer 1", 15)
        .thenFork("Fork", 5) { i, lane -> lane.thenService("ASC $i", Delays.exponentialWithMean(5.minutes)) }
        .thenJoin("Join")
        .thenService("Exit gate", Delays.exponentialWithMean(3.minutes), 6)
        .thenSink("Leaving port")
}
