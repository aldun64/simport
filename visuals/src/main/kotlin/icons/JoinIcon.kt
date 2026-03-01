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
fun JoinIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxSize()) {
        val strokeWidth = size.minDimension * 0.10f
        val arrowSize = size.minDimension * 0.18f

        val leftX = size.width * 0.16f
        val joinX = size.width * 0.5f // where branches merge
        val rightX = size.width * 0.92f
        val lineEndX = rightX - arrowSize

        val topY = size.height * 0.33f
        val botY = size.height * 0.67f
        val midY = (topY + botY) / 2f

        // Vertical bar at left
        drawLine(
            color = color,
            start = Offset(leftX, topY + size.height * 0.05f),
            end = Offset(leftX, topY - size.height * 0.05f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Square,
        )
        drawLine(
            color = color,
            start = Offset(leftX, botY + size.height * 0.05f),
            end = Offset(leftX, botY - size.height * 0.05f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Square,
        )

        // Two horizontal branches (left → join)
        drawLine(
            color = color,
            start = Offset(leftX, topY),
            end = Offset(joinX, topY),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Square,
        )
        drawLine(
            color = color,
            start = Offset(leftX, botY),
            end = Offset(joinX, botY),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Square,
        )

        // Vertical spine at join point (top → bottom)
        drawLine(
            color = color,
            start = Offset(joinX, topY),
            end = Offset(joinX, botY),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Square,
        )

        // Outgoing line (join → arrowhead base)
        drawLine(
            color = color,
            start = Offset(joinX, midY),
            end = Offset(lineEndX, midY),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Square,
        )

        // Arrowhead
        val path =
            Path().apply {
                moveTo(rightX, midY)
                lineTo(rightX - arrowSize, midY - arrowSize / 1.5f)
                lineTo(rightX - arrowSize, midY + arrowSize / 1.5f)
                close()
            }
        drawPath(path, color = color)
    }
}
