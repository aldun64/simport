package com.group7.properties

import com.group7.generators.DelayProvider
import com.group7.generators.Generator

interface HasDisplayName {
    val displayName: String
}

interface HasDelayProvider {
    val getDelayProvider: DelayProvider
}

interface HasGenerator : HasDelayProvider {
    val getGenerator: Generator<*>
}

interface Container {
    val occupants: Int
}

interface BoundedContainer : Container {
    val capacity: Int

    val isFull
        get() = occupants >= capacity
}
