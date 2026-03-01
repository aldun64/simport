package icons

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun CraneIcon(color: Color, modifier: Modifier = Modifier, stroke: Boolean = false) {
    Canvas(modifier.fillMaxSize()) {
        val strokeWidth = size.minDimension * 0.06f
        val style = Stroke(strokeWidth)

        // Left vertical support
        drawRect(
            color = color,
            topLeft = Offset(size.width * 0.15f, size.height * 0.25f),
            size = Size(size.width * 0.08f, size.height * 0.55f),
            style = style,
        )

        // Top horizontal beam
        drawRect(
            color = color,
            topLeft = Offset(size.width * 0.15f, size.height * 0.25f),
            size = Size(size.width * 0.65f, size.height * 0.08f),
            style = style,
        )

        // Cable line
        drawLine(
            color = color,
            start = Offset(size.width * 0.65f, size.height * 0.33f),
            end = Offset(size.width * 0.65f, size.height * 0.55f),
            strokeWidth = strokeWidth,
        )

        // Hanging container
        drawRect(
            color = color,
            topLeft = Offset(size.width * 0.55f, size.height * 0.55f),
            size = Size(size.width * 0.2f, size.height * 0.18f),
            style = style,
        )

        // Base
        drawRect(
            color = color,
            topLeft = Offset(size.width * 0.12f, size.height * 0.82f),
            size = Size(size.width * 0.22f, size.height * 0.08f),
            style = Stroke(strokeWidth)
        )
    }
}
