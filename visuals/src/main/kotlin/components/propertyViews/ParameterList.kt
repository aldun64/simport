package components.propertyViews

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun ParameterList(parameters: Map<String, String>) {
    Column(modifier = Modifier.padding(start = 12.dp, top = 4.dp)) {
        parameters.forEach { (key, value) ->
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(text = "$key:", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.width(120.dp))

                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(2.dp))
        }
    }
}
