package com.group7.nodes

import com.group7.*

class TokenGenericMatchNode<Object>(
    label: String,
    private val sourceObjects: InputChannel<Object>,
    sourceTokens: InputChannel<Unit>,
    private val destination: OutputChannel<Object>,
    maxTokens: Int = 1,
) : Node(label, listOf(destination)) {

    private var valueObject: Value<Object>? = null
    private var tokens: Int = maxTokens

    init {
        sourceObjects.onReceive { onArriveObject(it) }
        sourceTokens.onReceive { onArriveToken() }

        destination.whenOpened {
            // Only reopen sourceA if we want something from it
            if (valueObject == null) {
                sourceObjects.open()
            }
            // Never close token back-edge
        }

        destination.whenClosed { sourceObjects.close() }
    }

    context(_: Simulator)
    private fun onArriveObject(a: Object) {
        if (this@TokenGenericMatchNode.tokens > 0) {
            // Can emit immediately
            this@TokenGenericMatchNode.tokens--
            emit(a)
            return
        }
        // Need to wait for B
        valueObject = Value(a)
        sourceObjects.close()
    }

    context(_: Simulator)
    private fun onArriveToken() {
        valueObject?.let { a ->
            // Can emit immediately
            valueObject = null
            sourceObjects.open()
            emit(a.value)
            return
        }
        // Need to wait for A
        this@TokenGenericMatchNode.tokens++
    }

    context(_: Simulator)
    private fun emit(a: Object) {
        destination.send(a)
    }

    override fun reportMetrics(): Metrics = Metrics(tokens)

    private data class Value<T>(val value: T)
}
