package icons

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap

@Composable
fun QueueIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxSize()) {
        val strokeWidth = size.minDimension * 0.10f
        val leftX = size.width * 0.12f
        val rightX = size.width * 0.88f
        val botY = size.height * 0.85f

        // 4 horizontal bars stacked from the bottom up
        repeat(4) { i ->
            val y = botY - i * strokeWidth
            val decrease = i * size.width * 0.05f
            drawLine(
                color = color,
                start = Offset(leftX + decrease, y),
                end = Offset(rightX - decrease, y),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Square,
            )
        }
    }
}
