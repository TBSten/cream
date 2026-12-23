package me.tbsten.cream.ksp.testing.generator.util

import io.kotest.property.Arb
import io.kotest.property.arbitrary.map
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.generator.GeneratorValue

/** Maps both the representative values and the [Arb] of this generator, preserving labels. */
internal fun <T, R> Generator<T>.map(transform: (T) -> R): Generator<R> =
    object : Generator<R> {
        override fun representativeValues(): Sequence<GeneratorValue<R>> =
            this@map.representativeValues().map {
                GeneratorValue(
                    label = it.label,
                    value = transform(it.value),
                )
            }

        override fun arb(): Arb<R> = this@map.arb().map(transform)
    }
