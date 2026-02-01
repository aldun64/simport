package com.group7

import com.group7.dsl.*
import com.group7.generators.Delays
import com.group7.generators.Generators
import com.group7.generators.take
import com.group7.nodes.QueueNode
import com.group7.nodes.SinkNode
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.seconds

class NodeLogTest :
    FunSpec({
        test("Simple port - check queue average occupancy") {
            // Construct a simple toy port: source(every 5 seconds) -> queue -> service(every 15 seconds) -> sink
            val queueNode: QueueNode<TestVehicle>
            val sinkNode: SinkNode<TestVehicle>
            val simulator =
                Simulator(
                    EventLog.stdout(),
                    scenario =
                        buildScenario {
                            arrivals(
                                    "Arrival",
                                    generator = Generators.constant(TestVehicle, Delays.fixed(5.seconds)).take(5),
                                )
                                .thenQueue("Queue")
                                .saveNode { queueNode = it }
                                .thenService("Service", delayProvider = Delays.fixed(15.seconds))
                                .thenSink("Sink")
                                .let { sinkNode = it }
                        },
                )

            // Run simulation and collect metrics once completed
            while (!simulator.isFinished) {
                simulator.nextStep()
            }
            simulator.sampleLoggers()
            val queueNodeLogger = simulator.nodeLogs[queueNode]!!

            // Compare against computed solutions
            queueNodeLogger.occupancyLog shouldBe
                listOf(
                    10.seconds to 0,
                    5.seconds to 1,
                    10.seconds to 2,
                    10.seconds to 3,
                    15.seconds to 2,
                    15.seconds to 1,
                    15.seconds to 0,
                )
            queueNodeLogger.averageOccupancy() shouldBe 1.25
            sinkNode.reportMetrics().occupants shouldBe 5
        }
    })
