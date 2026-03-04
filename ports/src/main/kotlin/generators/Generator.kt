package com.group7.generators

import com.group7.DisplayProperty
import kotlin.time.Duration

/**
 * Generator that produces entities with inter-arrival delays. Generates a sequence of entities along with the delay
 * until the next entity arrival. Used by source nodes to introduce arrivals into the simulation.
 *
 * @param T the type of entities generated
 */
interface Generator<out T> : Iterator<Pair<T, Duration>> {
    /** Display properties of this generator for visualization. */
    val displayProperty: DisplayProperty
}

/**
 * Generator that produces entities with constant inter-arrival delays.
 *
 * @param T the type of entities generated
 * @param factory a function that creates new entities
 * @param delayProvider provides the constant delay between arrivals
 */
class ConstantGenerator<T>(private val factory: () -> T, private val delayProvider: DelayProvider) : Generator<T> {
    override fun hasNext(): Boolean = true

    override fun next(): Pair<T, Duration> = factory() to delayProvider.nextDelay()

    override val displayProperty: DisplayProperty
        get() = delayProvider.displayProperty
}

/**
 * Generator that cycles through multiple entity factories, producing entities in alternating order.
 *
 * @param T the type of entities generated
 * @param factories a list of functions that create entities of different types or varieties
 * @param delayProvider provides delays between arrivals
 */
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

/**
 * Generator that produces entities from a predefined sequence with delays provided by a delay provider.
 *
 * @param T the type of entities generated
 * @param sequence the sequence of entities to generate
 * @param delayProvider provides delays between arrivals
 */
class SequenceGenerator<T>(sequence: Sequence<T>, private val delayProvider: DelayProvider) : Generator<T> {
    private val iterator = sequence.iterator()

    override fun hasNext(): Boolean = iterator.hasNext()

    override fun next(): Pair<T, Duration> = Pair(iterator.next(), delayProvider.nextDelay())

    override val displayProperty: DisplayProperty
        get() = delayProvider.displayProperty
}

/** Factory object for creating different types of generators. */
object Generators {
    /**
     * Creates a generator that produces entities of a single type with constant inter-arrival delays.
     *
     * @param T the type of entities to generate
     * @param factory a function that creates entities
     * @param delayProvider provides the delay between arrivals
     * @return a constant generator
     */
    fun <T> constant(factory: () -> T, delayProvider: DelayProvider): Generator<T> =
        ConstantGenerator(factory, delayProvider)

    /**
     * Creates a generator that cycles through multiple entity factories, alternating between them.
     *
     * @param T the type of entities to generate
     * @param factories functions that create different entity types or varieties
     * @param delayProvider provides delays between arrivals
     * @return an alternating generator
     */
    fun <T> alternating(vararg factories: () -> T, delayProvider: DelayProvider): Generator<T> =
        AlternatingGenerator(factories.toList(), delayProvider)
}

/**
 * Converts a generator into a sequence of entity-delay pairs.
 *
 * @param T the type of entities
 * @return a sequence of pairs containing entities and their inter-arrival delays
 */
fun <T> Generator<T>.asSequence(): Sequence<Pair<T, Duration>> = generateSequence { if (hasNext()) next() else null }

/**
 * Creates a new generator that produces at most n entities from this generator.
 *
 * @param T the type of entities
 * @param n the maximum number of entities to produce
 * @return a generator limited to n entities
 */
fun <T> Generator<T>.take(n: Int): Generator<T> {
    val (items, delays) = asSequence().take(n).unzip()
    return SequenceGenerator(items.asSequence(), SequenceDelayProvider(delays.asSequence()))
}
