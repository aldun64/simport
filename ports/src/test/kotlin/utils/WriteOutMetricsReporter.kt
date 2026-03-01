package com.group7.utils

import com.group7.MetricReporter
import com.group7.Scenario
import com.group7.metrics.ContinuousMetric
import com.group7.metrics.InstantaneousMetric
import com.group7.metrics.Metric
import com.group7.metrics.MetricGroup
import java.io.File
import kotlin.time.Instant

/**
 * A metrics reporter implementation that writes out the metrics information into a text file
 *
 * The output file structure looks like: $folderPath/Metric/Node label name.txt, such as golden_data/Occupancy/ASC 0.txt
 */
class WriteOutMetricsReporter(
    val scenario: Scenario,
    val folderPath: String,
    private val fileCreationVerbose: Boolean = false,
) : MetricReporter {
    // Map from metric name to metric group, i.e., Occupancy -> list of node groups with occupancy tracked
    private val metricGroups: Map<String, List<MetricGroup>> =
        scenario.metrics.groupBy { "${it.name}/${it.associatedNode?.label ?: "Global"}" }
    private val metrics: Map<String, List<Metric>> =
        metricGroups.mapValues { it.value.flatMap { it.allMetrics }.toList() }

    /** Maps metric name to pair (raw metric file, CI record file) */
    private val metricFiles: Map<String, Pair<File, File>> =
        metrics.mapValues { (name: String, _) ->
            val rawFile = File(folderPath, "raw/$name.txt")
            createOrClearFile(rawFile)

            val ciFile = File(folderPath, "ci/$name.txt")
            createOrClearFile(ciFile)

            rawFile to ciFile
        }

    init {
        println("Tracking ${metrics.values.flatten().size} metrics")

        // Link to .onFire for instantaneous metrics
        metrics.asSequence().forEach { (name: String, metrics: List<Metric>) ->
            metrics.forEach {
                if (it is InstantaneousMetric) {
                    it.onFire { timestamp, value ->
                        if (!value.isNaN()) {
                            metricFiles.getValue(name).first.appendText("$timestamp -> $value\n")
                        }
                    }
                }
            }
        }
    }

    override fun report(currentTime: Instant) {
        // Update continuous metrics and write out
        metrics.asSequence().forEach { (name: String, metrics: List<Metric>) ->
            metrics.forEach { metric ->
                if (metric is ContinuousMetric) {
                    val value = metric.report(currentTime)
                    if (!value.isNaN()) {
                        metricFiles.getValue(name).first.appendText("$currentTime -> $value\n")
                    }
                }
            }
        }

        // For continuous data, averages and CI information are available, which will be printed instead by this
        // function.
        metricGroups.forEach { (name: String, metricGroups: List<MetricGroup>) ->
            metricGroups.forEach { metricGroup ->
                val moment = metricGroup.moments
                if (moment != null) {
                    metricFiles
                        .getValue(name)
                        .second
                        .appendText(
                            "$currentTime\n" +
                                "    mean -> ${(moment.mean as ContinuousMetric).report(currentTime)}\n" +
                                "    lowerCI -> ${(moment.lowerCi as ContinuousMetric?)?.report(currentTime)}\n" +
                                "    upperCI -> ${(moment.upperCi as ContinuousMetric?)?.report(currentTime)}\n" +
                                "    variance -> ${(moment.variance as ContinuousMetric?)?.report(currentTime)}\n"
                        )
                }
            }
        }
    }

    private fun createOrClearFile(fileName: File) {
        if (!fileName.exists()) {
            if (fileCreationVerbose) {
                println("   File ${fileName.name} does not exist. Creating one now")
            }
            fileName.parentFile.mkdirs()
            fileName.createNewFile()
        } else {
            if (fileCreationVerbose) {
                println("   Clearing previous data stored on file ${fileName.name}")
            }
            fileName.writeText("")
        }
    }
}
