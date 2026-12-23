package me.tbsten.cream.ksp.feature.combineMapping

import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.symbol.ClassKind
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSAnnotation
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.google.devtools.ksp.validate
import me.tbsten.cream.CombineMapping
import me.tbsten.cream.ksp.ProcessContext
import me.tbsten.cream.ksp.core.combineFun.appendCombineToFunction
import me.tbsten.cream.ksp.core.common.CombineMappingSourceAnnotation
import me.tbsten.cream.ksp.core.common.MappingExcludesDirection
import me.tbsten.cream.ksp.core.common.annotationsOf
import me.tbsten.cream.ksp.core.common.asClassDeclarationOrReport
import me.tbsten.cream.ksp.core.common.createNewKotlinFile
import me.tbsten.cream.ksp.core.common.fullName
import me.tbsten.cream.ksp.core.common.omitPackagesFor
import me.tbsten.cream.ksp.core.common.reportCreamError
import me.tbsten.cream.ksp.core.common.resolveClassDeclarationOrReport
import me.tbsten.cream.ksp.core.common.resolveToClassDeclaration
import me.tbsten.cream.ksp.core.common.underPackageName
import me.tbsten.cream.ksp.core.common.warnIfMappingExcludesHaveNoEffect
import me.tbsten.cream.ksp.core.error.InvalidCreamUsageException
import me.tbsten.cream.ksp.options.CreamOptions
import me.tbsten.cream.ksp.util.ksp.getArgument
import me.tbsten.cream.ksp.util.with

private val annotationName: String = CombineMapping::class.java.simpleName

/** One valid `@CombineMapping`: [sourceClasses] (at least 2) are combined into [targetClass]. */
private data class CombineMappingInfo(
    val sourceClasses: List<KSClassDeclaration>,
    val targetClass: KSClassDeclaration,
    /** Derives KDoc / funName / property mappings from the raw annotation this mapping was parsed from. */
    val generateSourceAnnotation: CombineMappingSourceAnnotation,
)

context(processContext: ProcessContext)
internal fun processCombineMapping(): List<KSAnnotated> {
    val (annotatedSymbols, invalidSymbols) =
        processContext.resolver
            .getSymbolsWithAnnotation(annotationName = CombineMapping::class.fullName)
            .partition { it.validate() }

    with(
        a = processContext.logger,
        b = processContext.options,
    ) {
        annotatedSymbols.forEach { generateCombineMappingFunctions(annotated = it) }
    }

    return invalidSymbols
}

context(
    processContext: ProcessContext,
    options: CreamOptions,
    logger: KSPLogger,
)
private fun generateCombineMappingFunctions(annotated: KSAnnotated) {
    val annotatedDeclaration = annotated.asClassDeclarationOrReport(annotationName) ?: return

    // A malformed annotation reports a clean diagnostic and yields null; skip the whole
    // declaration so no partial file is emitted.
    val parsedMappings =
        annotated
            .annotationsOf(CombineMapping::class)
            .map { it.toCombineMappingInfoOrReport(annotatedDeclaration = annotatedDeclaration) }
            .toList()
    if (parsedMappings.any { it == null }) return
    val combineMappings = parsedMappings.filterNotNull()

    combineMappings.forEach { warnIneffectiveCombineMappingExcludes(mapping = it) }

    writeCombineMappingFile(
        annotatedDeclaration = annotatedDeclaration,
        combineMappings = combineMappings,
    )
}

/**
 * Parse this `@CombineMapping` annotation into a [CombineMappingInfo]. On any user-misuse error
 * (missing `sources` / `target`, fewer than 2 sources, a non-class source, or a `target` that
 * cannot be resolved to a class), reports a clean positioned `COMPILATION_ERROR` (anchored at
 * [annotatedDeclaration]) and returns `null` so the caller can skip the whole declaration without
 * crashing KSP.
 */
context(logger: KSPLogger)
private fun KSAnnotation.toCombineMappingInfoOrReport(annotatedDeclaration: KSClassDeclaration): CombineMappingInfo? {
    val sources =
        getArgument(CombineMapping::sources)
            ?: run {
                logger.reportCombineMappingMissingSources(annotatedDeclaration)
                return null
            }

    val targetType =
        getArgument(CombineMapping::target)
            ?: run {
                logger.reportCombineMappingMissingTarget(annotatedDeclaration)
                return null
            }

    val sourceClasses =
        resolveSourceClassesOrReport(
            sources = sources,
            annotatedDeclaration = annotatedDeclaration,
        ) ?: return null

    val targetClass =
        targetType.declaration.resolveClassDeclarationOrReport(
            annotationName = annotationName,
            logger = logger,
            context = "Specified in @$annotationName.target",
            ksNode = annotatedDeclaration,
        ) ?: return null

    return CombineMappingInfo(
        sourceClasses = sourceClasses,
        targetClass = targetClass,
        generateSourceAnnotation = CombineMappingSourceAnnotation(annotation = this),
    )
}

