package icons

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun ArrivalIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxSize()) {
        val style = Stroke(width = size.minDimension * 0.08f)

        // Outer boundary box
        drawRect(color = color, style = style)

        // Arrow shaft
        drawRect(
            color = color,
            topLeft = Offset(x = size.width * 0.2f, y = size.height * 0.45f),
            size = Size(width = size.width * 0.4f, height = size.height * 0.1f),
        )

        // Arrow head
        val arrowHead =
            Path().apply {
                moveTo(size.width * 0.6f, size.height * 0.35f)
                lineTo(size.width * 0.85f, size.height * 0.5f)
                lineTo(size.width * 0.6f, size.height * 0.65f)
                close()
            }

        drawPath(arrowHead, color = color, style = Fill)
    }
}
