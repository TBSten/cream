package me.tbsten.cream.ksp.core.sealedCopy

import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSFunctionDeclaration
import com.google.devtools.ksp.symbol.KSNode
import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.google.devtools.ksp.symbol.KSValueParameter
import me.tbsten.cream.SealedCopy
import me.tbsten.cream.ksp.core.common.underPackageName

/**
 * A single `@SealedCopy.Via` misuse, ready to be reported as a positioned `COMPILATION_ERROR`
 * ([message] anchored at [node]).
 */
internal data class SealedCopyViaError(
    val message: String,
    val node: KSNode,
)

/**
 * Validate every subtype's [SealedCopy.Via] usage against the sealed parent's [abstractProperties], applying
 * the same strictness the default `copy` path enforces (the delegate must supply every abstract property).
 * Returns one [SealedCopyViaError] per problem; an empty list means the `@Via` delegates are safe to generate.
 *
 * Rules (all → `logger.error`):
 *  0. Declaring more than one `@SealedCopy.Via` on a subtype is an error — cream refuses to
 *     silently pick one of them.
 *  1. Every abstract property must be supplied by some `@Via` parameter (by name or via [SealedCopy.Map]);
 *     otherwise the update would be silently dropped.
 *  2. Every `@Via` parameter must either bind to an abstract property or have a default value; otherwise cream
 *     cannot supply it and the call would fail at the user's compiler.
 *  3. A [SealedCopy.Map]`("x")` must reference an existing abstract property, and the parameter type must be
 *     assignable from that property's type.
 *  4. The `@Via` function's return type must be assignable to the subtype itself; its result stands in for
 *     the subtype in the generated `when` branch, so anything else would fail at the user's compiler.
 */
internal fun KSClassDeclaration.collectSealedCopyViaErrors(abstractProperties: List<KSPropertyDeclaration>): List<SealedCopyViaError> {
    // Materialized: unlike classify()'s firstOrNull(), rule 0 needs every occurrence to count and name them.
    val viaFunctions = viaFunctions().toList()
    if (viaFunctions.isEmpty()) return emptyList()

    // Rule 0.
    val via = viaFunctions.singleOrNull() ?: return listOf(multipleViaFunctionsError(viaFunctions))

    val abstractPropertyByName = abstractProperties.associateBy { it.simpleName.asString() }
    val parameterErrors = via.parameters.mapNotNull { it.viaParameterErrorOrNull(abstractPropertyByName) }
    val functionErrors =
        listOfNotNull(
            viaReturnTypeErrorOrNull(via),
            missingAbstractPropertiesErrorOrNull(
                via = via,
                abstractProperties = abstractProperties,
            ),
        )
    return parameterErrors + functionErrors
}

private fun KSClassDeclaration.multipleViaFunctionsError(viaFunctions: List<KSFunctionDeclaration>): SealedCopyViaError {
    val names = viaFunctions.joinToString { it.simpleName.asString() }
    return SealedCopyViaError(
        message =
            "Subtype '$underPackageName' declares more than one @SealedCopy.Via function ($names). " +
                "Mark exactly one function with @SealedCopy.Via.",
        node = this,
    )
}

/** Rules 2 & 3, for one parameter of the `@Via` function. */
private fun KSValueParameter.viaParameterErrorOrNull(abstractPropertyByName: Map<String, KSPropertyDeclaration>): SealedCopyViaError? {
    val paramName = name?.asString() ?: return null
    val mapValue = sealedCopyMapValueOrNull()
    val abstractName = mapValue ?: paramName
    val abstractProperty = abstractPropertyByName[abstractName]

    return when {
        abstractProperty != null ->
            viaParameterTypeErrorOrNull(
                paramName = paramName,
                abstractName = abstractName,
                abstractProperty = abstractProperty,
            )

        // Rule 3 (existence): @SealedCopy.Map("x") named a property that is not an abstract property.
        mapValue != null ->
            SealedCopyViaError(
                message =
                    "@SealedCopy.Map(\"$mapValue\") on @SealedCopy.Via parameter '$paramName' does not " +
                        "reference an abstract property of the sealed parent. " +
                        "Known abstract properties: ${abstractPropertyByName.keys.joinToString()}.",
                node = this,
            )

        hasDefault -> null

        // Rule 2: an unmapped parameter with no default cannot be supplied by cream.
        else ->
            SealedCopyViaError(
                message =
                    "@SealedCopy.Via parameter '$paramName' neither matches an abstract property " +
                        "(by name or @SealedCopy.Map) nor has a default value, so cream cannot supply it. " +
                        "Rename it to an abstract property, add @SealedCopy.Map(\"<property>\"), or give it a default.",
                node = this,
            )
    }
}

/** Rule 3 (type): the parameter must accept the abstract property's value. */
private fun KSValueParameter.viaParameterTypeErrorOrNull(
    paramName: String,
    abstractName: String,
    abstractProperty: KSPropertyDeclaration,
): SealedCopyViaError? {
    val acceptsProperty =
        isParameterAssignableFromProperty(
            propertyType = abstractProperty.type.resolve(),
            parameterType = type.resolve(),
        )
    if (acceptsProperty) return null
    return SealedCopyViaError(
        message =
            "@SealedCopy.Via parameter '$paramName' is not assignable from abstract property " +
                "'$abstractName'. Its type must accept the property's value.",
        node = this,
    )
}

/**
 * Rule 4: the delegate's result stands in for this subtype in the generated `when` branch, so its
 * return type must be assignable to the subtype itself. Star-project both sides so generic subtypes
 * (e.g. `Success<T>`) compare by declaration rather than by unresolvable type arguments.
 */
private fun KSClassDeclaration.viaReturnTypeErrorOrNull(via: KSFunctionDeclaration): SealedCopyViaError? {
    val returnType = via.returnType?.resolve() ?: return null
    // The user's compiler already reports an error type.
    if (returnType.isError) return null
    if (asStarProjectedType().isAssignableFrom(returnType.starProjection())) return null
    return SealedCopyViaError(
        message =
            "@SealedCopy.Via function '${via.simpleName.asString()}' returns '$returnType', " +
                "which is not assignable to '$underPackageName'. " +
                "Change its return type to '$underPackageName' (or a subtype of it).",
        node = via,
    )
}

/** Rule 1: every abstract property must be covered by some parameter. */
private fun KSClassDeclaration.missingAbstractPropertiesErrorOrNull(
    via: KSFunctionDeclaration,
    abstractProperties: List<KSPropertyDeclaration>,
): SealedCopyViaError? {
    val coveredNames = via.parameters.mapNotNull(KSValueParameter::mappedAbstractPropertyName)
    val missingNames = abstractProperties.map { it.simpleName.asString() }.filterNot(coveredNames::contains)
    if (missingNames.isEmpty()) return null
    return SealedCopyViaError(
        message =
            "@SealedCopy.Via function '${via.simpleName.asString()}' does not supply every abstract " +
                "property of '$underPackageName'. Missing: ${missingNames.joinToString()}. " +
                "Add a parameter named after each missing property (or @SealedCopy.Map(\"<property>\")).",
        node = via,
    )
}
