package components.propertyViews

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.group7.display.NumericProperty

@Composable
fun NumericPropertyView(property: NumericProperty) {
    PropertySection("Numeric", property.label) {
        Text(text = "Value: ${property.value}", style = MaterialTheme.typography.bodyMedium)
    }
}
