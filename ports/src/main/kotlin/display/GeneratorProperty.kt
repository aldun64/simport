package com.group7.display

import com.group7.DisplayProperty
import com.group7.generators.Generator

data class GeneratorProperty<T>(val label: String, val generator: Generator<T>) : DisplayProperty
