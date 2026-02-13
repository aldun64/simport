package components

import DefaultColorPalette
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.group7.NodeGroup
import com.group7.properties.Container
import com.group7.properties.HasDelayProvider
import com.group7.properties.HasGenerator
import org.eclipse.elk.graph.ElkNode

@Composable
fun NodeDetailedView(elkNode: ElkNode, node: NodeGroup?, onClose: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), tonalElevation = 4.dp) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                Text(text = elkNode.identifier ?: "Unnamed Node", style = MaterialTheme.typography.titleLarge)

                if (node is Container) {
                    DetailSection("Container Properties:") { Text("Occupancy: ${node.occupants}") }
                }

                if (node is HasDelayProvider) {
                    DetailSection("Delay Generation:") {
                        Text("Delay distribution: ${node.getDelayProvider.displayName}")

                        for ((k, v) in node.getDelayProvider.distributionParameters()) {
                            Text("$k: $v")
                        }
                    }
                }

                if (node is HasGenerator) {
                    DetailSection("Object Generation:") { Text("Generator type: ${node.getGenerator.displayName}") }
                }
            }

            Box(
                modifier =
                    Modifier.align(Alignment.TopEnd)
                        .size(24.dp)
                        .background(DefaultColorPalette.primaries._6)
                        .clickable { onClose() }
            )
        }
    }
}

@Composable
fun DetailSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.padding(bottom = 16.dp)) {
        Text(text = title, style = MaterialTheme.typography.titleSmall)

        Spacer(modifier = Modifier.height(4.dp))

        content()
    }
}
