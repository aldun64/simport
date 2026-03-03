package com.group7.utils

import com.group7.Scenario
import com.group7.dsl.*
import com.group7.generators.Delays
import com.group7.generators.Generators
import com.group7.generators.take
import com.group7.metrics.ResidenceTime
import com.group7.policies.generic_fj.FirstAvailablePolicy
import com.group7.policies.generic_fj.forkPolicy
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import umontreal.ssj.rng.MRG32k3a

/**
 * A test port for golden data for metrics testing, is designed to have enough queues and buffers to draw data and
 * analyse data from.
 *
 * @param seed seed for random generators in the prot. The seed should match the same seed used when generating the
 *   golden tests, such that the data would match
 */
fun deterministicTestPort(seed: Int): Scenario = buildScenario {
    MRG32k3a.setPackageSeed(LongArray(6) { seed.toLong() })

    arrivalsWithLoss(
            "Arriving into port",
            Generators.constant({ TestVehicleInstance() }, Delays.exponentialWithMean(40.seconds)).take(NUM_VEHICLES),
        )
        .thenBoundedQueue("Buffer 1", 15)
        .thenPump()
        .thenFork("Fork", 10, policy = forkPolicy(FirstAvailablePolicy())) { i, lane ->
            lane.thenService("ASC $i", Delays.exponentialWithMean(5.minutes))
        }
        .thenJoin("Join")
        .thenQueue("After service buffer")
        .thenService("Exit gate", Delays.exponentialWithMean(3.minutes), 6)
        .thenSink("Leaving port")
}

/** A test port with certain nodes converging to a desired value, which will be checked against golden data */
fun convergingPort(numVehicles: Int = 1000): Scenario =
    buildScenario {
            arrivals(
                    "Arriving into port",
                    Generators.constant({ TestVehicleInstance() }, Delays.fixed(0.seconds)).take(numVehicles),
                )
                .thenQueue("Buffer")
                .thenService("Service", Delays.exponentialWithMean(5.minutes))
                .thenSink("Sink")
        }
        .withMetrics { trackAll(ResidenceTime) }
