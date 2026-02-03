import com.group7.Metrics
import com.group7.Node
import com.group7.Sampler
import kotlin.time.Duration
import kotlin.time.Instant

/** Samples the metric when called, and adds to internal log to be visualised. */
class MetricSampler(val nodes: Set<Node>, override val sampleInterval: Duration) : Sampler {
    private var _samplesOverTime: MutableList<Pair<Instant, Map<Node, Metrics>>> = mutableListOf()
    val samplesOverTime: List<Pair<Instant, Map<Node, Metrics>>>
        get() = _samplesOverTime

    override fun sample(currentTime: Instant) {
        _samplesOverTime.add(currentTime to nodes.associateWith { node -> node.reportMetrics() })
    }
}
