package me.tbsten.cream.ksp.feature.childOptionals

import com.google.devtools.ksp.getDeclaredProperties
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSFunctionDeclaration
import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.google.devtools.ksp.symbol.KSValueParameter
import com.google.devtools.ksp.validate
import me.tbsten.cream.ChildOptionals
import me.tbsten.cream.ksp.ProcessContext
import me.tbsten.cream.ksp.core.common.ChildOptionalsSourceAnnotation
import me.tbsten.cream.ksp.core.common.annotationsOf
import me.tbsten.cream.ksp.core.common.createNewKotlinFile
import me.tbsten.cream.ksp.core.common.fullName
import me.tbsten.cream.ksp.core.common.omitPackagesFor
import me.tbsten.cream.ksp.core.common.underPackageName
import me.tbsten.cream.ksp.core.parentOptional.ParentOptionalAccessorSpec
import me.tbsten.cream.ksp.core.parentOptional.ParentOptionalEntry
import me.tbsten.cream.ksp.core.parentOptional.appendParentOptionalAccessor
import me.tbsten.cream.ksp.core.parentOptional.parentOptionalAnnotationOrNull
import me.tbsten.cream.ksp.options.CreamOptions
import me.tbsten.cream.ksp.util.ksp.isSealed
import me.tbsten.cream.ksp.util.with

context(processContext: ProcessContext)
internal fun processChildOptionals(): List<KSAnnotated> {
    val (annotatedSymbols, invalidSymbols) =
        processContext.resolver
            .getSymbolsWithAnnotation(annotationName = ChildOptionals::class.fullName)
            .partition { it.validate() }

    with(
        a = processContext.logger,
        b = processContext.options,
    ) {
        // Qualified names of the properties whose @ChildOptionals.Exclude actually dropped a
        // contribution, so the no-effect pass at the end stays quiet for them.
        val effectiveExcludes = mutableSetOf<String>()

        annotatedSymbols.forEach { annotated ->
            generateChildOptionalsAccessors(
                annotated = annotated,
                effectiveExcludes = effectiveExcludes,
            )
        }
        warnIneffectiveChildOptionalsExcludes(effectiveExcludes)
    }

    return invalidSymbols
}

context(
    processContext: ProcessContext,
    options: CreamOptions,
    logger: KSPLogger,
)
private fun generateChildOptionalsAccessors(
    annotated: KSAnnotated,
    effectiveExcludes: MutableSet<String>,
) {
    val parent = annotated.asSealedClassOrReport() ?: return

    // Raw KSAnnotation, not a getAnnotationsByType proxy — see GenerateSourceAnnotation.
    val childOptionalsAnnotation = parent.annotationsOf(ChildOptionals::class).firstOrNull() ?: return

    val (excluded, contributions) =
        parent
            .collectContributions(sweep = ChildOptionalsSourceAnnotation(annotation = childOptionalsAnnotation))
            .partition { it.isExcluded }
    effectiveExcludes +=
        excluded.mapNotNull {
            it.entry.property.qualifiedName
                ?.asString()
        }

    writeChildOptionalsFile(
        parent = parent,
        entriesByAccessorName =
            contributions.groupBy(
                keySelector = { it.accessorName },
                valueTransform = { it.entry },
            ),
    )
}

/** This symbol as the sealed type `@ChildOptionals` requires; reports an error and returns `null` for anything else. */
context(logger: KSPLogger)
private fun KSAnnotated.asSealedClassOrReport(): KSClassDeclaration? =
    when {
        this is KSClassDeclaration && isSealed() -> this
        this is KSClassDeclaration -> {
            logger.reportChildOptionalsNotSealed(this)
            null
        }
        else -> {
            logger.reportChildOptionalsNotADeclaration(this)
            null
        }
    }

context(
    processContext: ProcessContext,
    options: CreamOptions,
    logger: KSPLogger,
)
private fun writeChildOptionalsFile(
    parent: KSClassDeclaration,
    entriesByAccessorName: Map<String, List<ParentOptionalEntry>>,
) {
    val children = entriesByAccessorName.values.flatten().map { it.child }
    val sourceFiles = (listOf(parent) + children).mapNotNull { it.containingFile }.distinct()

    processContext.codeGenerator.createNewKotlinFile(
        dependencies =
            Dependencies(
                aggregating = true,
                *sourceFiles.toTypedArray(),
            ),
        packageName = parent.packageName,
        fileName = "ChildOptionals__${parent.underPackageName}",
    ) { appender ->
        entriesByAccessorName.forEach { (accessorName, entries) ->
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

/**
 * Warn for each `@ChildOptionals.Exclude` that never removed a contribution (it is not in
 * [effectiveExcludes]): not under a `@ChildOptionals` parent, or on a property the sweep would have
 * skipped anyway. One that is ALSO `@ParentOptional` is generated regardless, so its exclude is
 * ignored by design.
 */
context(
    processContext: ProcessContext,
    logger: KSPLogger,
)
private fun warnIneffectiveChildOptionalsExcludes(effectiveExcludes: Set<String>) {
    processContext.resolver
        .getSymbolsWithAnnotation(annotationName = ChildOptionals.Exclude::class.fullName)
        .mapNotNull { it.asChildOptionalsExcludedPropertyOrNull() }
        .distinctBy { it.qualifiedName?.asString() ?: it }
        .filter { it.parentOptionalAnnotationOrNull() == null }
        .filterNot { it.qualifiedName?.asString() in effectiveExcludes }
        .forEach { logger.warnChildOptionalsExcludeHasNoEffect(property = it) }
}

/**
 * The property an `@ChildOptionals.Exclude` opts out. The [KSValueParameter] branch covers a backend
 * that surfaces a primary-constructor `val`'s syntactic site, as `@ParentOptional` resolution does.
 */
private fun KSAnnotated.asChildOptionalsExcludedPropertyOrNull(): KSPropertyDeclaration? =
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
