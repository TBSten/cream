package me.tbsten.cream.ksp.testing.generator.util

/** The usual way to merge two labels: a ", " join that skips a missing label. */
internal fun joinLabels(
    labelA: String?,
    labelB: String?,
): String =
    joinLabels(
        labels =
            listOf(
                labelA,
                labelB,
            ),
    )

/** The list version of [joinLabels], for [combineToList]. */
internal fun joinLabels(labels: List<String?>): String = labels.filterNotNull().joinToString(separator = ", ")
