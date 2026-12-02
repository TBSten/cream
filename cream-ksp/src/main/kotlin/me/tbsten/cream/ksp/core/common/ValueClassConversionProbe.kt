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
 * The outcome for one (parameter type, candidate source property) pair. Unwrap is probed first and
 * wins (see [findValueClassConversionOutcome]), but a wrap [ValueClassConversionOutcome.Applied]
 * still beats an unwrap near miss, so a real conversion is never lost to a warning.
 */
internal fun conversionOutcomeFor(
    parameterName: String,
    targetType: KSType,
    sourceProperty: KSPropertyDeclaration,
): ValueClassConversionOutcome {
    val sourceType = sourceProperty.type.resolve()
    val unwrap =
        unwrapOutcome(
            parameterName = parameterName,
            targetType = targetType,
            sourceType = sourceType,
            sourceProperty = sourceProperty,
        )
    return when (unwrap) {
        is ValueClassConversionOutcome.Applied -> unwrap
        is ValueClassConversionOutcome.NearMiss -> {
            val wrap =
                wrapOutcome(
                    parameterName = parameterName,
                    targetType = targetType,
                    sourceType = sourceType,
                    sourceProperty = sourceProperty,
                )
            when (wrap) {
                is ValueClassConversionOutcome.Applied -> wrap
                is ValueClassConversionOutcome.NearMiss,
                ValueClassConversionOutcome.None,
                -> unwrap
            }
        }
        ValueClassConversionOutcome.None ->
            wrapOutcome(
                parameterName = parameterName,
                targetType = targetType,
                sourceType = sourceType,
                sourceProperty = sourceProperty,
            )
    }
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
    sourceType: KSType,
    sourceProperty: KSPropertyDeclaration,
): ValueClassConversionOutcome {
    val layers = mutableListOf<KSType>()
    val visited = mutableSetOf<String>()
    // The outermost layer whose constructor generated code cannot call; null while all are callable.
    var inaccessible: KSClassDeclaration? = null
    var current = targetType
    while (layers.size < MaxValueClassConversionDepth) {
        val valueClass = current.asEligibleValueClass(visited) ?: return ValueClassConversionOutcome.None
        if (inaccessible == null && valueClass.hasInaccessiblePrimaryConstructor()) {
            inaccessible = valueClass
        }
        val underlyingType =
            valueClass
                .valueClassUnderlyingParameter()
                ?.type
                ?.resolve()
                ?: return ValueClassConversionOutcome.None
        // Render from the resolved declaration, not the alias, so a typealias parameter type still
        // produces a valid constructor call. Eligible value classes are non-generic.
        layers +=
            when (current.declaration) {
                is KSTypeAlias -> valueClass.asStarProjectedType()
                else -> current
            }

        if (underlyingType.isAssignableFrom(sourceType)) {
            if (inaccessible != null) {
                return inaccessibleConstructorNearMiss(
                    parameterName = parameterName,
                    valueClass = inaccessible,
                    sourceProperty = sourceProperty,
                )
            }
            return ValueClassConversionOutcome.Applied(
                ValueClassConversion.Wrap(sourceProperty = sourceProperty, layers = layers.toList(), useSafeCall = false),
            )
        }
        if (sourceType.isMarkedNullable && underlyingType.isAssignableFrom(sourceType.makeNotNullable())) {
            if (targetType.isMarkedNullable) {
                if (inaccessible != null) {
                    return inaccessibleConstructorNearMiss(
                        parameterName = parameterName,
                        valueClass = inaccessible,
                        sourceProperty = sourceProperty,
                    )
                }
                return ValueClassConversionOutcome.Applied(
                    ValueClassConversion.Wrap(sourceProperty = sourceProperty, layers = layers.toList(), useSafeCall = true),
                )
            }
            return ValueClassConversionOutcome.NearMiss(
                candidate = sourceProperty,
                message =
                    "Automatic value class mapping for '$parameterName' skipped: " +
                        "source property '${sourceProperty.simpleName.asString()}' is nullable " +
                        "but the parameter type is non-null. " +
                        "Make the parameter nullable or pass the value explicitly.",
            )
        }
        current = underlyingType
    }
    return ValueClassConversionOutcome.None
}

/**
 * Follows the source's underlying properties (`this.x.v1.value`) until the expression type is
 * assignable to the parameter type. A hop after a nullable type uses `?.` and keeps the whole
 * expression nullable, so a non-null parameter can no longer be satisfied — a near miss.
 */
