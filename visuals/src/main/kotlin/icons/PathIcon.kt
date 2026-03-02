package icons

import NodeIcon
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import java.io.File
import org.jetbrains.compose.resources.decodeToSvgPainter

class PathIcon(private val filePath: String) : NodeIcon {
    override val content: @Composable (() -> Unit)
        get() = {
            val density = LocalDensity.current
            BoxWithConstraints {
                val painter =
                    remember(filePath, density) {
                        val file = File(filePath)
                        if (file.exists()) {
                            file.inputStream().use { it.readAllBytes().decodeToSvgPainter(density) }
                        } else throw IllegalStateException("File $filePath not found")
                    }

                Image(
                    painter = painter,
                    contentDescription = filePath,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds,
                )
            }
        }
}
