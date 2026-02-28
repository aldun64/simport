package icons

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill

@Composable
fun TriangleIcon(color: Color) {
    Canvas(Modifier.fillMaxSize()) {
        val path =
            Path().apply {
                // Start at top center
                moveTo(x = size.width / 2f, y = 0f)
                // Draw to bottom right
                lineTo(x = size.width, y = size.height)
                // Draw to bottom left
                lineTo(x = 0f, y = size.height)
                // Close the path back to the top
                close()
            }

        drawPath(
            path = path,
            color = color,
            style = Fill, // Use Stroke(width = 2f) for an outline
        )
    }
}