private fun unwrapOutcome(
    parameterName: String,
    targetType: KSType,
    sourceType: KSType,
    sourceProperty: KSPropertyDeclaration,
): ValueClassConversionOutcome {
    val accessors = mutableListOf<ValueClassConversion.UnderlyingAccess>()
    val visited = mutableSetOf<String>()
    // The outermost underlying property generated code cannot read; null while all are readable.
    var inaccessibleAccess: InaccessibleUnderlyingProperty? = null
    var current = sourceType
    while (accessors.size < MaxValueClassConversionDepth) {
        val valueClass = current.asEligibleValueClass(visited) ?: return ValueClassConversionOutcome.None
        val underlying = valueClass.valueClassUnderlyingParameter() ?: return ValueClassConversionOutcome.None
        val underlyingName = underlying.name?.asString() ?: return ValueClassConversionOutcome.None
        if (inaccessibleAccess == null && valueClass.hasInaccessibleUnderlyingProperty(underlyingName)) {
            inaccessibleAccess =
                InaccessibleUnderlyingProperty(
                    owner = valueClass,
                    propertyName = underlyingName,
                )
        }
        val viaSafeCall = current.isMarkedNullable
        accessors += ValueClassConversion.UnderlyingAccess(propertyName = underlyingName, viaSafeCall = viaSafeCall)
        val underlyingType = underlying.type.resolve()
        current = if (viaSafeCall) underlyingType.makeNullable() else underlyingType

        if (targetType.isAssignableFrom(current)) {
            if (inaccessibleAccess != null) {
                return ValueClassConversionOutcome.NearMiss(
                    candidate = sourceProperty,
                    message =
                        "Automatic value class mapping for '$parameterName' skipped: " +
                            "the underlying property '${inaccessibleAccess.propertyName}' of value class " +
                            "'${inaccessibleAccess.owner.simpleName.asString()}' " +
                            "is not accessible from generated code.",
                )
            }
            return ValueClassConversionOutcome.Applied(
                ValueClassConversion.Unwrap(sourceProperty = sourceProperty, accessors = accessors.toList()),
            )
        }
        // A nullable target would already have accepted `current` above, so reaching here with a
        // nullable `current` that fits once made non-null means only the target's nullability blocks it.
        if (current.isMarkedNullable && targetType.isAssignableFrom(current.makeNotNullable())) {
            return ValueClassConversionOutcome.NearMiss(
                candidate = sourceProperty,
                message =
                    "Automatic value class mapping for '$parameterName' skipped: " +
                        "unwrapping '${sourceProperty.simpleName.asString()}' yields a nullable value " +
                        "but the parameter type is non-null. " +
                        "Make the parameter nullable or pass the value explicitly.",
            )
        }
    }
    return ValueClassConversionOutcome.None
}

private fun inaccessibleConstructorNearMiss(
    parameterName: String,
    valueClass: KSClassDeclaration,
    sourceProperty: KSPropertyDeclaration,
): ValueClassConversionOutcome.NearMiss =
    ValueClassConversionOutcome.NearMiss(
        candidate = sourceProperty,
        message =
            "Automatic value class mapping for '$parameterName' skipped: " +
                "the primary constructor of value class '${valueClass.simpleName.asString()}' " +
                "is not accessible from generated code.",
    )

/**
 * The value class this conversion can cross, or `null`. Detection is modifier-based ([Modifier.VALUE]),
 * so `@JvmInline value class` and multiplatform / `expect value class` qualify alike. Generic value
 * classes (still experimental in Kotlin) are excluded, and [visited] guards cycles.
 */
private fun KSType.asEligibleValueClass(visited: MutableSet<String>): KSClassDeclaration? {
    val declaration = declaration.resolveToClassDeclaration() ?: return null
    val qualifiedName = declaration.qualifiedName?.asString() ?: return null
    val isEligible =
        Modifier.VALUE in declaration.modifiers &&
            declaration.typeParameters.isEmpty() &&
            // add() is false when already visited, which means the hierarchy loops.
            visited.add(qualifiedName)
    return if (isEligible) declaration else null
}

/** The `u` of `V(val u: U)`, or `null` for an erroneous or `expect` declaration without it. */
private fun KSClassDeclaration.valueClassUnderlyingParameter(): KSValueParameter? = primaryConstructor?.parameters?.singleOrNull()

/**
 * Generated files live in the processed module, so `internal` is callable for source declarations
 * (`containingFile != null`) but not for classpath ones — the library-to-library mapping case.
 */
private fun KSClassDeclaration.hasInaccessiblePrimaryConstructor(): Boolean {
    val constructor = primaryConstructor ?: return true
    return isHiddenFromGeneratedCode(constructor.getVisibility())
}

/** [hasInaccessiblePrimaryConstructor]'s counterpart for the unwrap-side property read. */
private fun KSClassDeclaration.hasInaccessibleUnderlyingProperty(underlyingName: String): Boolean {
    val property =
        getAllProperties().firstOrNull { it.simpleName.asString() == underlyingName }
            ?: return true
    return isHiddenFromGeneratedCode(property.getVisibility())
}

private fun KSClassDeclaration.isHiddenFromGeneratedCode(visibility: Visibility): Boolean =
    when (visibility) {
        Visibility.PUBLIC -> false
        Visibility.INTERNAL -> containingFile == null
        Visibility.PRIVATE,
        Visibility.PROTECTED,
        Visibility.JAVA_PACKAGE,
        Visibility.LOCAL,
        -> true
    }

/** The first value-class underlying property on an unwrap path that generated code cannot read. */
private data class InaccessibleUnderlyingProperty(
    val owner: KSClassDeclaration,
    val propertyName: String,
)
