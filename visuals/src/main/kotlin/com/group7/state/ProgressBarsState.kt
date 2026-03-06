package com.group7.state

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateSetOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.runtime.snapshots.SnapshotStateSet
import com.group7.NodeGroup
import com.group7.Scenario
import com.group7.Simulator
import com.group7.properties.HasProgressBars
import java.util.PriorityQueue
import kotlin.time.Instant

/**
 * Tracks active progress bars for delay-queue events across all node groups.
 *
 * Progress bars are created on the simulation thread via [HasProgressBars.onCreateProgressBar] callbacks and buffered.
 * On each [update] call the buffer is flushed into Compose snapshot state and expired bars are removed, all within a
 * single [Snapshot.withMutableSnapshot] to batch the writes.
 */
class ProgressBarsState(val scenario: Scenario) {
    var latestTimeSeen by mutableStateOf(Instant.DISTANT_PAST)
        private set

    /** Per-nodegroup delay queue events that are still ongoing */
    private val bufferProgressBars: Map<NodeGroup, PriorityQueue<ProgressBar>> =
        scenario.allNodeGroups.associateWith { node ->
            val progressBars = PriorityQueue<ProgressBar>(compareBy { it.endTime })
            if (node is HasProgressBars) {
                node.onCreateProgressBar { label, delay ->
                    progressBars.add(
                        ProgressBar(
                            label,
                            contextOf<Simulator>().currentTime,
                            contextOf<Simulator>().currentTime + delay,
                        )
                    )
                    while (
                        progressBars.peek() != null && progressBars.peek().endTime < contextOf<Simulator>().currentTime
                    ) {
                        progressBars.poll()
                    }
                }
            }
            progressBars
        }

    private val activeProgressBars: Map<NodeGroup, SnapshotStateSet<ProgressBar>> =
        scenario.allNodeGroups.associateWith { mutableStateSetOf() }

    fun getProgressBars(nodeGroup: NodeGroup) = activeProgressBars.getValue(nodeGroup)

    fun update(currentTime: Instant) {
        latestTimeSeen = currentTime
        Snapshot.withMutableSnapshot {
            /* Update progress bars with latest values */
            for ((node, progressBars) in bufferProgressBars) {
                activeProgressBars[node]?.addAll(progressBars)
                progressBars.clear()
            }
            for ((_, events) in activeProgressBars) {
                events.removeIf { it.endTime < latestTimeSeen }
            }
        }
    }
}
