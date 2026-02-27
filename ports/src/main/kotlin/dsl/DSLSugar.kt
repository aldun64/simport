package com.group7.dsl

import com.group7.channels.ChannelType
import com.group7.compound.BoundedSubnetwork
import com.group7.policies.queue.FIFOQueuePolicy
import com.group7.policies.queue.QueuePolicy
import com.group7.utils.thenSubnetwork

fun <T, InputChannelT : ChannelType<InputChannelT>> NodeBuilder<T, InputChannelT>.thenBoundedQueue(
    label: String,
    capacity: Int,
    policy: QueuePolicy<T> = FIFOQueuePolicy(),
): RegularNodeBuilder<BoundedSubnetwork<T, InputChannelT, ChannelType.Pull>, T, ChannelType.Pull> =
    this.thenSubnetwork(label, capacity) { it.thenQueue("Bounded queue", policy) }
