package icons

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap

@Composable
fun PumpIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxSize()) {
        val strokeWidth = size.minDimension * 0.10f
        val arrowSize = size.minDimension * 0.18f

        val centerY = size.height * 0.50f
        val topY = size.height * 0.25f
        val botY = size.height * 0.75f

        // Queue: 3 vertical bars of decreasing height on the left
        val barWidth = strokeWidth
        val bar1X = size.width * 0.12f
        val bar2X = size.width * 0.22f
        val bar3X = size.width * 0.32f

        drawLine(
            color = color,
            start = Offset(bar1X, topY),
            end = Offset(bar1X, botY),
            strokeWidth = barWidth,
            cap = StrokeCap.Square,
        )
        drawLine(
            color = color,
            start = Offset(bar2X, topY * 1.2f),
            end = Offset(bar2X, botY * 0.93f),
            strokeWidth = barWidth,
            cap = StrokeCap.Square,
        )
        drawLine(
            color = color,
            start = Offset(bar3X, topY * 1.4f),
            end = Offset(bar3X, botY * 0.87f),
            strokeWidth = barWidth,
            cap = StrokeCap.Square,
        )

        // Arrow line from after queue to arrowhead base
        val arrowStart = size.width * 0.42f
        val rightX = size.width * 0.92f
        val lineEnd = rightX - arrowSize

        drawLine(
            color = color,
            start = Offset(arrowStart, centerY),
            end = Offset(lineEnd, centerY),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Square,
        )

        // Arrowhead pointing right
        drawPath(
            Path().apply {
                moveTo(rightX, centerY)
                lineTo(rightX - arrowSize, centerY - arrowSize / 1.5f)
                lineTo(rightX - arrowSize, centerY + arrowSize / 1.5f)
                close()
            },
            color = color,
        )
    }
}
