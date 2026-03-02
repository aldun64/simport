package com.group7.utils

import com.group7.EventLog
import com.group7.Scenario
import com.group7.Simulator
import java.io.File
import org.opentest4j.AssertionFailedError
import org.opentest4j.FileInfo

private val inCI = System.getenv("CI") == "true"

/** Generates golden data using the scenario provided, assuming only one metric is active at time */
internal fun generateGoldenData(scenario: Scenario, folderPath: String) {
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
internal fun compareGoldenData(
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
        compareTwoFolders(goldenRawFiles, generatedRawFiles)

        // Compare CI data
        val goldenCIFiles = File("$folderPath/ci/$metricName").listFiles().sortedBy { it.name }
        val generatedCIFiles = File("$folderPath/temp/ci/$metricName").listFiles().sortedBy { it.name }
        compareTwoFolders(goldenCIFiles, generatedCIFiles)
    }

    // Delete generated files
    if (deleteTempFiles) {
        File("$folderPath/temp").deleteRecursively()
    }
}

// fun generateDiff(goldenFiles: List<File>, generatedFiles: List<File>, goldenFilesDir: String) {
//    val diff = goldenFiles.toSet() - generatedFiles.toSet()
//    if (diff.isEmpty()) {
//        // No difference between the temp files and the generated files.
//        return
//    } else if (inCI) {
//        // Fail the test
//        error("File missing from golden test")
//    } else {
//        // Copy the difference into the golden test folder.
//        diff.forEach { file -> file.copyTo(File("$goldenFilesDir/${file.name}"), true) }
//        print("File missing from golden test")
//    }
// }

/** Clean up EOL differences between OSs, and standardises the string to be comparable */
fun String.standardiseString(): String {
    return this.lowercase().trim().replace(Regex.fromLiteral("\r\n|\r|\n"), "\n")
}

fun compareTwoFolders(goldenFiles: List<File>, generatedFiles: List<File>) {
    for ((goldenData, generated) in goldenFiles.zip(generatedFiles)) {
        val (golden, actual) = goldenData.readText().standardiseString() to generated.readText().standardiseString()
        if (golden != actual) {
            throw AssertionFailedError(
                "${goldenData.path} is not identical to ${generated.path}",
                FileInfo(goldenData.absolutePath, golden.toByteArray()),
                actual,
            )
        }
    }
}
