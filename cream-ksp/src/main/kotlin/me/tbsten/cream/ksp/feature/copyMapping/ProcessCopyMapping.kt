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
import me.tbsten.cream.ksp.core.common.isValid
import me.tbsten.cream.ksp.core.common.omitPackagesFor
import me.tbsten.cream.ksp.core.common.reportCreamError
import me.tbsten.cream.ksp.core.common.resolveClassDeclarationOrReport
import me.tbsten.cream.ksp.core.common.underPackageName
import me.tbsten.cream.ksp.core.common.validateFunName
import me.tbsten.cream.ksp.core.common.warnIfMappingExcludesHaveNoEffect
import me.tbsten.cream.ksp.core.copyFun.appendCopyFunction
import me.tbsten.cream.ksp.core.error.InvalidCreamUsageException
import me.tbsten.cream.ksp.util.ksp.getArgument
import me.tbsten.cream.ksp.util.ksp.isSealed
import me.tbsten.cream.ksp.util.with

private val annotationName: String = CopyMapping::class.java.simpleName

/**
 * Data class to hold CopyMapping annotation information
 *
 * @property sourceClass The source class for the mapping
 * @property targetClass The target class for the mapping
 * @property canReverse Whether bidirectional mapping is enabled
 * @property rawAnnotation Raw annotation this mapping was parsed from; GSA derives KDoc / funName /
 *   property mappings from it.
 */
private data class CopyMappingInfo(
    val sourceClass: KSClassDeclaration,
    val targetClass: KSClassDeclaration,
    val canReverse: Boolean,
    val rawAnnotation: KSAnnotation,
)

/**
 * Parse one `@CopyMapping` annotation into a [CopyMappingInfo]. On any user-misuse error (missing
 * `source` / `target`, or a `source` / `target` that cannot be resolved to a class), reports a
 * clean positioned `COMPILATION_ERROR` via [logger] (anchored at [annotatedDeclaration]) and
 * returns `null` so the caller can skip the whole declaration without crashing KSP.
 */
private fun parseCopyMapping(
    annotation: KSAnnotation,
    annotatedDeclaration: KSClassDeclaration,
    logger: KSPLogger,
): CopyMappingInfo? {
    val sourceType =
        annotation.getArgument(CopyMapping::source)
            ?: run {
                logger.reportCopyMappingMissingSource(annotatedDeclaration)
                return null
            }

    val targetType =
        annotation.getArgument(CopyMapping::target)
            ?: run {
                logger.reportCopyMappingMissingTarget(annotatedDeclaration)
                return null
            }

    val canReverse =
        annotation.getArgument(CopyMapping::canReverse)
            ?: false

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

    return CopyMappingInfo(
        sourceClass = sourceClass,
        targetClass = targetClass,
        canReverse = canReverse,
        rawAnnotation = annotation,
    )
}

