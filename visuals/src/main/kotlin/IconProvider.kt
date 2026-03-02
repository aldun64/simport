import com.group7.Node
import com.group7.nodes.QueueNode
import com.group7.nodes.forks.PullForkNode
import com.group7.nodes.forks.PushForkNode
import com.group7.nodes.joins.PullJoinNode
import com.group7.nodes.joins.PushJoinNode
import icons.PathIcon
import kotlin.reflect.KClass

interface IconProvider {
    fun generateIcon(node: Node): NodeIcon?
}

class ByTypeIconProvider : IconProvider {
    private val typeToIcon = mutableMapOf<KClass<out Node>, NodeIcon>()

    fun <T : Node> register(type: KClass<T>, icon: NodeIcon): ByTypeIconProvider {
        check(type !in typeToIcon)
        typeToIcon[type] = icon
        return this
    }

    override fun generateIcon(node: Node): NodeIcon? {
        return typeToIcon[node::class]
    }
}

object IconProviders {
    // example of using the ByTypeIconProvider
    fun testProvider(): IconProvider {
        val iconProvider = ByTypeIconProvider()
        iconProvider.register(QueueNode::class, PathIcon("./src/main/resources/icons/queueIcon.svg"))
        iconProvider.register(PullForkNode::class, PathIcon("./src/main/resources/icons/forkIcon.svg"))
        iconProvider.register(PushForkNode::class, PathIcon("./src/main/resources/icons/forkIcon.svg"))
        iconProvider.register(PullJoinNode::class, PathIcon("./src/main/resources/icons/joinIcon.svg"))
        iconProvider.register(PushJoinNode::class, PathIcon("./src/main/resources/icons/joinIcon.svg"))
        return iconProvider
    }
}
