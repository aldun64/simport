package com.group7.generators

import com.group7.DisplayProperty
import kotlin.time.Duration

// A generator interface used only by Source nodes
interface Generator<out T> : Iterator<Pair<T, Duration>> {
    val displayProperty: DisplayProperty
}

class ConstantGenerator<T>(private val factory: () -> T, private val delayProvider: DelayProvider) : Generator<T> {
    override fun hasNext(): Boolean = true

    override fun next(): Pair<T, Duration> = factory() to delayProvider.nextDelay()

    override val displayProperty: DisplayProperty
        get() = delayProvider.displayProperty
}

class AlternatingGenerator<T>(private val factories: List<() -> T>, private val delayProvider: DelayProvider) :
    Generator<T> {

    private var index: Int = 0

    init {
        require(factories.isNotEmpty())
    }

    override fun hasNext(): Boolean = true

    override fun next(): Pair<T, Duration> {
        return (factories[index]() to delayProvider.nextDelay()).also { index = (index + 1) % factories.size }
    }

    override val displayProperty: DisplayProperty
        get() = delayProvider.displayProperty
}

class SequenceGenerator<T>(sequence: Sequence<T>, private val delayProvider: DelayProvider) : Generator<T> {
    private val iterator = sequence.iterator()

    override fun hasNext(): Boolean = iterator.hasNext()

    override fun next(): Pair<T, Duration> = Pair(iterator.next(), delayProvider.nextDelay())

    override val displayProperty: DisplayProperty
        get() = delayProvider.displayProperty
}

object Generators {
    fun <T> constant(factory: () -> T, delayProvider: DelayProvider): Generator<T> =
        ConstantGenerator(factory, delayProvider)

    fun <T> alternating(vararg factories: () -> T, delayProvider: DelayProvider): Generator<T> =
        AlternatingGenerator(factories.toList(), delayProvider)
}

fun <T> Generator<T>.asSequence(): Sequence<Pair<T, Duration>> = generateSequence { if (hasNext()) next() else null }

fun <T> Generator<T>.take(n: Int): Generator<T> {
    val (items, delays) = asSequence().take(n).unzip()
    return SequenceGenerator(items.asSequence(), SequenceDelayProvider(delays.asSequence()))
}
