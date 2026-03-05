package com.group7

import androidx.compose.runtime.Composable
import com.group7.components.MetricsPanelState

@Composable
fun StaticVisualisation(
    metricsPanelState: MetricsPanelState,
    simulationName: String = "Simulation",
    iconProvider: IconProvider?,
) {
    SimulationTabLayout(
        simulationName,
        metricsPanelState,
        iconProvider = iconProvider,
        getAnimatableTime = { metricsPanelState.latestTimeDisplayed },
    )
}
