package components.propertyViews

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.group7.display.DistributionProperty

@Composable
fun DistributionPropertyView(property: DistributionProperty) {
    PropertySection("Distribution", property.label) {
        Text(text = "Type: ${property.delayProvider.displayName}", style = MaterialTheme.typography.bodyMedium)

        Text(text = "Parameters:", style = MaterialTheme.typography.bodyMedium)
        ParameterList(property.delayProvider.distributionParameters())
    }
}
