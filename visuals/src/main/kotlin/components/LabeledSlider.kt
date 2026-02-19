package components

import Dimensions
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun LabeledSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    minLabel: String,
    maxLabel: String,
    valueLabel: String,
    modifier: Modifier = Modifier,
    steps: Int = 0,
) {
    Row(modifier = modifier.padding(Dimensions.spacingLg), verticalAlignment = Alignment.CenterVertically) {
        Text(text = valueLabel, style = MaterialTheme.typography.bodyMedium)
        Text(
            text = minLabel,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(start = Dimensions.spacingSm),
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            modifier = Modifier.weight(1f).padding(horizontal = Dimensions.spacingSm),
        )
        Text(text = maxLabel, style = MaterialTheme.typography.bodySmall)
    }
}
