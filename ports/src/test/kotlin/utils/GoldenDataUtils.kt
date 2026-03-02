package com.group7.utils

import com.group7.EventLog
import com.group7.Scenario
import com.group7.Simulator
import java.io.File
import org.opentest4j.AssertionFailedError
import org.opentest4j.FileInfo

private val inCI = System.getenv("CI") == "true"
private const val DEFAULT_SEPARATOR = "\n"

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

    // Generate the temp files, or read from existing temp files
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

    // Comparing the golden data against the temp metrics generated
    for (metricName in metricNames) {
        // Compare against golden raw data
        val goldenRawFiles: List<File>
        try {
            goldenRawFiles = File("$folderPath/raw/$metricName").listFiles().sortedBy { it.name }
        } catch (_: NullPointerException) {
            // Generate golden test files
            generateGoldenData(scenario, folderPath)
            if (inCI) {
                error("Golden data is missing from the test suit")
            }
            return
        }
        val generatedRawFiles = File("$folderPath/temp/raw/$metricName").listFiles().sortedBy { it.name }
        // Regenerate missing files between the temp and golden test, and regen golden tests if unavailable.
        generateDiff(goldenRawFiles, generatedRawFiles, "$folderPath/raw/$metricName")
        compareTwoFolders(goldenRawFiles, generatedRawFiles)

        // Compare CI data
        val goldenCIFiles = File("$folderPath/ci/$metricName").listFiles().sortedBy { it.name }
        val generatedCIFiles = File("$folderPath/temp/ci/$metricName").listFiles().sortedBy { it.name }
        // Regen
        generateDiff(goldenCIFiles, generatedCIFiles, "$folderPath/ci/$metricName")
        compareTwoFolders(goldenCIFiles, generatedCIFiles)
    }

    // Delete generated files
    if (deleteTempFiles) {
        File("$folderPath/temp").deleteRecursively()
    }
}

fun generateDiff(goldenFiles: List<File>, generatedFiles: List<File>, goldenFilesDir: String) {
    val diff = goldenFiles.toSet() - generatedFiles.toSet()
    if (diff.isEmpty()) {
        // No difference between the temp files and the generated files.
        return
    } else if (inCI) {
        // Fail the test
        error("File missing from golden test")
    } else {
        // Copy the difference into the golden test folder.
        diff.forEach { file ->
            file.copyTo(
                File("$goldenFilesDir/${file.name}").let {
                    it.parentFile.mkdirs()
                    it.createNewFile()
                    it
                },
                true,
            )
        }
        print("File missing from golden test")
    }
}

/** Regenerate missing files between the temp and golden test, and regen golden tests if unavailable. */
internal fun compareTwoFolders(goldenFiles: List<File>, generatedFiles: List<File>) {
    for ((goldenData, generated) in goldenFiles.zip(generatedFiles)) {
        //        goldenData.readLines().standardiseString() shouldBe generated.readLines().standardiseString()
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

/** Clean up EOL differences between OSs, and standardises the string to be comparable */
internal fun String.standardiseString(): String {
    return this.trim { it <= ' ' }.convertLineSeparators().trimTrailingWhitespacesAndAddNewlineAtEOF()
}

internal fun List<String>.standardiseString(): List<String> {
    return this.map { it.standardiseString() }
}

internal fun String.convertLineSeparators(separator: String = DEFAULT_SEPARATOR): String {
    return replace(Regex.fromLiteral("\r\n|\r|\n"), separator)
}

internal fun String.trimTrailingWhitespacesAndAddNewlineAtEOF(): String =
    this.trimTrailingWhitespaces().let { result -> if (result.endsWith("\n")) result else result + "\n" }

internal fun String.trimTrailingWhitespaces(): String = this.split('\n').joinToString(separator = "\n") { it.trimEnd() }
