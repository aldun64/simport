package components

import Dimensions
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign

private const val FIXED_COLUMN_WEIGHT = 1.5f
private const val VALUE_COLUMN_WEIGHT = 1f

data class TableRow(val cells: List<String>)

internal fun formatValue(value: Double?): String = if (value == null || value.isNaN()) "-" else "%.4f".format(value)

/** Generic table renderer with pre-computed column headers and rows. */
@Composable
fun MetricsResultsTable(columnHeaders: List<String>, rows: List<TableRow>, fixedColumnCount: Int = 2) {
    val columnWeights =
        List(columnHeaders.size) { i -> if (i < fixedColumnCount) FIXED_COLUMN_WEIGHT else VALUE_COLUMN_WEIGHT }
    val colorScheme = MaterialTheme.colorScheme

    Surface(
        modifier = Modifier.fillMaxWidth().padding(vertical = Dimensions.spacingXs),
        shape = RoundedCornerShape(Dimensions.cardCornerRadius),
        tonalElevation = Dimensions.tonalElevation,
        shadowElevation = Dimensions.shadowElevation,
    ) {
        Column {
            // Header row
            Row(
                Modifier.fillMaxWidth()
                    .background(colorScheme.surfaceContainerHighest)
                    .padding(vertical = Dimensions.spacingMd, horizontal = Dimensions.spacingSm)
            ) {
                columnHeaders.forEachIndexed { i, header ->
                    Text(
                        text = header,
                        modifier = Modifier.weight(columnWeights[i]),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = if (i >= fixedColumnCount) TextAlign.End else TextAlign.Start,
                    )
                }
            }
            HorizontalDivider()

            // Data rows
            rows.forEachIndexed { index, row ->
                val bg = if (index % 2 == 0) colorScheme.surface else colorScheme.surfaceContainerLow
                Row(
                    Modifier.fillMaxWidth()
                        .background(bg)
                        .padding(vertical = Dimensions.spacingSm, horizontal = Dimensions.spacingSm)
                ) {
                    row.cells.forEachIndexed { i, value ->
                        Text(
                            text = value,
                            modifier = Modifier.weight(columnWeights[i]),
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = if (i >= fixedColumnCount) TextAlign.End else TextAlign.Start,
                        )
                    }
                }
                if (index < rows.lastIndex) {
                    HorizontalDivider(color = colorScheme.outlineVariant)
                }
            }
        }
    }
}
