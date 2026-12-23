package me.tbsten.cream.ksp.feature.combineTo

import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSAnnotation
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSDeclaration
import com.google.devtools.ksp.validate
import me.tbsten.cream.CombineTo
import me.tbsten.cream.ksp.ProcessContext
import me.tbsten.cream.ksp.core.combineFun.appendCombineToFunction
import me.tbsten.cream.ksp.core.common.CombineToSourceAnnotation
import me.tbsten.cream.ksp.core.common.annotationsOf
import me.tbsten.cream.ksp.core.common.asDeclarationOrReport
import me.tbsten.cream.ksp.core.common.createNewKotlinFile
import me.tbsten.cream.ksp.core.common.fullName
import me.tbsten.cream.ksp.core.common.omitPackagesFor
import me.tbsten.cream.ksp.core.common.onInvalid
import me.tbsten.cream.ksp.core.common.reportCreamError
import me.tbsten.cream.ksp.core.common.resolveClassDeclarationOrReport
import me.tbsten.cream.ksp.core.common.resolveClassListOrReport
import me.tbsten.cream.ksp.core.common.underPackageName
import me.tbsten.cream.ksp.core.common.validateFunName
import me.tbsten.cream.ksp.core.common.warnIfSourceExcludeHasNoEffect
import me.tbsten.cream.ksp.core.error.InvalidCreamUsageException
import me.tbsten.cream.ksp.options.CreamOptions
import me.tbsten.cream.ksp.util.ksp.containingFileOrThrow
import me.tbsten.cream.ksp.util.with

private val annotationName: String = CombineTo::class.java.simpleName

/** One valid `@CombineTo`: [sourceClass] is combined into each of [targetClasses]. */
private data class CombineToSource(
    /** The annotated declaration itself, which is a typealias of [sourceClass] when one is annotated. */
    val declaration: KSDeclaration,
    val sourceClass: KSClassDeclaration,
    val targetClasses: List<KSClassDeclaration>,
    val generateSourceAnnotation: CombineToSourceAnnotation,
)

context(processContext: ProcessContext)
internal fun processCombineTo(): List<KSAnnotated> {
    val (annotatedSymbols, invalidSymbols) =
        processContext.resolver
            .getSymbolsWithAnnotation(annotationName = CombineTo::class.fullName)
            .partition { it.validate() }

    with(
        a = processContext.logger,
        b = processContext.options,
    ) {
        annotatedSymbols
            .mapNotNull { it.toCombineToSourceOrReport() }
            .groupByTargetClass()
            .forEach { (targetClass, sources) ->
                sources.forEach { primarySource ->
                    writeCombineToFile(
                        primarySource = primarySource,
                        otherSources = sources.filter { it.declaration != primarySource.declaration },
                        targetClass = targetClass,
                    )
                }
            }
    }

    return invalidSymbols
}

/**
 * Parse this annotated symbol into a [CombineToSource]. On any user-misuse error, reports a clean
 * positioned `COMPILATION_ERROR` and returns `null` so the caller can skip the source without
 * leaving a partial file behind.
 */
context(
    options: CreamOptions,
    logger: KSPLogger,
)
private fun KSAnnotated.toCombineToSourceOrReport(): CombineToSource? {
    val sourceDeclaration = asDeclarationOrReport(annotationName) ?: return null
    val sourceClass =
        sourceDeclaration.resolveClassDeclarationOrReport(
            annotationName = annotationName,
            logger = logger,
        ) ?: return null

    val combineToAnnotations = annotationsOf(CombineTo::class)

    val targetClasses =
        combineToAnnotations.resolveDistinctTargetsOrReport(
            sourceDeclaration = sourceDeclaration,
            sourceClass = sourceClass,
        ) ?: return null

    val combineToAnnotation = combineToAnnotations.firstOrNull() ?: return null
    val generateSourceAnnotation = CombineToSourceAnnotation(annotation = combineToAnnotation)
    generateSourceAnnotation
        .validateFunName(
            generatesMultipleFunctions = 1 < targetClasses.size,
            declarationFullName = sourceClass.fullName,
            ksNode = sourceDeclaration,
        ).onInvalid { return null }

    warnIneffectiveCombineToExcludes(
        sourceClass = sourceClass,
        targetClasses = targetClasses,
        generateSourceAnnotation = generateSourceAnnotation,
    )

    return CombineToSource(
        declaration = sourceDeclaration,
        sourceClass = sourceClass,
        targetClasses = targetClasses,
        generateSourceAnnotation = generateSourceAnnotation,
    )
}

