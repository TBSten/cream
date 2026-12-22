package me.tbsten.cream.ksp.testing.generator.util

import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.generator.GeneratorValue

/**
 * Combines a list of generators into a `Generator<List>` of the full cartesian product of their reps.
 * Merge the per-element labels via [label] (see [joinLabels]).
 */
internal fun <T> List<Generator<T>>.combineToList(label: (List<String?>) -> String?): Generator<List<T>> =
    combineRepresentatives { perGenerator -> cartesianProduct(perGenerator).map { it.toListValue(label) } }

/** Vary-one-at-a-time list version of [combineToList] (opt-in). Merge labels via [label]. */
internal fun <T> List<Generator<T>>.combineToListVaryingOne(label: (List<String?>) -> String?): Generator<List<T>> =
    combineRepresentatives { perGenerator -> varyingOne(perGenerator).map { it.toListValue(label) } }

/**
 * Builds a list generator whose representatives are what [combine] makes from the representatives of
 * each generator. An empty receiver yields one unlabelled empty list; a generator without any
 * representative leaves nothing to combine, so the result has none either.
 */
private fun <T> List<Generator<T>>.combineRepresentatives(combine: (List<List<GeneratorValue<T>>>) -> Sequence<GeneratorValue<List<T>>>): Generator<List<T>> {
    val generators = this
    return object : Generator<List<T>> {
        override fun representativeValues(): Sequence<GeneratorValue<List<T>>> {
            if (generators.isEmpty()) return sequenceOf(GeneratorValue(value = emptyList()))

            val perGenerator = generators.map { it.representativeValues().toList() }
            if (perGenerator.any { it.isEmpty() }) return emptySequence()
            return combine(perGenerator)
        }

        override fun arb(): Arb<List<T>> = arbitrary { rng -> generators.map { it.arb().sample(rng).value } }
    }
}

private fun <T> List<GeneratorValue<T>>.toListValue(label: (List<String?>) -> String?): GeneratorValue<List<T>> =
    GeneratorValue(
        label = label(map { it.label }),
        value = map { it.value },
    )

private fun <T> cartesianProduct(lists: List<List<T>>): Sequence<List<T>> {
    val head = lists.firstOrNull() ?: return sequenceOf(emptyList())
    return head.asSequence().flatMap { element ->
        cartesianProduct(lists.drop(1)).map { tail -> listOf(element) + tail }
    }
}

/** The first element of every list, then that baseline with one position at a time replaced by each other element. */
private fun <T> varyingOne(lists: List<List<T>>): Sequence<List<T>> =
    sequence {
        val baseline = lists.map { it.first() }
        yield(baseline)
        lists.forEachIndexed { index, elements ->
            elements.drop(1).forEach { element ->
                yield(baseline.toMutableList().also { it[index] = element })
            }
        }
    }
