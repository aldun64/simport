package com.group7.metrics

import com.group7.dsl.trackAll
import com.group7.dsl.withMetrics
import com.group7.utils.compareGoldenData
import com.group7.utils.deterministicTestPort
import io.kotest.core.spec.style.FunSpec

/** This test will check continuous mean via. occupancy */
class OccupancyMetricTest :
    FunSpec({
        //        test("Generate golden data for deterministic port") {
        //            val scenario = deterministicTestPort().withMetrics { trackAll(Occupancy) }
        //
        //            generateGoldenData(scenario, "src/test/kotlin/metrics/golden_data/deterministic")
        //        }

        test("Test against golden data for deterministic port") {
            val scenario = deterministicTestPort().withMetrics { trackAll(Occupancy) }
            compareGoldenData(
                scenario,
                metricName = "Occupancy",
                folderPath = "src/test/kotlin/metrics/golden_data/deterministic",
            )
        }
    }) {}
