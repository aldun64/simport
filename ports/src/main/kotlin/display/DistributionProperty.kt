package com.group7.display

import com.group7.DisplayProperty
import com.group7.generators.DelayProvider

data class DistributionProperty(val label: String, val delayProvider: DelayProvider) : DisplayProperty
