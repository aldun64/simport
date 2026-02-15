package components.propertyViews

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.group7.display.ForkPolicyProperty

@Composable
fun ForkPolicyPropertyView(property: ForkPolicyProperty<*>) {
    PropertySection("Policy", property.label) {
        Text(text = "Type: ${property.policy::class.simpleName}", style = MaterialTheme.typography.bodyMedium)
    }
}
