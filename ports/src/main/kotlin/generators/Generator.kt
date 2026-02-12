package com.group7.generators

import kotlin.time.Duration
import kotlin.time.DurationUnit
import kotlin.time.toDuration
import umontreal.ssj.randvar.ExponentialGen
import umontreal.ssj.rng.MRG32k3a

// A generator interface used only by Source nodes
sealed interface Generator<out T> : Iterator<Pair<T, Duration>> {
    val delayProvider: DelayProvider
}

class ConstantGenerator<T>(private val value: T, override val delayProvider: DelayProvider) : Generator<T> {

    override fun hasNext(): Boolean = true

    override fun next(): Pair<T, Duration> = value to delayProvider.nextDelay()
}

class AlternatingGenerator<T>(private val values: List<T>, override val delayProvider: DelayProvider) : Generator<T> {

    private var index: Int = 0

    override fun hasNext(): Boolean = values.isNotEmpty()

    override fun next(): Pair<T, Duration> {
        if (values.isEmpty()) throw NoSuchElementException("No values to alternate.")

        val value = values[index]
        index = (index + 1) % values.size
        return value to delayProvider.nextDelay()
    }
}

class SequenceGenerator<T>(sequence: Sequence<Pair<T, Duration>>) : Generator<T> {
    override val delayProvider: DelayProvider = NoDelayProvider()

    private val iterator = sequence.iterator()

    override fun hasNext(): Boolean = iterator.hasNext()

    override fun next(): Pair<T, Duration> = iterator.next()
}

sealed interface DelayProvider {
    fun nextDelay(): Duration

    fun distributionParameters(): Map<String, String>
}

class FixedDelayProvider(private val delay: Duration) : DelayProvider {
    override fun nextDelay(): Duration = delay

    override fun distributionParameters(): Map<String, String> {
        return mapOf("Delay" to delay.toString())
    }
}

class ExponentialDelayProvider(private val lambda: Double, private val unit: DurationUnit) : DelayProvider {
    override fun nextDelay(): Duration {
        val stream = MRG32k3a() // random number stream
        val expGen = ExponentialGen(stream, lambda) // exponential distribution
        return expGen.nextDouble().toDuration(unit)
    }

    override fun distributionParameters(): Map<String, String> {
        return mapOf("Lambda" to lambda.toString(), "Unit" to unit.toString())
    }
}

class NoDelayProvider : DelayProvider {
    override fun nextDelay(): Duration {
        throw IllegalStateException("Cannot call next delay")
    }

    override fun distributionParameters(): Map<String, String> {
        return mapOf()
    }
}

object Generators {
    fun <T> constant(obj: T, delayProvider: DelayProvider): Generator<T> = ConstantGenerator(obj, delayProvider)

    fun <T> alternating(vararg objs: T, delayProvider: DelayProvider): Generator<T> =
        AlternatingGenerator(objs.toList(), delayProvider)
}

object Delays {
    fun fixed(delay: Duration) = FixedDelayProvider(delay)

    fun exponential(lambda: Double, unit: DurationUnit) = ExponentialDelayProvider(lambda, unit)

    fun exponentialWithMean(mean: Duration) =
        ExponentialDelayProvider(1 / mean.toDouble(DurationUnit.SECONDS), DurationUnit.SECONDS)
}

fun <T> Generator<T>.asSequence(): Sequence<Pair<T, Duration>> = generateSequence { if (hasNext()) next() else null }

fun <T> Generator<T>.take(n: Int): Generator<T> = SequenceGenerator(sequence = asSequence().take(n))
