import androidx.compose.runtime.Composable
import components.MetricsPanelState

@Composable
fun StaticVisualisation(metricsPanelState: MetricsPanelState, simulationName: String = "Simulation") {
    val latestTime = metricsPanelState.latestTimeSeen
    SimulationTabLayout(simulationName, metricsPanelState, getAnimatableTime = { latestTime })
}
