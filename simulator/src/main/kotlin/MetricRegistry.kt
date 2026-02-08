package com.group7

import com.group7.metrics.TimeWeightedAverage
import com.group7.properties.Container
import kotlin.reflect.KProperty1

/** A key that uniquely identifies a signal on an owner object */
data class SignalKey<O, TrackedT>(
    val owner: O,
    val property: KProperty1<O, TrackedT>, // reference to the field
)

class MetricRegistry {
    private val registry = mutableMapOf<SignalKey<*, *>, MutableList<Metric<*, *>>>()

    fun <O, TrackedT, ResultT> register(
        owner: O,
        property: KProperty1<O, TrackedT>,
        metric: Metric<TrackedT, ResultT>,
    ) {
        val key = SignalKey(owner, property)
        registry.getOrPut(key) { mutableListOf() }.add(metric)
    }

    context(_: Simulator)
    @Suppress("UNCHECKED_CAST")
    fun <O, TrackedT> notifyChange(owner: O, property: KProperty1<O, TrackedT>, newValue: TrackedT) {
        val key = SignalKey(owner, property)
        registry[key]?.forEach { (it as Metric<TrackedT, *>).onChange(newValue) }
    }

    context(_: Simulator)
    fun dumpMetrics(): String {
        return registry.entries.joinToString(separator = "\n") { (key, metrics) ->
            "Key: $key | Metrics: ${metrics.joinToString() { it.report().toString() }}"
        }
    }

    context(_: Simulator)
    fun finalizeAll() {
        registry.values.flatten().forEach { it.finalize() }
    }

    context(sim: Simulator)
    fun registerNodes(nodes: Set<Node>) {
        //should eventually take a MetricConfig and do logic on which metrics to track
        //don't know how that will look or how to design that yet
        for (node in nodes) {
            if (node is Container) {
                val container: Container = node
                register<Container, Int, Double>(
                    container,
                    Container::occupants,
                    TimeWeightedAverage(node.occupants, sim.currentTime),
                )
            }
        }
    }
}
