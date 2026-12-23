package me.tbsten.cream.ksp.feature.parentOptional

import com.google.devtools.ksp.getDeclaredProperties
import com.google.devtools.ksp.getVisibility
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSAnnotation
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSFunctionDeclaration
import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.google.devtools.ksp.symbol.KSValueParameter
import com.google.devtools.ksp.validate
import me.tbsten.cream.ChildOptionals
import me.tbsten.cream.ParentOptional
import me.tbsten.cream.ksp.ProcessContext
import me.tbsten.cream.ksp.core.common.ParentOptionalSourceAnnotation
import me.tbsten.cream.ksp.core.common.annotationsOf
import me.tbsten.cream.ksp.core.common.createNewKotlinFile
import me.tbsten.cream.ksp.core.common.fullName
import me.tbsten.cream.ksp.core.common.omitPackagesFor
import me.tbsten.cream.ksp.core.common.reportCreamError
import me.tbsten.cream.ksp.core.common.underPackageName
import me.tbsten.cream.ksp.core.error.InvalidCreamUsageException
import me.tbsten.cream.ksp.core.parentOptional.ParentOptionalAccessorSpec
import me.tbsten.cream.ksp.core.parentOptional.ParentOptionalEntry
import me.tbsten.cream.ksp.core.parentOptional.appendParentOptionalAccessor
import me.tbsten.cream.ksp.core.parentOptional.firstInaccessibleClassOrNull
import me.tbsten.cream.ksp.core.parentOptional.isAccessibleFromGeneratedAccessor
import me.tbsten.cream.ksp.core.parentOptional.isExtensionProperty
import me.tbsten.cream.ksp.core.parentOptional.parentOptionalAnnotationOrNull
import me.tbsten.cream.ksp.core.parentOptional.reportParentOptionalExtensionProperty
import me.tbsten.cream.ksp.options.CreamOptions
import me.tbsten.cream.ksp.util.ksp.collectSealedAncestors
import me.tbsten.cream.ksp.util.with

private val annotationName: String = ParentOptional::class.java.simpleName

/** The accessor branch one annotated property contributes to each of its sealed [parents]. */
private data class ParentOptionalContribution(
    val parents: List<KSClassDeclaration>,
    val accessorName: String,
    val entry: ParentOptionalEntry,
)

/** Accessor contributions for one sealed parent, keyed by accessor name in discovery order. */
private class ParentAccessorGroup(
    val parent: KSClassDeclaration,
) {
    val entriesByAccessorName = LinkedHashMap<String, MutableList<ParentOptionalEntry>>()
}

context(processContext: ProcessContext)
internal fun processParentOptional(): List<KSAnnotated> {
    val (annotatedSymbols, invalidSymbols) =
        processContext.resolver
            .getSymbolsWithAnnotation(annotationName = ParentOptional::class.fullName)
            .partition { it.validate() }

    with(
        a = processContext.logger,
        b = processContext.options,
    ) {
        annotatedSymbols
            // A sequence, so each property reports its diagnostics in discovery order.
            .asSequence()
            .mapNotNull { it.asAnnotatedPropertyOrReport() }
            // Defensive dedupe: should KSP surface both the property and its constructor parameter
            // for one source annotation, process the property once (twice would emit shadowed
            // branches). qualifiedName is null for e.g. a property of a local class, which then only
            // equals itself.
            .distinctBy { it.qualifiedName?.asString() ?: it }
            .mapNotNull { it.toContributionOrReport() }
            // Group every (sealed ancestor, accessor name) pair across ALL annotated properties
            // first, then emit one file per sealed parent — merged accessors need to see every
            // contribution.
            .toList()
            .groupByParent()
            .forEach { writeParentOptionalFile(group = it) }
    }

    return invalidSymbols
}

context(logger: KSPLogger)
private fun KSAnnotated.asAnnotatedPropertyOrReport(): KSPropertyDeclaration? {
    val property = asAnnotatedPropertyOrNull()
    if (property == null) logger.reportParentOptionalNotAProperty(this)
    return property
}

/**
 * Resolve the annotated symbol to the property it opts in. `@ParentOptional` targets `PROPERTY`
 * only, so KSP2 normally hands us the [KSPropertyDeclaration]; the [KSValueParameter] branch
 * covers a backend that surfaces the syntactic site (a primary-constructor `val`) instead.
 */
private fun KSAnnotated.asAnnotatedPropertyOrNull(): KSPropertyDeclaration? =
    when (this) {
        is KSPropertyDeclaration -> this
        is KSValueParameter -> {
            val constructor = parent as? KSFunctionDeclaration
            val enclosingClass = constructor?.parentDeclaration as? KSClassDeclaration
            enclosingClass
                ?.getDeclaredProperties()
                ?.firstOrNull { it.simpleName.asString() == name?.asString() }
        }
        else -> null
    }

/**
 * What this `@ParentOptional` property contributes to its sealed parents, or `null` after reporting
 * why no accessor can be generated for it.
 */
context(logger: KSPLogger)
private fun KSPropertyDeclaration.toContributionOrReport(): ParentOptionalContribution? {
    // Read the raw KSAnnotation (not a getAnnotationsByType proxy): see the
    // GenerateSourceAnnotation docs for why KSP2's typed proxy is avoided.
    val annotation = parentOptionalAnnotationOrNull() ?: return null

    if (isExtensionProperty()) {
        reportParentOptionalExtensionProperty(this)
        return null
    }
    if (isAccessibleFromGeneratedAccessor()) {
        return toAccessibleContributionOrReport(annotation)
    }
    logger.reportParentOptionalInaccessibleProperty(this)
    return null
}

