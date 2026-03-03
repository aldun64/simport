package com.group7.performance

import com.group7.EventLog
import com.group7.Simulator
import com.group7.generatePort
import com.group7.utils.WriteOutMetricsReporter
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.doubles.shouldBeAtLeast
import kotlin.time.DurationUnit
import kotlin.time.Instant
import kotlin.time.measureTime

private class CountingLogger : EventLog {
    var count = 0

    override fun log(time: Instant, message: () -> String) {
        count++
    }
}

class Port1Tests :
    FunSpec({
        test("Port 1 reaches a million events per second") {
            val countingLogger = CountingLogger()
            val duration = measureTime {
                // Code you want to measure
                val numTrucks = 10_000
                val scenario = generatePort(numTrucks = numTrucks).first

                val simulator = Simulator(countingLogger, scenario, WriteOutMetricsReporter(scenario))
                while (!simulator.isFinished) {
                    simulator.nextStep()
                }
            }
            val eventsPerSecond = countingLogger.count.toDouble() / duration.toDouble(DurationUnit.SECONDS)
            eventsPerSecond shouldBeAtLeast 1_000_000.0
            print("\nActual events per second = ${eventsPerSecond.toInt()}\n\n")
        }
    })
