package me.tbsten.cream.ksp.core.common

import com.google.devtools.ksp.getVisibility
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.google.devtools.ksp.symbol.KSTypeAlias
import com.google.devtools.ksp.symbol.KSValueParameter
import com.google.devtools.ksp.symbol.Modifier
import com.google.devtools.ksp.symbol.Visibility

// The soundness rules behind findValueClassConversionOutcome; the model, entry points and
// default-value rendering live in ValueClassMapping.kt.

/** A guard against pathological or erroneous hierarchies looping the probe, not a modeling limit. */
private const val MaxValueClassConversionDepth = 8

/**
 * The outcome for one (parameter type, candidate source property) pair. Unwrap wins over wrap (see
 * [findValueClassConversionOutcome]), but a wrap [ValueClassConversionOutcome.Applied] still beats
 * an unwrap near miss, so a real conversion is never lost to a warning.
 */
internal fun conversionOutcomeFor(
    parameterName: String,
    targetType: KSType,
    sourceProperty: KSPropertyDeclaration,
): ValueClassConversionOutcome {
    val unwrap =
        unwrapOutcome(
            parameterName = parameterName,
            targetType = targetType,
            sourceProperty = sourceProperty,
        )
    val wrap =
        wrapOutcome(
            parameterName = parameterName,
            targetType = targetType,
            sourceProperty = sourceProperty,
        )
    return when (unwrap) {
        is ValueClassConversionOutcome.Applied -> unwrap
        is ValueClassConversionOutcome.NearMiss -> wrap as? ValueClassConversionOutcome.Applied ?: unwrap
        is ValueClassConversionOutcome.None -> wrap
    }
}

/** One value class to construct, the type its constructor call is rendered from, and the type it wraps. */
private class WrapLayer(
    val valueClass: KSClassDeclaration,
    val type: KSType,
    val underlyingType: KSType,
)

private fun KSType.toWrapLayerOrNull(visited: MutableSet<String>): WrapLayer? {
    val valueClass = asEligibleValueClass(visited) ?: return null
    val underlying = valueClass.valueClassUnderlyingParameter() ?: return null
    return WrapLayer(
        valueClass = valueClass,
        // Render from the resolved declaration, not the alias, so a typealias parameter type
        // still produces a valid constructor call. Eligible value classes are non-generic.
        type = if (declaration is KSTypeAlias) valueClass.asStarProjectedType() else this,
        underlyingType = underlying.type.resolve(),
    )
}

/**
 * Peels the target type one value-class layer at a time (`V2` -> `V1` -> `String`) until a layer's
 * underlying type accepts the source, then wraps once per peeled layer. A nullable source wraps
 * through `?.let { }` only when the parameter is nullable too — otherwise `null` would have to
 * become a value class instance, so that is a near miss.
 */
private fun wrapOutcome(
    parameterName: String,
    targetType: KSType,
    sourceProperty: KSPropertyDeclaration,
): ValueClassConversionOutcome {
    val sourceType = sourceProperty.type.resolve()
    val layers = mutableListOf<WrapLayer>()
    val visited = mutableSetOf<String>()
    var current = targetType
    while (layers.size < MaxValueClassConversionDepth) {
        val layer = current.toWrapLayerOrNull(visited) ?: return ValueClassConversionOutcome.None
        layers += layer

        if (layer.underlyingType.isAssignableFrom(sourceType)) {
            return layers.toWrapOutcome(
                parameterName = parameterName,
                sourceProperty = sourceProperty,
                useSafeCall = false,
            )
        }
        if (sourceType.isMarkedNullable && layer.underlyingType.isAssignableFrom(sourceType.makeNotNullable())) {
            return layers.toNullableSourceWrapOutcome(
                parameterName = parameterName,
                targetType = targetType,
                sourceProperty = sourceProperty,
            )
        }
        current = layer.underlyingType
    }
    return ValueClassConversionOutcome.None
}

/** The outcome for a nullable source whose non-null value these layers accept. */
private fun List<WrapLayer>.toNullableSourceWrapOutcome(
    parameterName: String,
    targetType: KSType,
    sourceProperty: KSPropertyDeclaration,
): ValueClassConversionOutcome {
    if (targetType.isMarkedNullable) {
        return toWrapOutcome(
            parameterName = parameterName,
            sourceProperty = sourceProperty,
            useSafeCall = true,
        )
    }
    return nearMiss(
        parameterName = parameterName,
        candidate = sourceProperty,
        reason =
            "source property '${sourceProperty.simpleName.asString()}' is nullable " +
                "but the parameter type is non-null. " +
                "Make the parameter nullable or pass the value explicitly.",
    )
}

/** Wraps through every one of these layers, unless generated code cannot call one of the constructors. */
private fun List<WrapLayer>.toWrapOutcome(
    parameterName: String,
    sourceProperty: KSPropertyDeclaration,
    useSafeCall: Boolean,
): ValueClassConversionOutcome {
    val inaccessibleLayer = filterNot { it.valueClass.hasAccessiblePrimaryConstructor() }.firstOrNull()
    if (inaccessibleLayer != null) {
        return nearMiss(
            parameterName = parameterName,
            candidate = sourceProperty,
            reason =
                "the primary constructor of value class '${inaccessibleLayer.valueClass.simpleName.asString()}' " +
                    "is not accessible from generated code.",
        )
    }
    return ValueClassConversionOutcome.Applied(
        ValueClassConversion.Wrap(
            sourceProperty = sourceProperty,
            layers = map { it.type },
            useSafeCall = useSafeCall,
        ),
    )
}

