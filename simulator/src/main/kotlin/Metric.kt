package com.group7

interface Metric<in TrackedT, out ResultT> {
    context(_: Simulator)
    fun onChange(newValue: TrackedT)

    context(_: Simulator)
    fun finalize()

    context(_: Simulator)
    fun report(): ResultT

}