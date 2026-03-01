package com.group7.utils

import com.group7.EventLog
import com.group7.Scenario
import com.group7.Simulator
import io.kotest.matchers.shouldBe
import java.io.File

/** Generates golden data using the scenario provided, assuming only one metric is active at time */
fun generateGoldenData(scenario: Scenario, folderPath: String) {
    // Run simulation
    val simulator =
        Simulator(
            EventLog.noop(),
            scenario,
            metricReporter = WriteOutMetricsReporter(scenario, folderPath, fileCreationVerbose = true),
        )
    val startTime = simulator.currentTime
    while (!simulator.isFinished) {
        simulator.nextStep()
    }
}

/** Compares against stored golden data */
fun compareGoldenData(scenario: Scenario, folderPath: String, metricName: String, deterministic: Boolean = true) {
    val simulator =
        Simulator(
            EventLog.noop(),
            scenario,
            metricReporter = WriteOutMetricsReporter(scenario, "$folderPath/temp", fileCreationVerbose = false),
        )
    while (!simulator.isFinished) {
        simulator.nextStep()
    }

    // Compare against golden raw data
    val goldenRawFiles = File("$folderPath/raw/$metricName").listFiles().sortedBy { it.name }
    val generatedRawFiles = File("$folderPath/temp/raw/$metricName").listFiles().sortedBy { it.name }
    for ((goldenData, generated) in goldenRawFiles.zip(generatedRawFiles)) {
        goldenData.readLines() shouldBe generated.readLines()
    }

    // Compare CI data
    val goldenCIFiles = File("$folderPath/ci/$metricName").listFiles().sortedBy { it.name }
    val generatedCIFiles = File("$folderPath/temp/ci/$metricName").listFiles().sortedBy { it.name }
    for ((goldenData, generated) in goldenCIFiles.zip(generatedCIFiles)) {
        goldenData.readLines() shouldBe generated.readLines()
    }

    // Delete generated files
    File("$folderPath/temp").deleteRecursively()
}
