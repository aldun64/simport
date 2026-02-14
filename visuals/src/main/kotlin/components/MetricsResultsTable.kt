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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import utils.GLOBAL_NODE_LABEL
import utils.assignNodeNames

private val fixedColumns = listOf("Metric", "Node")
private const val FIXED_COLUMN_WEIGHT = 1.5f
private const val VALUE_COLUMN_WEIGHT = 1f

private data class MetricRow(val metricName: String, val nodeName: String, val values: List<String>)

private fun formatValue(value: Double?): String = if (value == null || value.isNaN()) "-" else "%.4f".format(value)

@Composable
fun MetricsResultsTable(metricsPanelState: MetricsPanelState) {
    val (columnHeaders, rows) =
        remember(metricsPanelState, metricsPanelState.latestTimeSeen) {
            val nodeNames = assignNodeNames(metricsPanelState.scenario)
            val allGroups = metricsPanelState.metricGroups.values.flatten()

            // Derive column headers from the first group's resultColumns (all groups share the same structure)
            val valueColumns = allGroups.firstOrNull()?.resultColumns()?.map { it.first } ?: emptyList()
            val rows =
                allGroups.map { group ->
                    val nodeName = group.associatedNode?.let { nodeNames[it] } ?: GLOBAL_NODE_LABEL
                    val values =
                        group.resultColumns().map { (_, metric) ->
                            formatValue(metric?.let { metricsPanelState.getLatestValue(it) })
                        }
                    MetricRow(metricName = group.name, nodeName = nodeName, values = values)
                }

            (fixedColumns + valueColumns) to rows
        }

    val columnWeights =
        List(columnHeaders.size) { i -> if (i < fixedColumns.size) FIXED_COLUMN_WEIGHT else VALUE_COLUMN_WEIGHT }
    val colorScheme = MaterialTheme.colorScheme

    Surface(
        modifier = Modifier.fillMaxWidth().padding(Dimensions.spacingLg),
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
                        textAlign = if (i >= fixedColumns.size) TextAlign.End else TextAlign.Start,
                    )
                }
            }
            HorizontalDivider()

            // Data rows
            rows.forEachIndexed { index, row ->
                val bg = if (index % 2 == 0) colorScheme.surface else colorScheme.surfaceContainerLow
                val allValues = listOf(row.metricName, row.nodeName) + row.values
                Row(
                    Modifier.fillMaxWidth()
                        .background(bg)
                        .padding(vertical = Dimensions.spacingSm, horizontal = Dimensions.spacingSm)
                ) {
                    allValues.forEachIndexed { i, value ->
                        Text(
                            text = value,
                            modifier = Modifier.weight(columnWeights[i]),
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = if (i >= fixedColumns.size) TextAlign.End else TextAlign.Start,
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
