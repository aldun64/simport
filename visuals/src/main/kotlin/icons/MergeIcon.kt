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
fun MergeIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxSize()) {
        val strokeWidth = size.minDimension * 0.10f
        val arrowSize = size.minDimension * 0.18f
        val radius = size.minDimension * 0.12f

        val centerX = size.width * 0.50f
        val centerY = size.height * 0.50f
        val topY = size.height * 0.12f
        val botY = size.height * 0.88f

        val topTip = centerY - radius
        val topBase = topTip - arrowSize
        val botTip = centerY + radius
        val botBase = botTip + arrowSize

        // Lines from canvas edge to arrowhead base
        drawLine(
            color = color,
            start = Offset(centerX, topY),
            end = Offset(centerX, topBase),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Square,
        )
        drawLine(
            color = color,
            start = Offset(centerX, botY),
            end = Offset(centerX, botBase),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Square,
        )

        // Circle
        drawCircle(color = color, radius = radius, center = Offset(centerX, centerY))

        // Top arrowhead pointing down into circle
        drawPath(
            Path().apply {
                moveTo(centerX, topTip)
                lineTo(centerX - arrowSize / 1.5f, topBase)
                lineTo(centerX + arrowSize / 1.5f, topBase)
                close()
            },
            color = color,
        )

        // Bottom arrowhead pointing up into circle
        drawPath(
            Path().apply {
                moveTo(centerX, botTip)
                lineTo(centerX - arrowSize / 1.5f, botBase)
                lineTo(centerX + arrowSize / 1.5f, botBase)
                close()
            },
            color = color,
        )
    }
}
