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
fun ForkIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxSize()) {
        val strokeWidth = size.minDimension * 0.10f
        val arrowSize = size.minDimension * 0.18f

        val leftX = size.width * 0.16f
        val elbowX = size.width * 0.5f
        val rightX = size.width * 0.92f
        val lineEndX = rightX - arrowSize

        val topY = size.height * 0.33f
        val botY = size.height * 0.67f
        val midY = (topY + botY) / 2f

        // Vertical bar at left
        drawLine(
            color = color,
            start = Offset(leftX, size.height * 0.55f),
            end = Offset(leftX, size.height * 0.45f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Square,
        )

        // Incoming line (left → elbow)
        drawLine(
            color = color,
            start = Offset(leftX, midY),
            end = Offset(elbowX, midY),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Square,
        )

        // Vertical spine at elbow (top → bottom)
        drawLine(
            color = color,
            start = Offset(elbowX, topY),
            end = Offset(elbowX, botY),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Square,
        )

        // Two horizontal branches
        drawLine(
            color = color,
            start = Offset(elbowX, topY),
            end = Offset(lineEndX, topY),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Square,
        )
        drawLine(
            color = color,
            start = Offset(elbowX, botY),
            end = Offset(lineEndX, botY),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Square,
        )

        // Arrowheads
        fun drawArrowHead(tipX: Float, tipY: Float) {
            val path =
                Path().apply {
                    moveTo(tipX, tipY)
                    lineTo(tipX - arrowSize, tipY - arrowSize / 1.5f)
                    lineTo(tipX - arrowSize, tipY + arrowSize / 1.5f)
                    close()
                }
            drawPath(path, color = color)
        }

        drawArrowHead(rightX, topY)
        drawArrowHead(rightX, botY)
    }
}
