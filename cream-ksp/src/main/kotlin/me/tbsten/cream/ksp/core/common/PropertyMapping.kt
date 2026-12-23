package me.tbsten.cream.ksp.core.common

/**
 * One `Map(source, target)` entry of a mapping annotation: the target parameter called
 * [targetProperty] takes its value from the source property called [sourceProperty].
 */
internal data class PropertyMapping(
    val sourceProperty: String,
    val targetProperty: String,
) {
    /** The same mapping for the function that copies in the opposite direction. */
    fun reversed(): PropertyMapping =
        PropertyMapping(
            sourceProperty = targetProperty,
            targetProperty = sourceProperty,
        )
}
