package com.group7.utils

import com.group7.dsl.NodeBuilder
import com.group7.dsl.ScenarioBuilderScope
import com.group7.dsl.thenTokenGenericMatch
import com.group7.dsl.thenTokenGenericSplit
import com.group7.newChannel
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract

context(_: ScenarioBuilderScope)
fun <InputT, OutputT> NodeBuilder<InputT>.thenSubnetwork(
    networkName: String? = null,
    capacity: Int,
    inner: (NodeBuilder<InputT>) -> NodeBuilder<OutputT>,
): NodeBuilder<OutputT> {
    contract { callsInPlace(inner, InvocationKind.EXACTLY_ONCE) }

    val namePrefix = networkName?.let { "$it " } ?: ""

    val (tokensOut, tokensIn) = newChannel<Unit>()

    return this.thenTokenGenericMatch("${namePrefix}Token Match", tokensIn, capacity)
        .let(inner)
        .thenTokenGenericSplit("${namePrefix}Token Split", tokensOut)
}
