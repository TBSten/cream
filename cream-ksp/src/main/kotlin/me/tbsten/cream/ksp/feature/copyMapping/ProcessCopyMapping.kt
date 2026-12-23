package me.tbsten.cream.ksp.feature.copyMapping

import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSAnnotation
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.google.devtools.ksp.validate
import me.tbsten.cream.CopyMapping
import me.tbsten.cream.ksp.ProcessContext
import me.tbsten.cream.ksp.core.common.CopyMappingSourceAnnotation
import me.tbsten.cream.ksp.core.common.MappingExcludesDirection
import me.tbsten.cream.ksp.core.common.annotationsOf
import me.tbsten.cream.ksp.core.common.asClassDeclarationOrReport
import me.tbsten.cream.ksp.core.common.createNewKotlinFile
import me.tbsten.cream.ksp.core.common.fullName
import me.tbsten.cream.ksp.core.common.omitPackagesFor
import me.tbsten.cream.ksp.core.common.onInvalid
import me.tbsten.cream.ksp.core.common.reportCreamError
import me.tbsten.cream.ksp.core.common.resolveClassDeclarationOrReport
import me.tbsten.cream.ksp.core.common.underPackageName
import me.tbsten.cream.ksp.core.common.validateFunName
import me.tbsten.cream.ksp.core.common.warnIfMappingExcludesHaveNoEffect
import me.tbsten.cream.ksp.core.copyFun.appendCopyFunction
import me.tbsten.cream.ksp.core.error.InvalidCreamUsageException
import me.tbsten.cream.ksp.options.CreamOptions
import me.tbsten.cream.ksp.util.ksp.getArgument
import me.tbsten.cream.ksp.util.ksp.isSealed
import me.tbsten.cream.ksp.util.with

private val annotationName: String = CopyMapping::class.java.simpleName

/** One valid `@CopyMapping`. */
private data class CopyMappingInfo(
    val forward: CopyMappingDirection,
    /** The opposite direction, or `null` unless `canReverse` is on. */
    val reverse: CopyMappingDirection?,
) {
    val directions: List<CopyMappingDirection>
        get() =
            listOfNotNull(
                forward,
                reverse,
            )
}

/** One direction of a `@CopyMapping`: a function copying [sourceClass] to [targetClass]. */
private data class CopyMappingDirection(
    val sourceClass: KSClassDeclaration,
    val targetClass: KSClassDeclaration,
    /** Derives KDoc / funName / property mappings from the raw annotation this mapping was parsed from. */
    val generateSourceAnnotation: CopyMappingSourceAnnotation,
)

context(processContext: ProcessContext)
internal fun processCopyMapping(): List<KSAnnotated> {
    val (annotatedSymbols, invalidSymbols) =
        processContext.resolver
            .getSymbolsWithAnnotation(annotationName = CopyMapping::class.fullName)
            .partition { it.validate() }

    with(
        a = processContext.logger,
        b = processContext.options,
    ) {
        annotatedSymbols.forEach { generateCopyMappingFunctions(annotated = it) }
    }

    return invalidSymbols
}

context(
    processContext: ProcessContext,
    options: CreamOptions,
    logger: KSPLogger,
)
private fun generateCopyMappingFunctions(annotated: KSAnnotated) {
    val annotatedDeclaration = annotated.asClassDeclarationOrReport(annotationName) ?: return

    // A malformed annotation reports a clean diagnostic and yields null; skip the whole
    // declaration so no partial file is emitted.
    val parsedMappings =
        annotated
            .annotationsOf(CopyMapping::class)
            .map { it.toCopyMappingInfoOrReport(annotatedDeclaration = annotatedDeclaration) }
            .toList()
    if (parsedMappings.any { it == null }) return
    val copyMappings = parsedMappings.filterNotNull()

    // Fail fast (before opening any output file) when a plain-literal funName would
    // produce more than one colliding function. Mirrors CopyTo/CopyFrom, which guard before
    // createNewKotlinFile so a rejected funName never leaves a partial generated file.
    copyMappings.forEach { mapping ->
        mapping.forward.generateSourceAnnotation
            .validateFunName(
                generatesMultipleFunctions = mapping.reverse != null || mapping.forward.targetClass.isSealed(),
                declarationFullName = annotatedDeclaration.fullName,
                ksNode = annotatedDeclaration,
            ).onInvalid { return }
    }

    copyMappings.forEach { warnIneffectiveCopyMappingExcludes(mapping = it) }

    writeCopyMappingFile(
        annotatedDeclaration = annotatedDeclaration,
        copyMappings = copyMappings,
    )
}

/**
 * Parse this `@CopyMapping` annotation into a [CopyMappingInfo]. On any user-misuse error (missing
 * `source` / `target`, or a `source` / `target` that cannot be resolved to a class), reports a
 * clean positioned `COMPILATION_ERROR` (anchored at [annotatedDeclaration]) and returns `null` so
 * the caller can skip the whole declaration without crashing KSP.
 */
