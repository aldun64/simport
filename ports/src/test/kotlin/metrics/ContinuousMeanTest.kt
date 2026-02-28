package com.group7.metrics

import com.group7.dsl.trackAll
import com.group7.dsl.withMetrics
import com.group7.utils.compareGoldenData
import com.group7.utils.testPort
import io.kotest.core.spec.style.FunSpec

/** This test will check continuous mean via. occupancy */
class ContinuousMeanTest :
    FunSpec({
        //        test("Generate golden data") {
        //            val scenario = testPort().withMetrics { trackAll(Occupancy) }
        //
        //            generateGoldenData(scenario)
        //        }

        test("Test against golden data") {
            val scenario = testPort().withMetrics { trackAll(Occupancy) }
            compareGoldenData(scenario, metricName = "Occupancy")
        }
    }) {}
