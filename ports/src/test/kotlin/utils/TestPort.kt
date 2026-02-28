package com.group7.utils

import com.group7.EventLog
import com.group7.Scenario
import com.group7.Simulator
import com.group7.dsl.*
import com.group7.generators.Delays
import com.group7.generators.Generators
import com.group7.generators.take
import io.kotest.matchers.shouldBe
import java.io.File
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

/**
 * A test port for golden data for metrics testing, is designed to have enough queues and buffers to draw data and
 * analyse data from.
 */
fun testPort(): Scenario = buildScenario {
    arrivalsWithLoss(
            "Arriving into port",
            Generators.constant({ TestVehicle }, Delays.fixed(40.seconds)).take(NUM_VEHICLES),
        )
        .thenBoundedQueue("Buffer 1", 15)
        .thenFork("Fork", 5) { i, lane -> lane.thenService("ASC $i", Delays.fixed(5.minutes)) }
        .thenJoin("Join")
        .thenService("Exit gate", Delays.fixed(3.minutes), 6)
        .thenSink("Leaving port")
}

/** Generates golden data using the scenario provided, assuming only one metric is active at time */
fun generateGoldenData(scenario: Scenario, folderPath: String = "src/test/kotlin/metrics/golden_data") {
    // Run simulation
    val simulator = Simulator(EventLog.noop(), scenario, metricReporter = WriteOutMetricsReporter(scenario, folderPath))
    val startTime = simulator.currentTime
    while (!simulator.isFinished) {
        simulator.nextStep()
    }
}

/** Compares against stored golden data */
fun compareGoldenData(
    scenario: Scenario,
    folderPath: String = "src/test/kotlin/metrics/golden_data",
    metricName: String,
) {
    val simulator =
        Simulator(EventLog.noop(), scenario, metricReporter = WriteOutMetricsReporter(scenario, "$folderPath/temp"))
    while (!simulator.isFinished) {
        simulator.nextStep()
    }

    // Compare against stored data
    val goldenDataFiles = File("$folderPath/$metricName").listFiles().sortedBy { it.name }
    val generatedFiles = File("$folderPath/temp/$metricName").listFiles().sortedBy { it.name }
    for ((goldenData, generated) in goldenDataFiles.zip(generatedFiles)) {
        goldenData.readLines() shouldBe generated.readLines()
    }

    // Delete generated files
    File("$folderPath/temp").deleteRecursively()
}
