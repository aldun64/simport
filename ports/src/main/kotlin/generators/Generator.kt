package com.group7.generators

import com.group7.properties.HasDisplayName
import kotlin.time.Duration

// A generator interface used only by Source nodes
sealed interface Generator<out T> : Iterator<Pair<T, Duration>>, HasDisplayName {
    val delayProvider: DelayProvider
}

class ConstantGenerator<T>(private val factory: () -> T, override val delayProvider: DelayProvider) : Generator<T> {

    override fun hasNext(): Boolean = true

    override fun next(): Pair<T, Duration> = factory() to delayProvider.nextDelay()

    override val displayName: String = "Constant"
}

class AlternatingGenerator<T>(private val factories: List<() -> T>, override val delayProvider: DelayProvider) :
    Generator<T> {

    private var index: Int = 0

    init {
        require(factories.isNotEmpty())
    }

    override fun hasNext(): Boolean = true

    override fun next(): Pair<T, Duration> {
        return (factories[index]() to delayProvider.nextDelay()).also { index = (index + 1) % factories.size }
    }

    override val displayName: String = "Alternating"
}

class SequenceGenerator<T>(sequence: Sequence<Pair<T, Duration>>) : Generator<T> {
    private val items = sequence.unzip()

    override val delayProvider: DelayProvider = SequenceDelayProvider(items.second.asSequence())

    private val iterator = items.first.iterator()

    override fun hasNext(): Boolean = iterator.hasNext()

    override fun next(): Pair<T, Duration> = Pair(iterator.next(), delayProvider.nextDelay())

    override val displayName: String = "Custom Sequence"
}

object Generators {
    fun <T> constant(factory: () -> T, delayProvider: DelayProvider): Generator<T> =
        ConstantGenerator(factory, delayProvider)

    fun <T> alternating(vararg objs: () -> T, delayProvider: DelayProvider): Generator<T> =
        AlternatingGenerator(objs.toList(), delayProvider)
}

fun <T> Generator<T>.asSequence(): Sequence<Pair<T, Duration>> = generateSequence { if (hasNext()) next() else null }

fun <T> Generator<T>.take(n: Int): Generator<T> = SequenceGenerator(sequence = asSequence().take(n))
