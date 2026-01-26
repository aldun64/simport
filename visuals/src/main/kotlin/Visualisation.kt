import androidx.compose.animation.core.snap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dk.kuiver.model.layout.LayoutConfig
import com.dk.kuiver.model.layout.LayoutDirection
import com.dk.kuiver.rememberKuiverViewerState
import com.dk.kuiver.renderer.KuiverViewer
import com.dk.kuiver.renderer.KuiverViewerConfig
import com.dk.kuiver.ui.EdgeContent
import com.group7.EventLog
import com.group7.Scenario
import com.group7.Simulator
import components.AutoSizedText
import components.DurationPicker
import components.PlaybackSpeedSlider
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlin.time.toJavaInstant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

private val formatter = DateTimeFormatter.ofPattern("HH:mm:ss.SSS yyyy-MM-dd").withZone(ZoneOffset.UTC)

@Composable
fun Visualisation(scenarioProvider: () -> Scenario) {
    var resetKey by remember { mutableIntStateOf(0) }
    // Kuiver is not happy with me :( - when reset happens nodes are not properly re-rendered. instead text is 0 for all
    // and no circle - just rectangles
    // something to do with the initial Kuiver setup in VisualisationModel then further resets in Graph() but unsure
    // what the issue is
    // Have tried both of these in and out of the resetKey scope
    val scenario = remember { scenarioProvider() }
    val model = remember { VisualisationModel(scenario) }

    key(resetKey) {
        val simulation = remember { SimulationModel(Simulator(EventLog.noop(), scenario)) }
        val scope = rememberCoroutineScope()

        LaunchedEffect(Unit) { simulation.run { model.refresh() } }

        VisualisationContent(simulation = simulation, model = model, scope = scope, onReset = { resetKey++ })
    }
}

@Composable
private fun VisualisationContent(
    simulation: SimulationModel,
    model: VisualisationModel,
    scope: CoroutineScope,
    onReset: () -> Unit,
) {

    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.weight(1f)) { Graph(model) }
        Row(
            horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(0.75f),
        ) {
            Button(onClick = onReset) { Text("Reset") }

            Button(
                onClick = { simulation.playPause() },
                modifier = Modifier.width(100.dp),
                enabled = !simulation.isStepping,
            ) {
                Text(if (simulation.isRunning) "Pause" else "Play")
            }

            if (simulation.isStepping) {
                Button(onClick = { scope.launch { simulation.stopStepping() } }) { Text("Cancel") }
            } else {
                Button(
                    onClick = {
                        scope.launch {
                            simulation.step(scope)
                            model.refresh()
                        }
                    },
                    enabled = simulation.stepDuration != null,
                ) {
                    Text("Step for:")
                }
            }

            DurationPicker(duration = simulation.stepDuration, onDurationChange = { simulation.stepDuration = it })

            PlaybackSpeedSlider(
                currentSpeed = simulation.playbackSpeed,
                onSpeedChange = { simulation.playbackSpeed = it },
                modifier = Modifier.weight(1f),
            )

            val time = formatter.format(simulation.currentTime.toJavaInstant())
            Text(
                time,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.width(250.dp),
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun Graph(model: VisualisationModel) {
    // Configure layout
    val layoutConfig = LayoutConfig.Hierarchical(direction = LayoutDirection.HORIZONTAL)
    // have tried adding a scope here incase the remembered scope was stopping the KuiverViewer from updating but I
    // don't think it is
    // so unsure what to do....
    key(model) {
        // Create viewer state
        val viewerState = rememberKuiverViewerState(initialKuiver = model.kuiver, layoutConfig = layoutConfig)

        // Render the graph
        KuiverViewer(
            config = KuiverViewerConfig(offsetAnimationSpec = snap(), scaleAnimationSpec = snap()),
            state = viewerState,
            nodeContent = { node ->
                // Customize node appearance
                Column(modifier = Modifier.background(Color.Blue).fillMaxSize().padding(3.dp)) {
                    AutoSizedText(
                        model.textForNode(node),
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                    )
                    model.metricsForNode(node).occupants?.let { occupants ->
                        Text(
                            occupants.toString(),
                            color = Color.Green,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                            fontSize = 14.sp,
                        )
                    }
                }
            },
            edgeContent = { edge, from, to ->
                // Customize edge appearance
                EdgeContent(from, to, color = if (model.isChannelOpen(edge)) Color.Black else Color.Red)
            },
        )
    }
}
