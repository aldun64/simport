package components.propertyViews

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.group7.display.GeneratorProperty

@Composable
fun GeneratorPropertyView(property: GeneratorProperty<*>) {
    PropertySection("Generator", property.label) {
        Text(text = "Type: ${property.generator.displayName}", style = MaterialTheme.typography.bodyMedium)
    }
}
