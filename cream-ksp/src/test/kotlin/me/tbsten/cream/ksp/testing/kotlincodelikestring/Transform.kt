package me.tbsten.cream.ksp.testing.kotlincodelikestring

internal fun interface Transform : (Any?) -> String? {
    companion object None : Transform {
        override fun invoke(p1: Any?): String? = null
    }
}

internal fun Transform.transform(next: Transform): Transform = Transform { this(it) ?: next(it) }

internal inline fun <reified T : Any> Transform.transform(crossinline transform: (T) -> String?): Transform = transform { value -> if (value is T) transform(value) else null }
