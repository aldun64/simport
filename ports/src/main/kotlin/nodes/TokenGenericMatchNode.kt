package com.group7.nodes

import com.group7.InputChannel
import com.group7.Node
import com.group7.OutputChannel
import com.group7.Simulator

class TokenGenericMatchNode<Object>(
    label: String,
    private val sourceObjects: InputChannel<Object>,
    private val sourceTokens: InputChannel<Unit>,
    private val destination: OutputChannel<Object>,
) : Node(label, listOf(destination)) {

    private var valueObject: Value<Object>? = null
    private var tokens: Int = 0

    init {
        sourceObjects.onReceive { onArriveObject(it) }
        sourceTokens.onReceive { onArriveToken(it) }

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
        (tokens > 0).let { b ->
            // Can emit immediately
            tokens--
            emit(a)
            return
        }
        // Need to wait for B
        valueObject = Value(a)
        sourceObjects.close()
    }

    context(_: Simulator)
    private fun onArriveToken(b: Unit) {
        valueObject?.let { a ->
            // Can emit immediately
            valueObject = null
            sourceObjects.open()
            emit(a.value)
            return
        }
        // Need to wait for A
        tokens++
    }

    context(_: Simulator)
    private fun emit(a: Object) {
        destination.send(a)
    }

    private data class Value<T>(val value: T)
}
