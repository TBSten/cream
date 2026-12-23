package me.tbsten.cream.ksp.testing.kotlincodelikestring

/** Thrown when [buildKotlinCodeLikeString] meets a [value] it does not know how to write as Kotlin code. */
internal class KotlinCodeLikeStringUnsupportedValueException(
    val value: Any?,
) : IllegalArgumentException(
        "Cannot write `$value` (${value?.let { it::class.qualifiedName }}) as Kotlin code. " +
            "The snapshot would not show what the value is. " +
            "Support the type in transformBuiltIns, or pass a Transform that handles it.",
    )
