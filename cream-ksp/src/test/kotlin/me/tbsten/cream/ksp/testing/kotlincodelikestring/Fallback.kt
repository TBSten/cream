package me.tbsten.cream.ksp.testing.kotlincodelikestring

/**
 * @see me.tbsten.cream.ksp.testing.kotlincodelikestring.buildKotlinCodeLikeString
 */
internal fun interface Fallback : (Any?) -> String {
    companion object {
        fun throwError(): Fallback = Fallback { value -> throw KotlinCodeLikeStringUnsupportedValueException(value = value) }

        fun comment(comment: (Any?) -> String): Fallback = Fallback { value -> "/* ${comment(value)} */" }
    }
}
