package me.tbsten.cream.ksp.testing.generator.util

import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.generator.GeneratorValue

/** One value of each of two axes, picked together. Destructure it into names that say what the axes are. */
internal data class Combination<A, B>(
    val valueA: A,
    val valueB: B,
)

/**
 * Combines [a] and [b] into a [Combination] generator of the full cartesian product (every left × every
 * right). [label] merges the two labels (see [joinLabels]). For three or more axes, or to build a value
 * from the axes right away, use [combine].
 */
internal fun <A, B> cartesian(
    a: Generator<A>,
    b: Generator<B>,
    label: (String?, String?) -> String?,
): Generator<Combination<A, B>> =
    Generator.combine(
        a = a,
        b = b,
        label = label,
        transform = ::Combination,
    )

/**
 * Combines two generators into one via [transform] (full cartesian product: every left × every right).
 * Merge labels via [label].
 */
internal fun <A, B, R> Generator.Companion.combine(
    a: Generator<A>,
    b: Generator<B>,
    label: (String?, String?) -> String?,
    transform: (A, B) -> R,
): Generator<R> =
    object : Generator<R> {
        override fun representativeValues(): Sequence<GeneratorValue<R>> =
            sequence {
                val rights = b.representativeValues().toList()
                a.representativeValues().forEach { left ->
                    rights.forEach { right ->
                        yield(
                            left.combineWith(
                                other = right,
                                label = label,
                                transform = transform,
                            ),
                        )
                    }
                }
            }

        override fun arb(): Arb<R> =
            arbitrary { rng ->
                transform(
                    a.arb().sample(rng).value,
                    b.arb().sample(rng).value,
                )
            }
    }

// The versions below fold one axis at a time: the first axes are combined into a function that still
// waits for the last value, and the last axis is then applied to it. Labels are folded pairwise the same way.

/** Combines three generators into one via [transform] (full cartesian product). Merge labels via [label]. */
internal fun <A, B, C, R> Generator.Companion.combine(
    a: Generator<A>,
    b: Generator<B>,
    c: Generator<C>,
    label: (String?, String?) -> String?,
    transform: (A, B, C) -> R,
): Generator<R> =
    combine(
        a =
            combine(
                a = a,
                b = b,
                label = label,
            ) { valueA, valueB ->
                { valueC: C ->
                    transform(
                        valueA,
                        valueB,
                        valueC,
                    )
                }
            },
        b = c,
        label = label,
    ) { applyLast, valueC -> applyLast(valueC) }

/** Combines four generators into one via [transform] (full cartesian product). Merge labels via [label]. */
internal fun <A, B, C, D, R> Generator.Companion.combine(
    a: Generator<A>,
    b: Generator<B>,
    c: Generator<C>,
    d: Generator<D>,
    label: (String?, String?) -> String?,
    transform: (A, B, C, D) -> R,
): Generator<R> =
    combine(
        a =
            combine(
                a = a,
                b = b,
                c = c,
                label = label,
            ) { valueA, valueB, valueC ->
                { valueD: D ->
                    transform(
                        valueA,
                        valueB,
                        valueC,
                        valueD,
                    )
                }
            },
        b = d,
        label = label,
    ) { applyLast, valueD -> applyLast(valueD) }

/** Combines five generators into one via [transform] (full cartesian product). Merge labels via [label]. */
internal fun <A, B, C, D, E, R> Generator.Companion.combine(
    a: Generator<A>,
    b: Generator<B>,
    c: Generator<C>,
    d: Generator<D>,
    e: Generator<E>,
    label: (String?, String?) -> String?,
    transform: (A, B, C, D, E) -> R,
): Generator<R> =
    combine(
        a =
            combine(
                a = a,
                b = b,
                c = c,
                d = d,
                label = label,
            ) { valueA, valueB, valueC, valueD ->
                { valueE: E ->
                    transform(
                        valueA,
                        valueB,
                        valueC,
                        valueD,
                        valueE,
                    )
                }
            },
        b = e,
        label = label,
    ) { applyLast, valueE -> applyLast(valueE) }

/** Combines six generators into one via [transform] (full cartesian product). Merge labels via [label]. */
internal fun <A, B, C, D, E, F, R> Generator.Companion.combine(
    a: Generator<A>,
    b: Generator<B>,
    c: Generator<C>,
    d: Generator<D>,
    e: Generator<E>,
    f: Generator<F>,
    label: (String?, String?) -> String?,
    transform: (A, B, C, D, E, F) -> R,
): Generator<R> =
    combine(
        a =
            combine(
                a = a,
                b = b,
                c = c,
                d = d,
                e = e,
                label = label,
            ) { valueA, valueB, valueC, valueD, valueE ->
                { valueF: F ->
                    transform(
                        valueA,
                        valueB,
                        valueC,
                        valueD,
                        valueE,
                        valueF,
                    )
                }
            },
        b = f,
        label = label,
    ) { applyLast, valueF -> applyLast(valueF) }

/**
 * Vary-one-at-a-time pair: baseline (first rep of each) + each axis varied once — **not** the full
 * cartesian product (see [cartesian]). Opt-in for axes whose product would explode. Merge labels via [label].
 */
internal fun <A, B> varyingOnePair(
    a: Generator<A>,
    b: Generator<B>,
    label: (String?, String?) -> String?,
): Generator<Combination<A, B>> =
    object : Generator<Combination<A, B>> {
        override fun representativeValues(): Sequence<GeneratorValue<Combination<A, B>>> =
            sequence {
                val lefts = a.representativeValues().toList()
                val rights = b.representativeValues().toList()
                val baselineLeft = lefts.firstOrNull() ?: return@sequence
                val baselineRight = rights.firstOrNull() ?: return@sequence
                yield(
                    baselineLeft.combineWith(
                        other = baselineRight,
                        label = label,
                        transform = ::Combination,
                    ),
                )
                lefts.drop(1).forEach { left ->
                    yield(
                        left.combineWith(
                            other = baselineRight,
                            label = label,
                            transform = ::Combination,
                        ),
                    )
                }
                rights.drop(1).forEach { right ->
                    yield(
                        baselineLeft.combineWith(
                            other = right,
                            label = label,
                            transform = ::Combination,
                        ),
                    )
                }
            }

        override fun arb(): Arb<Combination<A, B>> =
            arbitrary { rng ->
                Combination(
                    valueA = a.arb().sample(rng).value,
                    valueB = b.arb().sample(rng).value,
                )
            }
    }

private fun <A, B, R> GeneratorValue<A>.combineWith(
    other: GeneratorValue<B>,
    label: (String?, String?) -> String?,
    transform: (A, B) -> R,
): GeneratorValue<R> =
    GeneratorValue(
        label =
            label(
                this.label,
                other.label,
            ),
        value =
            transform(
                value,
                other.value,
            ),
    )
