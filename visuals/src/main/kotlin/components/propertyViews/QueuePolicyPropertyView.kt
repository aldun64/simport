package components.propertyViews

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.group7.display.QueuePolicyProperty

@Composable
fun QueuePolicyPropertyView(property: QueuePolicyProperty<*>) {
    PropertySection("Policy", property.label) {
        Spacer(Modifier.height(2.dp))

        Text(text = "Type: ${property.policy::class.simpleName}", style = MaterialTheme.typography.bodyMedium)

        Text(text = "Occupancy: ${property.policy.reportOccupancy()}", style = MaterialTheme.typography.bodyMedium)
    }
}
