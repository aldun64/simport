package com.group7.properties

import com.group7.Simulator

interface Container<out T> {
    val occupants: Int

    fun onEnter(
        callback:
            context(Simulator)
            (T) -> Unit
    )

    fun onLeave(
        callback:
            context(Simulator)
            (T) -> Unit
    )

    fun supportsResidenceTime(): Boolean = true
}

interface CapacityBound<out T> : Container<T> {
    val utilisation: Double
}

interface BoundedContainer<out T> : CapacityBound<T> {
    val capacity: Int

    val isFull
        get() = occupants >= capacity
}
