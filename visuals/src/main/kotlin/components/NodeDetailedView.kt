package components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.group7.NodeGroup
import com.group7.generators.*
import com.group7.properties.Container
import com.group7.properties.HasDelayProvider
import com.group7.properties.HasGenerator
import org.eclipse.elk.graph.ElkNode

@Composable
fun NodeDetailedView(elkNode: ElkNode, node: NodeGroup?) {
    Surface(modifier = Modifier.fillMaxSize().padding(16.dp), tonalElevation = 4.dp) {
        Column {
            Text(text = elkNode.identifier ?: "Unnamed Node", style = MaterialTheme.typography.titleLarge)

            if (node is Container) {
                Text("Container Properties:", style = MaterialTheme.typography.titleSmall)

                Text("Occupancy: ${node.occupants}")
                Text("\n")
            }

            if (node is HasDelayProvider) {
                Text("Delay Generation:", style = MaterialTheme.typography.titleSmall)

                Text("Delay distribution: ${displayDistribution(node.getDelayProvider)}")
                for ((k, v) in node.getDelayProvider.distributionParameters()) {
                    Text("$k: $v")
                }
                Text("\n")
            }

            if (node is HasGenerator) {
                Text("Object Generation:", style = MaterialTheme.typography.titleSmall)

                Text("Generator type: ${displayGeneratorType(node.getGenerator)}")
                Text("\n")
            }
        }
    }
}

fun displayDistribution(delayProvider: DelayProvider): String {
    return when (delayProvider) {
        is ExponentialDelayProvider -> "Exponential"
        is FixedDelayProvider -> "Fixed"
        is NoDelayProvider -> "Custom"
    }
}

fun displayGeneratorType(generator: Generator<*>): String {
    return when (generator) {
        is ConstantGenerator<*> -> "Constant"
        is AlternatingGenerator<*> -> "Alternating"
        is SequenceGenerator<*> -> "Sequence"
    }
}
