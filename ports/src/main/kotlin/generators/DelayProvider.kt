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

interface DelayProvider {
    fun nextDelay(): Duration

    val displayProperty: DisplayProperty
}

class FixedDelayProvider(private val delay: Duration) : DelayProvider {
    override fun nextDelay(): Duration = delay

    override val displayProperty: DisplayProperty =
        GroupDisplayProperty(
            "Fixed Delay Provider Parameters",
            FieldDisplayProperty("Delay", delay.toStringWithBestUnit()),
        )
}

class ExponentialDelayProvider(lambda: Double, private val unit: DurationUnit) : DelayProvider {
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

class SequenceDelayProvider(seq: Sequence<Duration>) : DelayProvider {
    private val iterator = seq.iterator()

    override fun nextDelay(): Duration = iterator.next()

    override val displayProperty: DisplayProperty = TextDisplayProperty("Custom Sequence Delay Provider")
}

object Delays {
    fun fixed(delay: Duration): DelayProvider = FixedDelayProvider(delay)

    fun exponential(lambda: Double, unit: DurationUnit): DelayProvider = ExponentialDelayProvider(lambda, unit)

    fun exponentialWithMean(mean: Duration): DelayProvider = ExponentialDelayProvider(mean)

    fun sequential(sequence: Sequence<Duration>): DelayProvider = SequenceDelayProvider(sequence)
}
