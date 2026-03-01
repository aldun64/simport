import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.group7.Node
import com.group7.nodes.*
import com.group7.nodes.forks.PullForkNode
import com.group7.nodes.forks.PushForkNode
import com.group7.nodes.joins.PullJoinNode
import com.group7.nodes.joins.PushJoinNode
import icons.*
import kotlin.reflect.KClass

interface IconProvider {
    fun generateIcon(node: Node): NodeIcon?
}

data class NodeIcon(val content: @Composable () -> Unit)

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
        iconProvider
            .register(QueueNode::class, NodeIcon { QueueIcon(Color.Gray) })
            .register(SinkNode::class, NodeIcon { SinkIcon(Color.Gray) })
            .register(ArrivalNode::class, NodeIcon { ArrivalIcon(Color.Gray) })
            .register(DelayNode::class, NodeIcon { RoadIcon(Color.Gray) })
            .register(ServiceNode::class, NodeIcon { CraneIcon(Color.Gray) })
            .register(PullForkNode::class, NodeIcon { ForkIcon(Color.Gray) })
            .register(PushForkNode::class, NodeIcon { ForkIcon(Color.Gray) })
            .register(PullJoinNode::class, NodeIcon { JoinIcon(Color.Gray) })
            .register(PushJoinNode::class, NodeIcon { JoinIcon(Color.Gray) })
            .register(MatchNode::class, NodeIcon { MergeIcon(Color.Gray) })
            .register(SplitNode::class, NodeIcon { SplitIcon(Color.Gray) })
            .register(PumpNode::class, NodeIcon { PumpIcon(Color.Gray) })

        return iconProvider
    }
}
