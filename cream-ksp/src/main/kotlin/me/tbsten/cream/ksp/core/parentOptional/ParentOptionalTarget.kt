package me.tbsten.cream.ksp.core.parentOptional

import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.google.devtools.ksp.symbol.KSTypeParameter
import me.tbsten.cream.ksp.core.common.ChildOptionalsSourceAnnotation
import me.tbsten.cream.ksp.core.common.GenerateSourceAnnotation
import me.tbsten.cream.ksp.core.common.ParentOptionalSourceAnnotation
import me.tbsten.cream.ksp.core.common.fullName
import me.tbsten.cream.ksp.util.ksp.asString

/**
 * One `(child property -> sealed parent)` contribution to a generated accessor.
 *
 * [sourceAnnotation] is the annotation occurrence that opted this property in —
 * [ParentOptionalSourceAnnotation] for an explicitly annotated property, or
 * [ChildOptionalsSourceAnnotation] when the property was swept up by the parent-side
 * blanket annotation. It drives the generated KDoc attribution and the visibility resolution.
 */
internal data class ParentOptionalEntry(
    val child: KSClassDeclaration,
    val property: KSPropertyDeclaration,
    val sourceAnnotation: GenerateSourceAnnotation,
)

/**
 * Everything needed to emit one nullable extension property `val <parent>.<accessorName>: T?`
 * on the sealed [parent]. [entries] lists every child property merged into this accessor
 * (one `is` branch each), in discovery order so generation stays deterministic.
 */
internal data class ParentOptionalAccessorSpec(
    val parent: KSClassDeclaration,
    val accessorName: String,
    val entries: List<ParentOptionalEntry>,
)

/**
 * Validate this accessor and render its property type text (WITHOUT the trailing `?`), or
 * return `null` after reporting a positioned `COMPILATION_ERROR` when the accessor cannot be
 * generated. On `null` the caller must emit nothing for this accessor (other accessors of the
 * same parent keep generating).
 *
 * Checks, in order:
 * 1. the same child contributes at most one property (two would emit shadowed `is` branches),
 * 2. every property type only references type parameters pinned by the sealed [parent]
 *    (child-specific type parameters are not expressible on the parent receiver — v1 limit),
 * 3. all merged property types render identically (no least-upper-bound merging — v1 limit),
 * 4. the [parent] does not already expose a member property named [accessorName]
 *    (a member always wins over an extension, so the accessor would be dead code).
 */
context(logger: KSPLogger)
internal fun ParentOptionalAccessorSpec.validatedPropertyTypeTextOrNull(omitPackages: List<String>): String? {
    // No entry: nothing to generate, so there is nothing to report either.
    val representative = entries.firstOrNull() ?: return null
    val annotationName = representative.sourceAnnotation.annotationSimpleName

    val duplicatedChildEntries =
        entries
            .groupBy { it.child.fullName }
            .values
            .find { 1 < it.size }
    if (duplicatedChildEntries != null) {
        reportDuplicatedChild(
            annotationName = annotationName,
            duplicatedChildEntries = duplicatedChildEntries,
        )
        return null
    }

    if (reportsPropertyTypeProblem(annotationName)) return null

    if (parent.getAllProperties().any { it.simpleName.asString() == accessorName }) {
        reportParentMemberConflict(
            annotationName = annotationName,
            representative = representative,
        )
        return null
    }

    return representative.renderPropertyTypeOrNull(
        parent = parent,
        omitPackages = omitPackages,
        annotationName = annotationName,
    )
}

/**
 * Reports an error and returns `true` when the merged properties differ in type, or when one of
 * them cannot be expressed on the parent receiver. Compares the types with full package names. The
 * emitted code uses the caller's omitPackages, but both renderings share the child->parent
 * type-parameter mapping, so an unmapped (child-specific) type parameter is caught here.
 */
