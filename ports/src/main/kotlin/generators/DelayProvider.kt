package com.group7.generators

import com.group7.DisplayProperty
import com.group7.FieldDisplayProperty
import com.group7.GroupDisplayProperty
import com.group7.TextDisplayProperty
import com.group7.utils.toStringWithBestUnit
import kotlin.time.Duration
import kotlin.time.DurationUnit
import kotlin.time.toDuration
import umontreal.ssj.randvar.ExponentialGen
import umontreal.ssj.rng.MRG32k3a

/**
 * Provider of inter-arrival delays for entity generation. Each call to [nextDelay] produces the delay until the next
 * entity arrives, enabling various arrival patterns in the simulation.
 *
 * Unlike [Generator], which is an [Iterator] and can be checked with [Iterator.hasNext] before requesting the next
 * element, delay providers are assumed to always be able to provide a delay. Implementations must ensure they can
 * always return a valid [Duration] from [nextDelay].
 */
interface DelayProvider {
    /**
     * Returns the delay until the next entity arrives.
     *
     * @return the inter-arrival delay
     */
    fun nextDelay(): Duration

    /** Display properties of this delay provider for visualization. */
    val displayProperty: DisplayProperty
}

/**
 * Delay provider that returns the same constant delay for every inter-arrival interval.
 *
 * @param delay the constant inter-arrival delay
 */
class FixedDelayProvider(private val delay: Duration) : DelayProvider {
    override fun nextDelay(): Duration = delay

    override val displayProperty: DisplayProperty =
        GroupDisplayProperty(
            "Fixed Delay Provider Parameters",
            FieldDisplayProperty("Delay", delay.toStringWithBestUnit()),
        )
}

/**
 * Delay provider that generates inter-arrival delays from an exponential distribution, typically used to model random
 * arrivals in queueing systems.
 *
 * @param lambda the rate parameter of the exponential distribution (arrivals per unit time)
 * @param unit the time unit for the lambda rate parameter
 */
class ExponentialDelayProvider(lambda: Double, private val unit: DurationUnit) : DelayProvider {
    /**
     * Alternate constructor accepting a mean inter-arrival delay.
     *
     * @param mean the mean inter-arrival delay
     */
    constructor(mean: Duration) : this(1.0 / mean.toDouble(DurationUnit.SECONDS), DurationUnit.SECONDS)

    private val stream = MRG32k3a() // random number stream
    private val expGen = ExponentialGen(stream, lambda) // exponential distribution

    override fun nextDelay(): Duration {
        return expGen.nextDouble().toDuration(unit)
    }

    override val displayProperty: DisplayProperty =
        GroupDisplayProperty(
            "Exponential Delay Provider",
            FieldDisplayProperty("Mean", (1 / lambda).toDuration(unit).toStringWithBestUnit()),
        )
}

/**
 * Delay provider that produces inter-arrival delays from a predefined sequence. Useful for custom or test scenarios
 * with specific arrival patterns.
 *
 * **Warning:** If the provided sequence is not infinite, [nextDelay] will throw [NoSuchElementException] once the
 * sequence is exhausted.
 *
 * @param seq the sequence of inter-arrival delays to produce
 */
class SequenceDelayProvider(seq: Sequence<Duration>) : DelayProvider {
    private val iterator = seq.iterator()

    override fun nextDelay(): Duration = iterator.next()

    override val displayProperty: DisplayProperty = TextDisplayProperty("Custom Sequence Delay Provider")
}

/** Factory object for creating different types of delay providers. */
object Delays {
    /**
     * Creates a delay provider with a constant inter-arrival delay.
     *
     * @param delay the constant delay between arrivals
     * @return a fixed delay provider
     */
    fun fixed(delay: Duration): DelayProvider = FixedDelayProvider(delay)

    /**
     * Creates a delay provider with exponentially distributed inter-arrival delays.
     *
     * @param lambda the rate parameter (arrivals per unit time)
     * @param unit the time unit for the lambda rate
     * @return an exponential delay provider
     */
    fun exponential(lambda: Double, unit: DurationUnit): DelayProvider = ExponentialDelayProvider(lambda, unit)

    /**
     * Creates a delay provider with exponentially distributed inter-arrival delays, specified by mean.
     *
     * @param mean the mean inter-arrival delay
     * @return an exponential delay provider
     */
    fun exponentialWithMean(mean: Duration): DelayProvider = ExponentialDelayProvider(mean)

    /**
     * Creates a delay provider that produces delays from a custom sequence.
     *
     * @param sequence the sequence of inter-arrival delays
     * @return a sequence delay provider
     */
    fun sequential(sequence: Sequence<Duration>): DelayProvider = SequenceDelayProvider(sequence)
}