/**
 * The classes named by `CombineTo.targets`, or `null` after reporting why they cannot be used.
 *
 * `@CombineTo` is NOT `@Repeatable`: it lists its targets in a single `vararg targets`. Listing the
 * same target twice (`@CombineTo(Foo::class, Foo::class)`) is an unambiguous user mistake — cream
 * would write the same generated file twice and crash with a FileAlreadyExistsException (a KSP
 * INTERNAL_ERROR). It is rejected up front with a clean positioned diagnostic (issue #101); the
 * source declaration carries the file/line for IDE navigation.
 */
context(logger: KSPLogger)
private fun Sequence<KSAnnotation>.resolveDistinctTargetsOrReport(
    sourceDeclaration: KSDeclaration,
    sourceClass: KSClassDeclaration,
): List<KSClassDeclaration>? {
    val targetClasses =
        resolveClassListOrReport(
            argumentName = "targets",
            annotationSimpleName = annotationName,
            anchorDeclaration = sourceDeclaration,
        ) ?: return null

    val duplicateTargets =
        targetClasses
            .groupingBy { it }
            .eachCount()
            .filterValues { 1 < it }
            .keys
    if (duplicateTargets.isNotEmpty()) {
        logger.reportCombineToDuplicateTargets(
            sourceDeclaration = sourceDeclaration,
            sourceClass = sourceClass,
            duplicateTargets = duplicateTargets,
        )
        return null
    }

    return targetClasses
}

/**
 * Warn ONCE per source for `@CombineTo.Exclude` properties that match no parameter in ANY of this
 * source's target classes. Computed per source over the union of all targets rather than while
 * generating each (target, source) function — doing it there would duplicate the warning once per
 * target and falsely warn for a property matched in a sibling target.
 */
context(
    options: CreamOptions,
    logger: KSPLogger,
)
private fun warnIneffectiveCombineToExcludes(
    sourceClass: KSClassDeclaration,
    targetClasses: List<KSClassDeclaration>,
    generateSourceAnnotation: CombineToSourceAnnotation,
) {
    val allTargetParams = targetClasses.flatMap { it.primaryConstructor?.parameters.orEmpty() }
    sourceClass.getAllProperties().forEach { prop ->
        prop.warnIfSourceExcludeHasNoEffect(
            targetParameters = allTargetParams,
            source = sourceClass,
            generateSourceAnnotation = generateSourceAnnotation,
            findMappedSourceProperty = generateSourceAnnotation.findMappedSourceProperty,
            logger = logger,
        )
    }
}

private fun List<CombineToSource>.groupByTargetClass(): Map<KSClassDeclaration, List<CombineToSource>> {
    val sourcesByTargetClass = mutableMapOf<KSClassDeclaration, MutableList<CombineToSource>>()
    forEach { source ->
        source.targetClasses.forEach { targetClass ->
            sourcesByTargetClass.getOrPut(targetClass) { mutableListOf() } += source
        }
    }
    return sourcesByTargetClass
}

context(
    processContext: ProcessContext,
    options: CreamOptions,
    logger: KSPLogger,
)
private fun writeCombineToFile(
    primarySource: CombineToSource,
    otherSources: List<CombineToSource>,
    targetClass: KSClassDeclaration,
) {
    val sourceClass = primarySource.sourceClass
    val generateSourceAnnotation = primarySource.generateSourceAnnotation

    processContext.codeGenerator.createNewKotlinFile(
        dependencies =
            Dependencies(
                aggregating = true,
                primarySource.declaration.containingFileOrThrow(),
            ),
        packageName = sourceClass.packageName,
        fileName = "CombineTo__${sourceClass.underPackageName}__${targetClass.underPackageName}",
    ) { appender ->
        appender.appendCombineToFunction(
            primarySource = sourceClass,
            otherSources = otherSources.map { it.sourceClass },
            target = targetClass,
            generateSourceAnnotation = generateSourceAnnotation,
            findMappedSourceProperty = generateSourceAnnotation.findMappedSourceProperty,
            isExcluded = generateSourceAnnotation.isExcluded,
            skipsObjectTarget = generateSourceAnnotation.skipsObjectTarget(options.notCopyToObject),
            omitPackages = omitPackagesFor(sourceClass.packageName),
        )
    }
}

// ---------------------------------------------------------------------------
// Diagnostic helpers
// ---------------------------------------------------------------------------

private fun KSPLogger.reportCombineToDuplicateTargets(
    sourceDeclaration: KSDeclaration,
    sourceClass: KSClassDeclaration,
    duplicateTargets: Set<KSClassDeclaration>,
) {
    val duplicateNames = duplicateTargets.joinToString { it.fullName }
    reportCreamError(
        exception =
            InvalidCreamUsageException(
                message = "Duplicate target $duplicateNames in @$annotationName of ${sourceClass.fullName}.",
                solution = "Remove the duplicate target from @$annotationName (list each target at most once).",
            ),
        ksNode = sourceDeclaration,
    )
}
