package com.group7.nodes

import com.group7.InputChannel
import com.group7.Node
import com.group7.OutputChannel
import com.group7.Simulator

class TokenGenericSplitNode<Object>(
    label: String,
    source: InputChannel<Object>,
    private val destinationObject: OutputChannel<Object>,
    private val destinationToken: OutputChannel<Unit>,
) : Node(label, listOf(destinationObject, destinationToken)) {

    init {
        source.onReceive { onArrive(it) }

        destinationObject.whenClosed { source.close() }
        // Token channel is never opened or closed

        destinationObject.whenOpened {
            if (destinationToken.isOpen()) {
                source.open()
            }
        }
    }

    context(_: Simulator)
    private fun onArrive(obj: Object) {
        destinationObject.send(obj)
        destinationToken.send(Unit)
    }
}