context(logger: KSPLogger)
private fun ParentOptionalAccessorSpec.reportsPropertyTypeProblem(annotationName: String): Boolean {
    val canonicalTypeTexts =
        entries.map { entry ->
            entry.renderPropertyTypeOrNull(
                parent = parent,
                omitPackages = emptyList(),
                annotationName = annotationName,
            ) ?: return true
        }
    val mismatchedIndex = canonicalTypeTexts.indexOfFirst { it != canonicalTypeTexts.firstOrNull() }
    val mismatchedEntry = entries.getOrNull(mismatchedIndex) ?: return false
    reportMismatchedTypes(
        annotationName = annotationName,
        canonicalTypeTexts = canonicalTypeTexts,
        mismatchedEntry = mismatchedEntry,
    )
    return true
}

/** `true` when the first (representative) merged property's type is already nullable. */
internal val ParentOptionalAccessorSpec.isPropertyTypeNullable: Boolean
    get() =
        entries
            .firstOrNull()
            ?.property
            ?.type
            ?.resolve()
            ?.isMarkedNullable == true

/**
 * Render this entry's property type as seen from the sealed [parent] receiver: type parameters
 * of the child are renamed to the parent parameter that pins them. A type parameter the parent
 * does NOT pin cannot appear on the parent receiver, so it is reported and `null` is returned.
 */
context(logger: KSPLogger)
private fun ParentOptionalEntry.renderPropertyTypeOrNull(
    parent: KSClassDeclaration,
    omitPackages: List<String>,
    annotationName: String,
): String? {
    val unpinnedNames =
        property.typeParameterNamesUnpinnedBy(
            child = child,
            parent = parent,
        )
    if (unpinnedNames.isNotEmpty()) {
        reportUnpinnedTypeParameters(
            parent = parent,
            unpinnedNames = unpinnedNames,
            annotationName = annotationName,
        )
        return null
    }

    val parentNames =
        childTypeParamToParentName(
            child = child,
            parent = parent,
        )
    return property.type.resolve().asString(
        omitPackages = omitPackages,
        typeParameterToString = { typeParameter ->
            val name = typeParameter.simpleName.asString()
            parentNames[name] ?: name
        },
    )
}

/**
 * Map each of [child]'s type-parameter names to the [parent] type parameter that pins it, based
 * on [child]'s direct supertype reference to [parent] (e.g. `Filled<E> : Box<E>` maps `E` to the
 * parent's `T`). Empty when [parent] is not a direct supertype (deeper chains keep names as-is
 * and are caught by the unmapped check when a type parameter is actually referenced).
 */
private fun childTypeParamToParentName(
    child: KSClassDeclaration,
    parent: KSClassDeclaration,
): Map<String, String> {
    val parentSuperType =
        child.superTypes
            .map { it.resolve() }
            .firstOrNull { it.declaration.fullName == parent.fullName }
            ?: return emptyMap()
    val parentParamNames = parent.typeParameters.map { it.name.asString() }
    return buildMap {
        parentSuperType.arguments.forEachIndexed { index, argument ->
            val childParamName =
                (argument.type?.resolve()?.declaration as? KSTypeParameter)?.name?.asString()
            if (childParamName != null && index < parentParamNames.size) {
                this[childParamName] = parentParamNames[index]
            }
        }
    }
}

/**
 * The names of type parameters referenced by this property's type that the sealed [parent] does
 * NOT pin (see [childTypeParamToParentName]); empty when the type is fully expressible on the
 * parent receiver. Lets the `@ChildOptionals` blanket sweep *skip* such properties with a
 * warning, where an explicit `@ParentOptional` reports an error instead (via
 * [validatedPropertyTypeTextOrNull]) — both ask this function, so they always agree on what is
 * expressible.
 */
internal fun KSPropertyDeclaration.typeParameterNamesUnpinnedBy(
    child: KSClassDeclaration,
    parent: KSClassDeclaration,
): List<String> {
    val pinnedNames =
        childTypeParamToParentName(
            child = child,
            parent = parent,
        ).keys
    val referencedNames = mutableSetOf<String>()
    // Rendering visits every type parameter in the type; only the visit matters here, not the text.
    type.resolve().asString(
        omitPackages = emptyList(),
        typeParameterToString = { typeParameter ->
            val name = typeParameter.simpleName.asString()
            referencedNames += name
            name
        },
    )
    return (referencedNames - pinnedNames).toList()
}
