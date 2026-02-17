package com.group7.display

import com.group7.DisplayProperty
import com.group7.policies.fork.ForkPolicy
import com.group7.policies.queue.QueuePolicy

sealed interface PolicyProperty : DisplayProperty

data class ForkPolicyProperty<T>(val label: String, val policy: ForkPolicy<T>) : PolicyProperty

data class QueuePolicyProperty<T>(val label: String, val policy: QueuePolicy<T>) : PolicyProperty
