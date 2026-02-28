import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.group7.Node
import com.group7.nodes.QueueNode
import com.group7.nodes.SinkNode
import icons.TriangleIcon
import kotlin.reflect.KClass

interface IconProvider {
    fun generateIcon(node: Node): NodeIcon?
}

data class NodeIcon(val content: @Composable () -> Unit)

class ByTypeIconProvider : IconProvider {
    private val typeToIcon = mutableMapOf<KClass<out Node>, NodeIcon>()

    fun <T : Node> register(type: KClass<T>, icon: NodeIcon): ByTypeIconProvider {
        typeToIcon[type] = icon
        return this
    }

    override fun generateIcon(node: Node): NodeIcon? {
        return typeToIcon[node::class]
    }
}

object IconProviders {
    fun testProvider(): IconProvider {
        val iconProvider = ByTypeIconProvider()
        iconProvider
            .register(QueueNode::class, NodeIcon { TriangleIcon(Color.Red) })
            .register(SinkNode::class, NodeIcon { TriangleIcon(Color.Blue) })

        return iconProvider
    }
}
