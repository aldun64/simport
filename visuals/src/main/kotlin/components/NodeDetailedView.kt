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
import com.group7.DisplayProperty
import com.group7.NodeGroup
import com.group7.display.*
import components.propertyViews.*
import org.eclipse.elk.graph.ElkNode

@Composable
fun NodeDetailedView(elkNode: ElkNode, node: NodeGroup?, onClose: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), tonalElevation = 4.dp) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                Text(text = elkNode.identifier ?: "Unnamed Node", style = MaterialTheme.typography.titleLarge)

                for (property in node?.properties() ?: listOf()) {
                    PropertyDisplay(property)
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
fun PropertyDisplay(property: DisplayProperty) {
    Column(modifier = Modifier.padding(bottom = 12.dp)) {
        when (property) {
            is DistributionProperty -> DistributionPropertyView(property)
            is GeneratorProperty<*> -> GeneratorPropertyView(property)
            is NumericProperty -> NumericPropertyView(property)
            is ForkPolicyProperty<*> -> ForkPolicyPropertyView(property)
            is QueuePolicyProperty<*> -> QueuePolicyPropertyView(property)
        }
    }
}
