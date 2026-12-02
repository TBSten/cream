package me.tbsten.cream.ksp.core.common

/**
 * One `Map(source = ..., target = ...)` entry of `@CopyMapping` / `@CombineMapping`: the source
 * property [sourceProperty] supplies the generated function's [targetProperty] parameter.
 */
internal data class PropertyMapping(
    val sourceProperty: String,
    val targetProperty: String,
) {
    /** The same mapping read in the opposite direction, for the `canReverse` function. */
    fun reversed(): PropertyMapping =
        PropertyMapping(
            sourceProperty = targetProperty,
            targetProperty = sourceProperty,
        )
}

/** The `kdoc` argument of a cream annotation; both parts are empty when it is absent. */
internal data class KDocArgument(
    val description: String,
    val examples: List<String>,
)
