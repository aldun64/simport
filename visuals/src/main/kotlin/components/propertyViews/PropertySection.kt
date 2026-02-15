package components.propertyViews

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PropertySection(category: String, label: String, content: @Composable () -> Unit) {
    Text(text = "$category ($label)", style = MaterialTheme.typography.titleSmall)
    Spacer(Modifier.height(2.dp))

    content()
}
