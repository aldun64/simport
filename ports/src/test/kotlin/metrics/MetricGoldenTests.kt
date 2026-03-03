package com.group7.metrics

import com.group7.dsl.trackAll
import com.group7.dsl.trackGlobal
import com.group7.dsl.withMetrics
import com.group7.utils.*
import io.kotest.core.spec.style.FunSpec

private const val SEED = 8086L

class MetricGoldenTests :
    FunSpec({
        context("Test against golden data for port") {
            RandomContext.withSeed(SEED) {
                val scenario =
                    deterministicTestPort().withMetrics {
                        trackAll(Occupancy)
                        trackAll(InterDepartureTime)
                        trackAll(ResponseTime)
                        trackGlobal(Occupancy)
                        trackGlobal(InterDepartureTime)
                        trackGlobal(ResponseTime)
                    }
                compareGoldenData(scenario, "MetricGoldenTests")
            }
        }

        context("Test for convergence against golden data") {
            RandomContext.withSeed(SEED) {
                /*
                Against a port with some value known to converge, the metrics and statistics classes should understand that
                this data should converge to within a known value range
                 */
                val scenario = convergingPort()
                val metricReporter = WriteOutMetricsReporter(scenario)
                runSimulation(scenario, metricReporter = metricReporter)

                // Last mean of residence time of service, in minutes
                val lastMean =
                    metricReporter
                        .results()
                        .asSequence()
                        .first { (mg, _) -> mg.name == "Residence Time (s)" && mg.associatedNode?.label == "Service" }
                        .value
                        .split("\t")
                        .takeLast(4)
                        .first()
                        .split("\n")[0]
                        .split(' ')
                        .last()
                        .toFloat() / 60.0

                if (lastMean !in 4.75..5.25) {
                    error("Mean should be in range 4.75 to 5.25 (actual value should be close to 5)")
                }
            }
        }
    })