/** The classes named by the `sources` argument; reports an error and returns `null` when they cannot be combined. */
context(logger: KSPLogger)
private fun resolveSourceClassesOrReport(
    sources: List<*>,
    annotatedDeclaration: KSClassDeclaration,
): List<KSClassDeclaration>? {
    val sourceClasses = sources.mapNotNull { (it as? KSType)?.declaration?.resolveToClassDeclaration() }

    if (sourceClasses.size < 2) {
        logger.reportCombineMappingInsufficientSources(
            annotatedDeclaration = annotatedDeclaration,
            actualCount = sourceClasses.size,
        )
        return null
    }

    val unsupportedSource = sourceClasses.firstOrNull { it.isUnsupportedSource }
    if (unsupportedSource != null) {
        logger.reportCombineMappingInvalidSourceKind(
            annotatedDeclaration = annotatedDeclaration,
            sourceClass = unsupportedSource,
        )
        return null
    }

    return sourceClasses
}

private val KSClassDeclaration.isUnsupportedSource: Boolean
    get() =
        when (classKind) {
            ClassKind.CLASS,
            ClassKind.ANNOTATION_CLASS,
            -> false
            ClassKind.INTERFACE,
            ClassKind.ENUM_CLASS,
            ClassKind.ENUM_ENTRY,
            ClassKind.OBJECT,
            -> true
        }

/**
 * The `excludes` no-effect warning is evaluated once per mapping annotation (not per generated
 * function) so a sealed target's fan-out cannot duplicate it.
 */
context(logger: KSPLogger)
private fun warnIneffectiveCombineMappingExcludes(mapping: CombineMappingInfo) {
    val generateSourceAnnotation = mapping.generateSourceAnnotation
    warnIfMappingExcludesHaveNoEffect(
        originalExcludes = generateSourceAnnotation.excludes,
        directions =
            listOf(
                MappingExcludesDirection(
                    sources = mapping.sourceClasses,
                    targetClass = mapping.targetClass,
                    generateSourceAnnotation = generateSourceAnnotation,
                    findMappedSourceProperty = generateSourceAnnotation.findMappedSourceProperty,
                    excludeNames = generateSourceAnnotation.excludes,
                ),
            ),
        logger = logger,
    )
}

context(
    processContext: ProcessContext,
    options: CreamOptions,
    logger: KSPLogger,
)
private fun writeCombineMappingFile(
    annotatedDeclaration: KSClassDeclaration,
    combineMappings: List<CombineMappingInfo>,
) {
    // Depend on every referenced source/target file plus the holder so incremental
    // processing re-runs whenever any of them changes.
    val referencedClasses = combineMappings.flatMap { it.sourceClasses + it.targetClass } + annotatedDeclaration
    val dependencyFiles = referencedClasses.mapNotNull { it.containingFile }.distinct()

    processContext.codeGenerator.createNewKotlinFile(
        dependencies =
            Dependencies(
                aggregating = true,
                *dependencyFiles.toTypedArray(),
            ),
        packageName = annotatedDeclaration.packageName,
        fileName = "CombineMapping__${annotatedDeclaration.underPackageName}",
    ) { appender ->
        combineMappings.forEach { mapping ->
            val primarySource = mapping.sourceClasses.firstOrNull() ?: return@forEach
            val generateSourceAnnotation = mapping.generateSourceAnnotation
            appender.appendCombineToFunction(
                primarySource = primarySource,
                otherSources = mapping.sourceClasses.drop(1),
                target = mapping.targetClass,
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

private fun KSPLogger.reportCombineMappingMissingSources(annotatedDeclaration: KSClassDeclaration) {
    reportCreamError(
        exception =
            InvalidCreamUsageException(
                message = "sources parameter is required in @$annotationName",
                solution = "Specify at least 2 source classes in @$annotationName",
            ),
        ksNode = annotatedDeclaration,
    )
}

private fun KSPLogger.reportCombineMappingMissingTarget(annotatedDeclaration: KSClassDeclaration) {
    reportCreamError(
        exception =
            InvalidCreamUsageException(
                message = "target parameter is required in @$annotationName",
                solution = "Specify target class in @$annotationName",
            ),
        ksNode = annotatedDeclaration,
    )
}

private fun KSPLogger.reportCombineMappingInsufficientSources(
    annotatedDeclaration: KSClassDeclaration,
    actualCount: Int,
) {
    reportCreamError(
        exception =
            InvalidCreamUsageException(
                message = "@$annotationName requires at least 2 source classes, but got $actualCount.",
                solution = "Specify at least 2 source classes in @$annotationName.sources",
            ),
        ksNode = annotatedDeclaration,
    )
}

private fun KSPLogger.reportCombineMappingInvalidSourceKind(
    annotatedDeclaration: KSClassDeclaration,
    sourceClass: KSClassDeclaration,
) {
    reportCreamError(
        exception =
            InvalidCreamUsageException(
                message = "${sourceClass.fullName} (Specified in @$annotationName.sources) must be a class.",
                solution = "Specify a class in @$annotationName.sources",
            ),
        ksNode = annotatedDeclaration,
    )
}
