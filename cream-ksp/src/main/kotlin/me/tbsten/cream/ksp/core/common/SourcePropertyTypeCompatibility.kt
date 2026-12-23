package me.tbsten.cream.ksp.core.common

import com.google.devtools.ksp.symbol.KSType
import com.google.devtools.ksp.symbol.KSTypeParameter
import com.google.devtools.ksp.symbol.KSValueParameter

/**
 * Element qualified name -> the primitive array qualified name a non-null primitive `vararg`
 * exposes. A `vararg nums: Int` property is an `IntArray` (not `Array<Int>`), so a source
 * property matching it must be that exact primitive array. Nullable primitives box to
 * `Array<out E?>` and are matched as an [Array] instead.
 */
private val primitiveArrayByElement =
    mapOf(
        "kotlin.Int" to "kotlin.IntArray",
        "kotlin.Long" to "kotlin.LongArray",
        "kotlin.Short" to "kotlin.ShortArray",
        "kotlin.Byte" to "kotlin.ByteArray",
        "kotlin.Char" to "kotlin.CharArray",
        "kotlin.Boolean" to "kotlin.BooleanArray",
        "kotlin.Float" to "kotlin.FloatArray",
        "kotlin.Double" to "kotlin.DoubleArray",
        "kotlin.UInt" to "kotlin.UIntArray",
        "kotlin.ULong" to "kotlin.ULongArray",
        "kotlin.UShort" to "kotlin.UShortArray",
        "kotlin.UByte" to "kotlin.UByteArray",
    )

/**
 * Compatibility check between this target constructor parameter and a candidate source
 * property's type, accounting for `vararg`.
 *
 * For a non-`vararg` parameter this is the plain [isTypeCompatible] element comparison.
 * For a `vararg` parameter, `this.type.resolve()` is the ELEMENT type but the property the
 * source exposes is an ARRAY, so [isVarargArrayCompatible] compares the element types.
 */
internal fun KSValueParameter.matchesSourcePropertyType(sourceType: KSType): Boolean =
    if (isVararg) {
        isVarargArrayCompatible(
            targetElementType = type.resolve(),
            sourceType = sourceType,
        )
    } else {
        isTypeCompatible(
            targetType = type.resolve(),
            sourceType = sourceType,
        )
    }

/**
 * Whether an array of [sourceType] can be passed to a `vararg` of [targetElementType]:
 * - non-null primitive element -> source must be the matching primitive array (e.g. `IntArray`)
 * - object element (or nullable primitive, which boxes to `Array<out E?>`) -> source must be
 *   `kotlin.Array<out E'>` whose element `E'` is compatible with `E`.
 */
private fun isVarargArrayCompatible(
    targetElementType: KSType,
    sourceType: KSType,
): Boolean {
    // A vararg parameter is backed by a NON-NULL array (`Array<out E>` / `IntArray`), so a
    // nullable source array cannot supply its `= this.x` default without a type error. Reject it
    // here; the parameter then becomes a required vararg, which compiles.
    if (sourceType.isMarkedNullable) return false

    val sourceName = sourceType.declaration.qualifiedName?.asString()
    val expectedPrimitiveArrayName = targetElementType.primitiveArrayNameOrNull()
    if (expectedPrimitiveArrayName != null) return sourceName == expectedPrimitiveArrayName
    if (sourceName != "kotlin.Array") return false

    val sourceElementType =
        sourceType.arguments
            .firstOrNull()
            ?.type
            ?.resolve()
            ?: return false
    return isTypeCompatible(
        targetType = targetElementType,
        sourceType = sourceElementType,
    )
}

/** The primitive array a `vararg` of this element type is backed by, or `null` when it is a boxed `Array`. */
private fun KSType.primitiveArrayNameOrNull(): String? {
    if (isMarkedNullable) return null
    val elementName = declaration.qualifiedName?.asString() ?: return null
    return primitiveArrayByElement[elementName]
}

/**
 * Check if two types are compatible for property matching.
 * This includes:
 * - Direct assignability (normal cases)
 * - Both are type parameters with the same name (generic cases)
 */
private fun isTypeCompatible(
    targetType: KSType,
    sourceType: KSType,
): Boolean {
    if (targetType.isAssignableFrom(sourceType)) return true

    val targetTypeParameter = targetType.declaration as? KSTypeParameter ?: return false
    val sourceTypeParameter = sourceType.declaration as? KSTypeParameter ?: return false
    return targetTypeParameter.name.asString() == sourceTypeParameter.name.asString()
}
