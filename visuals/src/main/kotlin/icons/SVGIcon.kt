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

class SVGIcon(filePath: String) : NodeIcon {
    private val file = File(filePath)

    init {
        require(file.extension.equals("svg", ignoreCase = true)) { "File must end with '.svg': ${file.extension}" }
        require(file.exists()) { "File $filePath not found" }
    }

    override val content: @Composable (() -> Unit)
        get() = {
            val density = LocalDensity.current
            BoxWithConstraints {
                val painter = remember { file.inputStream().use { it.readAllBytes().decodeToSvgPainter(density) } }

                Image(
                    painter = painter,
                    contentDescription = file.path,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds,
                )
            }
        }
}