context(processContext: ProcessContext)
internal fun processCopyMapping(): List<KSAnnotated> =
    with(
        a = processContext.logger,
        b = processContext.options,
    ) {
        val (copyMappingTargets, invalidCopyMappingTargets) =
            processContext.resolver
                .getSymbolsWithAnnotation(
                    annotationName = CopyMapping::class.fullName,
                ).partition { it.validate() }

        copyMappingTargets.forEach { target ->
            val annotatedDeclaration =
                target.asClassDeclarationOrReport(annotationName) ?: return@forEach

            // Extract all CopyMapping annotations from the target. A malformed annotation reports a
            // clean diagnostic and yields null; skip the whole declaration so no partial file is emitted.
            val rawAnnotations = target.annotationsOf(CopyMapping::class).toList()
            val parsedMappings =
                rawAnnotations.map { rawAnnotation ->
                    parseCopyMapping(
                        annotation = rawAnnotation,
                        annotatedDeclaration = annotatedDeclaration,
                        logger = processContext.logger,
                    )
                }
            if (parsedMappings.any { it == null }) return@forEach
            val copyMappings = parsedMappings.filterNotNull()

            // Fail fast (before opening any output file) when a plain-literal funName would
            // produce more than one colliding function. Mirrors CopyTo/CopyFrom, which guard before
            // createNewKotlinFile so a rejected funName never leaves a partial generated file.
            val allFunNamesOk =
                copyMappings.all { mapping ->
                    CopyMappingSourceAnnotation(annotation = mapping.rawAnnotation)
                        .validateFunName(
                            generatesMultipleFunctions = mapping.canReverse || mapping.targetClass.isSealed(),
                            declarationFullName = annotatedDeclaration.fullName,
                            ksNode = annotatedDeclaration,
                        ).isValid
                }
            if (!allFunNamesOk) return@forEach

            // The `excludes` no-effect warning is evaluated once per mapping annotation across
            // BOTH directions (not per generated function): a `canReverse` reverse pass or a
            // sealed target's per-leaf fan-out must not duplicate it, and the message must name
            // the entry as the user wrote it, never its Map-translated reverse spelling.
            copyMappings.forEach { mapping ->
                val forward = CopyMappingSourceAnnotation(annotation = mapping.rawAnnotation)
                val directions =
                    buildList {
                        add(
                            MappingExcludesDirection(
                                sources = listOf(mapping.sourceClass),
                                targetClass = mapping.targetClass,
                                generateSourceAnnotation = forward,
                                findMappedSourceProperty = forward.findMappedSourceProperty,
                                excludeNames = forward.excludes,
                            ),
                        )
                        if (mapping.canReverse) {
                            val reverse =
                                CopyMappingSourceAnnotation(
                                    annotation = mapping.rawAnnotation,
                                    reversed = true,
                                )
                            add(
                                MappingExcludesDirection(
                                    sources = listOf(mapping.targetClass),
                                    targetClass = mapping.sourceClass,
                                    generateSourceAnnotation = reverse,
                                    findMappedSourceProperty = reverse.findMappedSourceProperty,
                                    excludeNames = reverse.excludes,
                                ),
                            )
                        }
                    }
                warnIfMappingExcludesHaveNoEffect(
                    originalExcludes = forward.excludes,
                    directions = directions,
                    logger = processContext.logger,
                )
            }

            val mappingPackage = annotatedDeclaration.packageName
            val omitPackages = omitPackagesFor(mappingPackage)

            // Depend on every referenced source/target file plus the holder so incremental
            // processing re-runs whenever any of them changes.
            val dependencyFiles =
                (
                    copyMappings.flatMap {
                        listOfNotNull(
                            it.sourceClass.containingFile,
                            it.targetClass.containingFile,
                        )
                    } + listOfNotNull(annotatedDeclaration.containingFile)
                ).distinct()

            processContext.codeGenerator.createNewKotlinFile(
                dependencies =
                    Dependencies(
                        aggregating = true,
                        *dependencyFiles.toTypedArray(),
                    ),
                packageName = mappingPackage,
                fileName = "CopyMapping__${annotatedDeclaration.underPackageName}",
            ) {
                copyMappings.forEach { mapping ->
                    val forward = CopyMappingSourceAnnotation(annotation = mapping.rawAnnotation)
                    it.appendCopyFunction(
                        source = mapping.sourceClass,
                        target = mapping.targetClass,
                        generateSourceAnnotation = forward,
                        findMappedSourceProperty = forward.findMappedSourceProperty,
                        isExcluded = forward.isExcluded,
                        skipsObjectTarget = forward.skipsObjectTarget(processContext.options.notCopyToObject),
                        omitPackages = omitPackages,
                    )

                    if (mapping.canReverse) {
                        // The reverse function shares the same annotation; `reversed` swaps
                        // each (source -> target) property mapping for this direction.
                        val reverse =
                            CopyMappingSourceAnnotation(
                                annotation = mapping.rawAnnotation,
                                reversed = true,
                            )
                        it.appendCopyFunction(
                            source = mapping.targetClass,
                            target = mapping.sourceClass,
                            generateSourceAnnotation = reverse,
                            findMappedSourceProperty = reverse.findMappedSourceProperty,
                            isExcluded = reverse.isExcluded,
                            skipsObjectTarget = reverse.skipsObjectTarget(processContext.options.notCopyToObject),
                            omitPackages = omitPackages,
                        )
                    }
                }
            }
        }

        return invalidCopyMappingTargets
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
