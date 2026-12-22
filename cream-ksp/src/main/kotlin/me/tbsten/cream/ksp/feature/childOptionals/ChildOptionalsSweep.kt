package me.tbsten.cream.ksp.feature.childOptionals

import com.google.devtools.ksp.getDeclaredProperties
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.symbol.KSAnnotation
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import me.tbsten.cream.ChildOptionals
import me.tbsten.cream.ksp.core.common.ChildOptionalsSourceAnnotation
import me.tbsten.cream.ksp.core.common.ParentOptionalSourceAnnotation
import me.tbsten.cream.ksp.core.common.annotationsOf
import me.tbsten.cream.ksp.core.parentOptional.ParentOptionalEntry
import me.tbsten.cream.ksp.core.parentOptional.correspondingConstructorParameter
import me.tbsten.cream.ksp.core.parentOptional.isAccessibleFromGeneratedAccessor
import me.tbsten.cream.ksp.core.parentOptional.isExtensionProperty
import me.tbsten.cream.ksp.core.parentOptional.parentOptionalAnnotationOrNull
import me.tbsten.cream.ksp.core.parentOptional.typeParameterNamesUnpinnedBy
import me.tbsten.cream.ksp.util.ksp.collectConcreteSubclasses
import me.tbsten.cream.ksp.util.ksp.collectIntermediateSealedSubclasses

/** One property found under a `@ChildOptionals` parent that can become a branch of [accessorName]. */
internal data class ChildOptionalsContribution(
    val accessorName: String,
    val entry: ParentOptionalEntry,
    /** Whether `@ChildOptionals.Exclude` opts the property out, so that no branch is generated for it. */
    val isExcluded: Boolean = false,
)

/**
 * Every property below this sealed parent that its `@ChildOptionals` annotation, [sweep], lifts.
 *
 * The sweep skips what it cannot usefully lift rather than failing the whole hierarchy; the same
 * shape carrying an explicit `@ParentOptional` is an error, reported by that feature.
 */
context(logger: KSPLogger)
internal fun KSClassDeclaration.collectContributions(sweep: ChildOptionalsSourceAnnotation): List<ChildOptionalsContribution> =
    (leafContributions(sweep) + intermediateContributions(sweep)).toList()

context(logger: KSPLogger)
private fun KSClassDeclaration.leafContributions(sweep: ChildOptionalsSourceAnnotation): Sequence<ChildOptionalsContribution> {
    val parentVisiblePropertyNames = getAllProperties().map { it.simpleName.asString() }.toSet()

    return collectConcreteSubclasses().flatMap { leaf ->
        leaf.liftableProperties().mapNotNull { property ->
            val parentOptionalAnnotation = property.parentOptionalAnnotationOrNull()
            if (parentOptionalAnnotation != null) {
                property.toAnnotatedContribution(
                    child = leaf,
                    parentOptionalAnnotation = parentOptionalAnnotation,
                    sweep = sweep,
                )
            } else {
                property.toSweptContributionOrNull(
                    leaf = leaf,
                    parent = this,
                    parentVisiblePropertyNames = parentVisiblePropertyNames,
                    sweep = sweep,
                )
            }
        }
    }
}

/**
 * An intermediate sealed type's own `@ParentOptional` properties are declared by no leaf, so
 * [leafContributions] misses them, while ownership cedes this ancestor to this feature. One
 * `is Intermediate` branch covers every leaf below it.
 */
private fun KSClassDeclaration.intermediateContributions(sweep: ChildOptionalsSourceAnnotation): Sequence<ChildOptionalsContribution> =
    collectIntermediateSealedSubclasses().flatMap { intermediate ->
        intermediate.liftableProperties().mapNotNull { property ->
            val parentOptionalAnnotation = property.parentOptionalAnnotationOrNull() ?: return@mapNotNull null
            property.toAnnotatedContribution(
                child = intermediate,
                parentOptionalAnnotation = parentOptionalAnnotation,
                sweep = sweep,
            )
        }
    }

/**
 * The properties this class declares that a generated accessor can read. Extension properties are
 * dropped silently: the `@ParentOptional` feature sees every annotated property before the ownership
 * filter, so reporting one here would duplicate its diagnostic.
 */
private fun KSClassDeclaration.liftableProperties(): Sequence<KSPropertyDeclaration> =
    if (isAccessibleFromGeneratedAccessor()) {
        getDeclaredProperties()
            .filter { it.isAccessibleFromGeneratedAccessor() }
            .filterNot { it.isExtensionProperty() }
    } else {
        emptySequence()
    }

/**
 * Ownership routes generation of an explicit `@ParentOptional` to this feature, layering its
 * arguments over those of [sweep]. A hand opt-in, so it beats `@ChildOptionals.Exclude`.
 */
private fun KSPropertyDeclaration.toAnnotatedContribution(
    child: KSClassDeclaration,
    parentOptionalAnnotation: KSAnnotation,
    sweep: ChildOptionalsSourceAnnotation,
): ChildOptionalsContribution {
    val sourceAnnotation =
        ParentOptionalSourceAnnotation(
            annotation = parentOptionalAnnotation,
            annotatedDeclaration = this,
            sweep = sweep,
        )
    return ChildOptionalsContribution(
        accessorName = sourceAnnotation.accessorName,
        entry =
            ParentOptionalEntry(
                child = child,
                property = this,
                sourceAnnotation = sourceAnnotation,
            ),
    )
}

/** The contribution of a property without `@ParentOptional`, or `null` when no accessor can expose it. */
context(logger: KSPLogger)
private fun KSPropertyDeclaration.toSweptContributionOrNull(
    leaf: KSClassDeclaration,
    parent: KSClassDeclaration,
    parentVisiblePropertyNames: Set<String>,
    sweep: ChildOptionalsSourceAnnotation,
): ChildOptionalsContribution? {
    // Not expressible on the parent receiver. Warned rather than silent because the
    // property otherwise looks liftable; an annotated one gets a positioned error.
    val unpinnedNames =
        typeParameterNamesUnpinnedBy(
            child = leaf,
            parent = parent,
        )
    if (unpinnedNames.isNotEmpty()) {
        logger.warnChildOptionalsUnpinnedTypeParameters(
            property = this,
            unpinnedNames = unpinnedNames,
            parent = parent,
        )
        return null
    }

    // A member always beats an extension, so the accessor would be dead code.
    // Compared against the RESOLVED name, so a renaming template keeps the property.
    val accessorName = sweep.accessorNameFor(property = this)
    if (accessorName in parentVisiblePropertyNames) return null

    return ChildOptionalsContribution(
        accessorName = accessorName,
        entry =
            ParentOptionalEntry(
                child = leaf,
                property = this,
                sourceAnnotation = sweep,
            ),
        // Only decided for a property the sweep would otherwise have picked up; an exclude on one
        // already skipped above has no effect, which is warned about separately.
        isExcluded = hasChildOptionalsExclude(),
    )
}

/** True if this property (or its primary-constructor `val`) carries `@ChildOptionals.Exclude`. */
private fun KSPropertyDeclaration.hasChildOptionalsExclude(): Boolean =
    annotationsOf(ChildOptionals.Exclude::class).any() ||
        correspondingConstructorParameter()?.annotationsOf(ChildOptionals.Exclude::class)?.any() == true
