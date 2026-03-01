package icons

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color

@Composable
fun RoadIcon(color: Color, modifier: Modifier = Modifier, dividerColor: Color = Color.White) {
    Canvas(modifier.fillMaxSize()) {
        drawRect(color = color, topLeft = Offset(0f, size.height * 0.4f), size = Size(size.width, size.height * 0.3f))

        repeat(4) { i ->
            drawRect(
                color = dividerColor,
                topLeft = Offset(x = size.width * (0.1f + i * 0.2f), y = size.height * 0.53f),
                size = Size(width = size.width * 0.1f, height = size.height * 0.04f),
            )
        }
    }
}
