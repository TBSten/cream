package me.tbsten.cream.ksp.util

/**
 * `true` when this sequence yields at least [count] elements. Stops reading as soon as it knows,
 * so an expensive or endless sequence is only consumed up to [count] elements.
 */
internal fun <T> Sequence<T>.hasAtLeast(count: Int): Boolean = count <= take(count).count()