context(logger: KSPLogger)
private fun KSAnnotation.toCopyMappingInfoOrReport(annotatedDeclaration: KSClassDeclaration): CopyMappingInfo? {
    val sourceType =
        getArgument(CopyMapping::source)
            ?: run {
                logger.reportCopyMappingMissingSource(annotatedDeclaration)
                return null
            }

    val targetType =
        getArgument(CopyMapping::target)
            ?: run {
                logger.reportCopyMappingMissingTarget(annotatedDeclaration)
                return null
            }

    val sourceClass =
        sourceType.declaration.resolveClassDeclarationOrReport(
            annotationName = annotationName,
            logger = logger,
            context = "Specified in @$annotationName.source",
            ksNode = annotatedDeclaration,
        ) ?: return null

    val targetClass =
        targetType.declaration.resolveClassDeclarationOrReport(
            annotationName = annotationName,
            logger = logger,
            context = "Specified in @$annotationName.target",
            ksNode = annotatedDeclaration,
        ) ?: return null

    return toCopyMappingInfo(
        sourceClass = sourceClass,
        targetClass = targetClass,
    )
}

private fun KSAnnotation.toCopyMappingInfo(
    sourceClass: KSClassDeclaration,
    targetClass: KSClassDeclaration,
): CopyMappingInfo {
    val canReverse = getArgument(CopyMapping::canReverse) ?: false
    return CopyMappingInfo(
        forward =
            CopyMappingDirection(
                sourceClass = sourceClass,
                targetClass = targetClass,
                generateSourceAnnotation = CopyMappingSourceAnnotation(annotation = this),
            ),
        reverse =
            if (canReverse) {
                CopyMappingDirection(
                    sourceClass = targetClass,
                    targetClass = sourceClass,
                    // The reverse function shares the same annotation; `reversed` swaps
                    // each (source -> target) property mapping for this direction.
                    generateSourceAnnotation =
                        CopyMappingSourceAnnotation(
                            annotation = this,
                            reversed = true,
                        ),
                )
            } else {
                null
            },
    )
}

/**
 * The `excludes` no-effect warning is evaluated once per mapping annotation across BOTH directions
 * (not per generated function): a `canReverse` reverse pass or a sealed target's per-leaf fan-out
 * must not duplicate it, and the message must name the entry as the user wrote it, never its
 * Map-translated reverse spelling.
 */
context(logger: KSPLogger)
private fun warnIneffectiveCopyMappingExcludes(mapping: CopyMappingInfo) {
    warnIfMappingExcludesHaveNoEffect(
        originalExcludes = mapping.forward.generateSourceAnnotation.excludes,
        directions =
            mapping.directions.map { direction ->
                val generateSourceAnnotation = direction.generateSourceAnnotation
                MappingExcludesDirection(
                    sources = listOf(direction.sourceClass),
                    targetClass = direction.targetClass,
                    generateSourceAnnotation = generateSourceAnnotation,
                    findMappedSourceProperty = generateSourceAnnotation.findMappedSourceProperty,
                    excludeNames = generateSourceAnnotation.excludes,
                )
            },
        logger = logger,
    )
}

context(
    processContext: ProcessContext,
    options: CreamOptions,
    logger: KSPLogger,
)
private fun writeCopyMappingFile(
    annotatedDeclaration: KSClassDeclaration,
    copyMappings: List<CopyMappingInfo>,
) {
    // Depend on every referenced source/target file plus the holder so incremental
    // processing re-runs whenever any of them changes.
    val mappedClasses =
        copyMappings.map { it.forward }.flatMap { direction ->
            listOf(
                direction.sourceClass,
                direction.targetClass,
            )
        }
    val referencedClasses = mappedClasses + annotatedDeclaration
    val dependencyFiles = referencedClasses.mapNotNull { it.containingFile }.distinct()

    processContext.codeGenerator.createNewKotlinFile(
        dependencies =
            Dependencies(
                aggregating = true,
                *dependencyFiles.toTypedArray(),
            ),
        packageName = annotatedDeclaration.packageName,
        fileName = "CopyMapping__${annotatedDeclaration.underPackageName}",
    ) { appender ->
        copyMappings.flatMap { it.directions }.forEach { direction ->
            val generateSourceAnnotation = direction.generateSourceAnnotation
            appender.appendCopyFunction(
                source = direction.sourceClass,
                target = direction.targetClass,
                generateSourceAnnotation = generateSourceAnnotation,
                findMappedSourceProperty = generateSourceAnnotation.findMappedSourceProperty,
                isExcluded = generateSourceAnnotation.isExcluded,
                skipsObjectTarget = generateSourceAnnotation.skipsObjectTarget(options.notCopyToObject),
                omitPackages = omitPackagesFor(annotatedDeclaration.packageName),
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Diagnostic helpers
// ---------------------------------------------------------------------------

private fun KSPLogger.reportCopyMappingMissingSource(annotatedDeclaration: KSClassDeclaration) {
    reportCreamError(
        exception =
            InvalidCreamUsageException(
                message = "source parameter is required in @$annotationName",
                solution = "Specify source class in @$annotationName",
            ),
        ksNode = annotatedDeclaration,
    )
}

private fun KSPLogger.reportCopyMappingMissingTarget(annotatedDeclaration: KSClassDeclaration) {
    reportCreamError(
        exception =
            InvalidCreamUsageException(
                message = "target parameter is required in @$annotationName",
                solution = "Specify target class in @$annotationName",
            ),
        ksNode = annotatedDeclaration,
    )
}
