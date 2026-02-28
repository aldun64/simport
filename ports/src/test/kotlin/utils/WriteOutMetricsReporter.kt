package com.group7.utils

import com.group7.MetricReporter
import com.group7.Scenario
import com.group7.metrics.ContinuousMetric
import com.group7.metrics.InstantaneousMetric
import com.group7.metrics.Metric
import java.io.File
import kotlin.time.Instant

class WriteOutMetricsReporter(val scenario: Scenario, val folderPath: String) : MetricReporter {
    // Link metric
    private val metricGroups: Map<String, List<Metric>> =
        scenario.metrics
            .groupBy { "${it.name}/${it.associatedNode?.label}" }
            .mapValues { it.value.flatMap { it.allMetrics }.toList() }
    private val metricFiles: Map<String, File> =
        metricGroups.mapValues { (name: String, _) ->
            val file = File(folderPath, "$name.txt")
            println("File ${file.absolutePath}")
            if (!file.exists()) {
                println("   File ${file.name} does not exist. Creating one now")
                file.parentFile.mkdirs()
                file.createNewFile()
            } else {
                println("   Clearing previous data stored on file ${file.name}")
                file.writeText("")
            }
            file
        }

    init {
        println("Tracking ${metricGroups.values.flatten().size} metrics")

        // Link to .onFire for instantaneous metrics
        metricGroups.asSequence().forEach { (name: String, metrics: List<Metric>) ->
            metrics.forEach {
                if (it is InstantaneousMetric) {
                    it.onFire { timestamp, value ->
                        if (!value.isNaN()) {
                            metricFiles.getValue(name).appendText("$timestamp -> $value\n")
                        }
                    }
                }
            }
        }
    }

    override fun report(currentTime: Instant) {
        // Update continuous metrics and write out
        metricGroups.asSequence().forEach { (name: String, metrics: List<Metric>) ->
            metrics.forEach { metric ->
                if (metric is ContinuousMetric) {
                    val value = metric.report(currentTime)
                    if (!value.isNaN()) {
                        metricFiles.getValue(name).appendText("$currentTime -> $value\n")
                    }
                }
            }
        }
    }
}
