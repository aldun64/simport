import com.group7.Node
import com.group7.nodes.*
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
    fun defaultProvider(): IconProvider {
        val iconProvider = ByTypeIconProvider()
        iconProvider.register(QueueNode::class, PathIcon("./src/main/resources/icons/queueIcon.svg"))
        iconProvider.register(PullForkNode::class, PathIcon("./src/main/resources/icons/forkIcon.svg"))
        iconProvider.register(PushForkNode::class, PathIcon("./src/main/resources/icons/forkIcon.svg"))
        iconProvider.register(PullJoinNode::class, PathIcon("./src/main/resources/icons/joinIcon.svg"))
        iconProvider.register(PushJoinNode::class, PathIcon("./src/main/resources/icons/joinIcon.svg"))
        iconProvider.register(MatchNode::class, PathIcon("./src/main/resources/icons/matchIcon.svg"))
        iconProvider.register(SplitNode::class, PathIcon("./src/main/resources/icons/splitIcon.svg"))
        iconProvider.register(PumpNode::class, PathIcon("./src/main/resources/icons/pumpIcon.svg"))
        iconProvider.register(ArrivalNode::class, PathIcon("./src/main/resources/icons/arrivalIcon.svg"))
        iconProvider.register(SinkNode::class, PathIcon("./src/main/resources/icons/sinkIcon.svg"))
        iconProvider.register(ServiceNode::class, PathIcon("./src/main/resources/icons/serviceIcon.svg"))

        return iconProvider
    }
}
