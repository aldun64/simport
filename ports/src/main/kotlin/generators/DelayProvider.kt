package com.group7.generators

import com.group7.properties.HasDisplayName
import kotlin.time.Duration
import kotlin.time.DurationUnit
import kotlin.time.toDuration
import umontreal.ssj.randvar.ExponentialGen
import umontreal.ssj.rng.MRG32k3a

sealed interface DelayProvider : HasDisplayName {
    fun nextDelay(): Duration

    fun distributionParameters(): Map<String, String>
}

class FixedDelayProvider(private val delay: Duration) : DelayProvider {
    override fun nextDelay(): Duration = delay

    override fun distributionParameters(): Map<String, String> {
        return mapOf("Delay" to delay.toString())
    }

    override val displayName: String = "Fixed"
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

    override val displayName: String = "Exponential"
}

class SequenceDelayProvider(private val seq: Sequence<Duration>) : DelayProvider {
    private val it = seq.iterator()

    override fun nextDelay(): Duration {
        return it.next()
    }

    override fun distributionParameters(): Map<String, String> {
        return mapOf("Sequence" to seq.take(3).toString())
    }

    override val displayName: String = "Custom Sequence"
}

object Delays {
    fun fixed(delay: Duration) = FixedDelayProvider(delay)

    fun exponential(lambda: Double, unit: DurationUnit) = ExponentialDelayProvider(lambda, unit)

    fun exponentialWithMean(mean: Duration) =
        ExponentialDelayProvider(1 / mean.toDouble(DurationUnit.SECONDS), DurationUnit.SECONDS)

    fun sequential(sequence: Sequence<Duration>) = SequenceDelayProvider(sequence)
}
