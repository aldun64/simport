package com.group7.metrics

import com.group7.dsl.trackAll
import com.group7.dsl.trackGlobal
import com.group7.dsl.withMetrics
import com.group7.utils.compareGoldenData
import com.group7.utils.deterministicTestPort
import io.kotest.core.spec.style.FunSpec

class MetricGoldenTests :
    FunSpec({
        //        test("Generate golden data for deterministic port") {
        //            val scenario =
        //                deterministicTestPort().withMetrics {
        //                    trackAll(Occupancy)
        //                    trackAll(InterDepartureTime)
        //                    trackAll(ResponseTime)
        //                    trackGlobal(Occupancy)
        //                    trackGlobal(InterDepartureTime)
        //                    trackGlobal(ResponseTime)
        //                }
        //
        //            generateGoldenData(scenario, "src/test/kotlin/metrics/golden_data/deterministic")
        //        }

        test("Test against golden data for deterministic port") {
            val scenario =
                deterministicTestPort().withMetrics {
                    trackAll(Occupancy)
                    trackAll(InterDepartureTime)
                    trackAll(ResponseTime)
                    trackGlobal(Occupancy)
                    trackGlobal(InterDepartureTime)
                    trackGlobal(ResponseTime)
                }
            compareGoldenData(
                scenario,
                metricNames = listOf("Occupancy"),
                folderPath = "src/test/kotlin/metrics/golden_data/deterministic",
            )
        }
    }) {}