/** The part of [toContributionOrReport] for a property the generated accessor can read. */
context(logger: KSPLogger)
private fun KSPropertyDeclaration.toAccessibleContributionOrReport(annotation: KSAnnotation): ParentOptionalContribution? {
    val child = parentDeclaration as? KSClassDeclaration
    val sealedAncestors = child?.collectSealedAncestors().orEmpty()
    if (child == null || sealedAncestors.isEmpty()) {
        logger.reportParentOptionalNoSealedParent(this)
        return null
    }

    val inaccessibleClass = child.firstInaccessibleClassOrNull()
    if (inaccessibleClass != null) {
        logger.reportParentOptionalInaccessibleChild(
            property = this,
            inaccessibleClass = inaccessibleClass,
        )
        return null
    }

    val generateSourceAnnotation =
        ParentOptionalSourceAnnotation(
            annotation = annotation,
            annotatedDeclaration = this,
        )
    return ParentOptionalContribution(
        // Ownership rule: an ancestor annotated with @ChildOptionals generates (and merges)
        // its own accessors, so the @ParentOptional feature must not emit a duplicate.
        parents = sealedAncestors.filter { it.annotationsOf(ChildOptionals::class).none() },
        accessorName = generateSourceAnnotation.accessorName,
        entry =
            ParentOptionalEntry(
                child = child,
                property = this,
                sourceAnnotation = generateSourceAnnotation,
            ),
    )
}

private fun List<ParentOptionalContribution>.groupByParent(): Collection<ParentAccessorGroup> {
    val groups = LinkedHashMap<String, ParentAccessorGroup>()
    forEach { contribution ->
        contribution.parents.forEach { parent ->
            groups
                .getOrPut(parent.fullName) { ParentAccessorGroup(parent) }
                .entriesByAccessorName
                .getOrPut(contribution.accessorName) { mutableListOf() }
                .add(contribution.entry)
        }
    }
    return groups.values
}

context(
    processContext: ProcessContext,
    options: CreamOptions,
    logger: KSPLogger,
)
private fun writeParentOptionalFile(group: ParentAccessorGroup) {
    val parent = group.parent
    val children =
        group.entriesByAccessorName.values
            .flatten()
            .map { it.child }
    val sourceFiles = (listOf(parent) + children).mapNotNull { it.containingFile }.distinct()

    processContext.codeGenerator.createNewKotlinFile(
        dependencies =
            Dependencies(
                aggregating = true,
                *sourceFiles.toTypedArray(),
            ),
        packageName = parent.packageName,
        fileName = "ParentOptional__${parent.underPackageName}",
    ) { appender ->
        group.entriesByAccessorName.forEach { (accessorName, entries) ->
            appender.appendParentOptionalAccessor(
                spec =
                    ParentOptionalAccessorSpec(
                        parent = parent,
                        accessorName = accessorName,
                        entries = entries,
                    ),
                omitPackages = omitPackagesFor(parent.packageName),
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Diagnostic helpers — each encapsulates one user-misuse error so call sites
// stay concise and the message text lives in exactly one place.
// ---------------------------------------------------------------------------

private fun KSPLogger.reportParentOptionalNotAProperty(annotated: KSAnnotated) {
    reportCreamError(
        exception =
            InvalidCreamUsageException(
                message = "@$annotationName must be applied to a property of a class in a sealed hierarchy.",
                solution = "Apply @$annotationName to a `val` / `var` declared by a sealed type's subclass.",
            ),
        ksNode = annotated,
    )
}

private fun KSPLogger.reportParentOptionalInaccessibleProperty(property: KSPropertyDeclaration) {
    val displayName = property.qualifiedName?.asString() ?: property.simpleName.asString()
    reportCreamError(
        exception =
            InvalidCreamUsageException(
                message =
                    "@$annotationName property $displayName must be public or internal: the generated " +
                        "top-level accessor cannot read a ${property.getVisibility().name.lowercase()} property.",
                solution = "Make $displayName public or internal, or remove @$annotationName from it.",
            ),
        ksNode = property,
    )
}

private fun KSPLogger.reportParentOptionalInaccessibleChild(
    property: KSPropertyDeclaration,
    inaccessibleClass: KSClassDeclaration,
) {
    val displayName = property.qualifiedName?.asString() ?: property.simpleName.asString()
    val className = inaccessibleClass.qualifiedName?.asString() ?: inaccessibleClass.simpleName.asString()
    reportCreamError(
        exception =
            InvalidCreamUsageException(
                message =
                    "@$annotationName property $displayName is declared by a class the generated " +
                        "accessor cannot reference: $className is " +
                        "${inaccessibleClass.getVisibility().name.lowercase()}, so the generated " +
                        "`is` check would not compile.",
                solution = "Make $className public or internal, or remove @$annotationName from $displayName.",
            ),
        ksNode = property,
    )
}

private fun KSPLogger.reportParentOptionalNoSealedParent(property: KSPropertyDeclaration) {
    val displayName = property.qualifiedName?.asString() ?: property.simpleName.asString()
    reportCreamError(
        exception =
            InvalidCreamUsageException(
                message =
                    "@$annotationName property $displayName has no sealed parent type: its enclosing class " +
                        "does not (transitively) implement any sealed class/interface, so there is no " +
                        "receiver to generate the accessor on.",
                solution = "Make the enclosing class part of a sealed hierarchy, or remove @$annotationName.",
            ),
        ksNode = property,
    )
}
