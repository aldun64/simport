package com.group7.nodes

import com.group7.InputChannel
import com.group7.Node
import com.group7.OutputChannel
import com.group7.Simulator

class MatchNode<A, B, R>(
    label: String,
    private val sourceA: InputChannel<A>,
    private val sourceB: InputChannel<B>,
    private val destination: OutputChannel<R>,
    private val combiner: (A, B) -> R,
    private val requireFirst: Side = Side.NO_PREFERENCE,
) : Node(label, listOf(destination)) {

    /**
     * Represents which Side of the MatchNode needs to be populated before the other side, to prevent the "Stuck at
     * MatchNode" problem
     */
    enum class Side {
        InputA,
        InputB,
        NO_PREFERENCE,
    }

    private var valueA: Value<A>? = null
    private var valueB: Value<B>? = null

    init {
        sourceA.onReceive { onArriveA(it) }
        sourceB.onReceive { onArriveB(it) }

        destination.whenOpened {
            when (requireFirst) {
                Side.InputA -> {
                    if (valueA == null) {
                        sourceA.open()
                    } else {
                        sourceB.open()
                    }
                }
                Side.InputB -> {
                    if (valueB == null) {
                        sourceB.open()
                    } else {
                        sourceA.open()
                    }
                }
                Side.NO_PREFERENCE -> {
                    // Only reopen sourceA if we want something from it
                    if (valueA == null) {
                        sourceA.open()
                    }
                    // Only reopen sourceB if we want something from it
                    if (valueB == null) {
                        sourceB.open()
                    }
                }
            }
        }

        destination.whenClosed {
            sourceA.close()
            sourceB.close()
        }
    }

    context(_: Simulator)
    private fun onArriveA(a: A) {
        valueB?.let { b ->
            // Can emit immediately
            valueB = null
            sourceB.open()
            emit(a, b.value)

            // Close side A if side B is required first
            if (requireFirst == Side.InputB) {
                sourceA.close()
            }
            return
        }
        // Need to wait for B
        valueA = Value(a)

        // If we were designated as "required first", then open the other side's source
        if (requireFirst == Side.InputA) {
            sourceB.open()
        }
        sourceA.close()
    }

    context(_: Simulator)
    private fun onArriveB(b: B) {
        valueA?.let { a ->
            // Can emit immediately
            valueA = null
            sourceA.open()
            emit(a.value, b)

            // Close side B if side A is required first
            if (requireFirst == Side.InputA) {
                sourceB.close()
            }
            return
        }
        // Need to wait for A
        valueB = Value(b)

        // If we were designated as "required first", then open the other side's source
        if (requireFirst == Side.InputB) {
            sourceA.open()
        }
        sourceB.close()
    }

    context(_: Simulator)
    private fun emit(a: A, b: B) {
        destination.send(combiner(a, b))
    }

    private data class Value<T>(val value: T)
}
