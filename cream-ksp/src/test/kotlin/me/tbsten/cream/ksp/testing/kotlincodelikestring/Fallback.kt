package me.tbsten.cream.ksp.testing.kotlincodelikestring

import io.kotest.assertions.fail

/**
 * @see me.tbsten.cream.ksp.testing.kotlincodelikestring.buildKotlinCodeLikeString
 */
fun interface Fallback : (Any?) -> String {
    companion object {
        fun throwError(): Fallback = Fallback { fail("Cannot serialize `$it` to string for snapshot") }

        fun comment(): Fallback = Fallback { "/* unknown: $it */" }
    }
}