/** One [access] to the underlying property of [valueClass]. */
private class UnwrapHop(
    val valueClass: KSClassDeclaration,
    val access: ValueClassConversion.UnderlyingAccess,
)

/**
 * Follows the source's underlying properties (`this.x.v1.value`) until the expression type is
 * assignable to the parameter type. A hop after a nullable type uses `?.` and keeps the whole
 * expression nullable, so a non-null parameter can no longer be satisfied — a near miss.
 */
private fun unwrapOutcome(
    parameterName: String,
    targetType: KSType,
    sourceProperty: KSPropertyDeclaration,
): ValueClassConversionOutcome {
    val hops = mutableListOf<UnwrapHop>()
    val visited = mutableSetOf<String>()
    var current = sourceProperty.type.resolve()
    while (hops.size < MaxValueClassConversionDepth) {
        val valueClass = current.asEligibleValueClass(visited) ?: return ValueClassConversionOutcome.None
        val underlying = valueClass.valueClassUnderlyingParameter() ?: return ValueClassConversionOutcome.None
        val underlyingName = underlying.name?.asString() ?: return ValueClassConversionOutcome.None
        val viaSafeCall = current.isMarkedNullable
        hops +=
            UnwrapHop(
                valueClass = valueClass,
                access =
                    ValueClassConversion.UnderlyingAccess(
                        propertyName = underlyingName,
                        viaSafeCall = viaSafeCall,
                    ),
            )
        val underlyingType = underlying.type.resolve()
        current = if (viaSafeCall) underlyingType.makeNullable() else underlyingType

        if (targetType.isAssignableFrom(current)) {
            return hops.toUnwrapOutcome(
                parameterName = parameterName,
                sourceProperty = sourceProperty,
            )
        }
        // A nullable parameter would have accepted the nullable value above, so this one is non-null.
        if (current.isMarkedNullable && targetType.isAssignableFrom(current.makeNotNullable())) {
            return nearMiss(
                parameterName = parameterName,
                candidate = sourceProperty,
                reason =
                    "unwrapping '${sourceProperty.simpleName.asString()}' yields a nullable value " +
                        "but the parameter type is non-null. " +
                        "Make the parameter nullable or pass the value explicitly.",
            )
        }
    }
    return ValueClassConversionOutcome.None
}

/** Unwraps through every one of these hops, unless generated code cannot read one of the properties. */
private fun List<UnwrapHop>.toUnwrapOutcome(
    parameterName: String,
    sourceProperty: KSPropertyDeclaration,
): ValueClassConversionOutcome {
    val inaccessibleHop =
        filterNot { it.valueClass.hasAccessibleUnderlyingProperty(it.access.propertyName) }.firstOrNull()
    if (inaccessibleHop != null) {
        return nearMiss(
            parameterName = parameterName,
            candidate = sourceProperty,
            reason =
                "the underlying property '${inaccessibleHop.access.propertyName}' " +
                    "of value class '${inaccessibleHop.valueClass.simpleName.asString()}' " +
                    "is not accessible from generated code.",
        )
    }
    return ValueClassConversionOutcome.Applied(
        ValueClassConversion.Unwrap(
            sourceProperty = sourceProperty,
            accessors = map { it.access },
        ),
    )
}

private fun nearMiss(
    parameterName: String,
    candidate: KSPropertyDeclaration,
    reason: String,
): ValueClassConversionOutcome.NearMiss =
    ValueClassConversionOutcome.NearMiss(
        candidate = candidate,
        message = "Automatic value class mapping for '$parameterName' skipped: $reason",
    )

/**
 * The value class this conversion can cross, or `null`. Detection is modifier-based ([Modifier.VALUE]),
 * so `@JvmInline value class` and multiplatform / `expect value class` qualify alike. Generic value
 * classes (still experimental in Kotlin) are excluded, and [visited] guards cycles.
 */
private fun KSType.asEligibleValueClass(visited: MutableSet<String>): KSClassDeclaration? {
    val declaration = declaration.resolveToClassDeclaration() ?: return null
    val qualifiedName = declaration.qualifiedName?.asString() ?: return null
    val isEligible = Modifier.VALUE in declaration.modifiers && declaration.typeParameters.isEmpty()
    return if (isEligible && visited.add(qualifiedName)) declaration else null
}

/** The `u` of `V(val u: U)`, or `null` for an erroneous or `expect` declaration without it. */
private fun KSClassDeclaration.valueClassUnderlyingParameter(): KSValueParameter? = primaryConstructor?.parameters?.singleOrNull()

private fun KSClassDeclaration.hasAccessiblePrimaryConstructor(): Boolean = isMemberAccessible(memberVisibility = primaryConstructor?.getVisibility())

private fun KSClassDeclaration.hasAccessibleUnderlyingProperty(underlyingName: String): Boolean {
    val property = getAllProperties().find { it.simpleName.asString() == underlyingName }
    return isMemberAccessible(memberVisibility = property?.getVisibility())
}

/**
 * Whether generated code can use a member of this class that has [memberVisibility] (`null` when
 * the class has no such member). Generated files live in the processed module, so `internal` is
 * accessible for source declarations (`containingFile != null`) but not for classpath ones — the
 * library-to-library mapping case.
 */
private fun KSClassDeclaration.isMemberAccessible(memberVisibility: Visibility?): Boolean =
    when (memberVisibility) {
        Visibility.PUBLIC -> true

        Visibility.INTERNAL -> containingFile != null

        Visibility.PRIVATE,
        Visibility.PROTECTED,
        Visibility.LOCAL,
        Visibility.JAVA_PACKAGE,
        null,
        -> false
    }
