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
    while (!simulator.isFinished) {
        simulator.nextStep()
    }
}

/**
 * Compares against stored golden data
 *
 * @param compareMode Comparison mode should either be "raw only", "ci only", "all"
 */
fun compareGoldenData(
    scenario: Scenario,
    folderPath: String,
    metricNames: List<String>,
    compareMode: String = "all",
    deleteTempFiles: Boolean = true,
) {
    require(compareMode in listOf("raw only", "ci only", "all")) {
        "Comparison mode should either be \"raw only\", \"ci only\", \"all\""
    }

    val tempFolderPath = "$folderPath/temp"
    if (!File(tempFolderPath).exists()) {
        val simulator =
            Simulator(
                EventLog.noop(),
                scenario,
                metricReporter = WriteOutMetricsReporter(scenario, tempFolderPath, fileCreationVerbose = false),
            )
        while (!simulator.isFinished) {
            simulator.nextStep()
        }
    }

    for (metricName in metricNames) {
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
    }

    // Delete generated files
    if (deleteTempFiles) {
        File("$folderPath/temp").deleteRecursively()
    }
}
