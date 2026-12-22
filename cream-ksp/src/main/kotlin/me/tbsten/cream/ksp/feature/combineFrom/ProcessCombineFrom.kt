package me.tbsten.cream.ksp.feature.combineFrom

import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSAnnotation
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSDeclaration
import com.google.devtools.ksp.validate
import me.tbsten.cream.CombineFrom
import me.tbsten.cream.ksp.ProcessContext
import me.tbsten.cream.ksp.core.combineFun.appendCombineToFunction
import me.tbsten.cream.ksp.core.common.CombineFromSourceAnnotation
import me.tbsten.cream.ksp.core.common.annotationsOf
import me.tbsten.cream.ksp.core.common.asDeclarationOrReport
import me.tbsten.cream.ksp.core.common.createNewKotlinFile
import me.tbsten.cream.ksp.core.common.fullName
import me.tbsten.cream.ksp.core.common.funNameTemplate
import me.tbsten.cream.ksp.core.common.omitPackagesFor
import me.tbsten.cream.ksp.core.common.reportCreamError
import me.tbsten.cream.ksp.core.common.resolveClassDeclarationOrReport
import me.tbsten.cream.ksp.core.common.resolveClassListOrReport
import me.tbsten.cream.ksp.core.common.resolveFunName
import me.tbsten.cream.ksp.core.common.underPackageName
import me.tbsten.cream.ksp.core.error.InvalidCreamUsageException
import me.tbsten.cream.ksp.options.CreamOptions
import me.tbsten.cream.ksp.util.ksp.containingFileOrThrow
import me.tbsten.cream.ksp.util.lines
import me.tbsten.cream.ksp.util.with

private val annotationName: String = CombineFrom::class.java.simpleName

/**
 * One resolved `@CombineFrom` occurrence. `@CombineFrom` is `@Repeatable` and every occurrence
 * becomes its own combine function (a different source set yields different parameter types, so
 * same-named functions coexist as overloads), so each is processed independently.
 */
private data class CombineFromOccurrence(
    /**
     * Built from the raw annotation of *this* occurrence, so kdoc / visibility / funName are never
     * a cross-occurrence merge.
     */
    val generateSourceAnnotation: CombineFromSourceAnnotation,
    val overload: CombineFromOverload,
)

/**
 * What tells two generated functions of one target apart. Two occurrences collide as a
 * redeclaration only when they emit the SAME overload: identical resolved [funName] AND identical
 * ordered sources (they fix the signature; the target constructor params are constant). Different
 * source sets coexist as overloads even under one name. Keyed on the source declarations
 * themselves (not their full names) — the same equality the source dedupe relies on.
 */
private data class CombineFromOverload(
    val funName: String,
    /** The extension-function receiver. */
    val primarySource: KSClassDeclaration,
    /** The types of the leading parameters. */
    val otherSources: List<KSClassDeclaration>,
)

context(processContext: ProcessContext)
internal fun processCombineFrom(): List<KSAnnotated> {
    val (annotatedSymbols, invalidSymbols) =
        processContext.resolver
            .getSymbolsWithAnnotation(annotationName = CombineFrom::class.fullName)
            .partition { it.validate() }

    with(
        a = processContext.logger,
        b = processContext.options,
    ) {
        annotatedSymbols.forEach { generateCombineFromFunctions(annotated = it) }
    }

    return invalidSymbols
}

context(
    processContext: ProcessContext,
    options: CreamOptions,
    logger: KSPLogger,
)
private fun generateCombineFromFunctions(annotated: KSAnnotated) {
    val targetDeclaration = annotated.asDeclarationOrReport(annotationName) ?: return
    val targetClass =
        targetDeclaration.resolveClassDeclarationOrReport(
            annotationName = annotationName,
            logger = logger,
        ) ?: return

    val resolvedOccurrences =
        annotated
            .annotationsOf(CombineFrom::class)
            .map { annotation ->
                annotation.toCombineFromOccurrenceOrReport(
                    targetDeclaration = targetDeclaration,
                    targetClass = targetClass,
                )
            }.toList()
    // Defensive: getSymbolsWithAnnotation matched but no @CombineFrom occurrence could be resolved
    // (e.g. a broken classpath entry).
    if (resolvedOccurrences.isEmpty()) return
    // Any occurrence that failed to resolve already reported a clean error; skip the whole
    // target so no partial file is emitted.
    if (resolvedOccurrences.any { it == null }) return
    val occurrences = resolvedOccurrences.filterNotNull()

    val duplicateOverload = occurrences.duplicateOverloadOrNull()
    if (duplicateOverload != null) {
        logger.reportCombineFromDuplicateOverload(
            targetDeclaration = targetDeclaration,
            targetClass = targetClass,
            duplicate = duplicateOverload,
        )
        return
    }

    writeCombineFromFile(
        targetDeclaration = targetDeclaration,
        targetClass = targetClass,
        occurrences = occurrences,
    )
}

/**
 * All occurrences are written to one file, so two that would emit the same overload (same resolved
 * funName + same sources) are a redeclaration — rejected with a clean cream error rather than
 * letting it fail at the user's compiler. Mirrors `@SealedCopy`'s duplicate-funName guard.
 */
private fun List<CombineFromOccurrence>.duplicateOverloadOrNull(): CombineFromOverload? =
    groupingBy { it.overload }
        .eachCount()
        .entries
        .firstOrNull { 1 < it.value }
        ?.key

/**
 * Resolve this single `@CombineFrom` occurrence — sources are NOT flattened across occurrences. On
 * any user-misuse error, reports a clean positioned `COMPILATION_ERROR` and returns `null`.
 */
context(
    options: CreamOptions,
    logger: KSPLogger,
)
private fun KSAnnotation.toCombineFromOccurrenceOrReport(
    targetDeclaration: KSDeclaration,
    targetClass: KSClassDeclaration,
): CombineFromOccurrence? {
    // Dedupe sources WITHIN one occurrence: @CombineFrom(A::class, A::class) would emit
    // two identically named parameters ("Conflicting declarations") and re-list the same
    // source in KDoc.
    val sources =
        sequenceOf(this)
            .resolveClassListOrReport(
                argumentName = "sources",
                annotationSimpleName = annotationName,
                anchorDeclaration = targetDeclaration,
            )?.distinct()
            ?: return null
    val primarySource = sources.firstOrNull()
    if (primarySource == null) {
        logger.reportCombineFromNoSources(targetDeclaration)
        return null
    }
    val funName =
        resolveFunName(
            funNameTemplate = funNameTemplate(),
            source = primarySource,
            target = targetClass,
            options = options,
        )
    return CombineFromOccurrence(
        generateSourceAnnotation = CombineFromSourceAnnotation(annotation = this),
        overload =
            CombineFromOverload(
                funName = funName,
                primarySource = primarySource,
                otherSources = sources.drop(1),
            ),
    )
}

context(
    processContext: ProcessContext,
    options: CreamOptions,
    logger: KSPLogger,
)
private fun writeCombineFromFile(
    targetDeclaration: KSDeclaration,
    targetClass: KSClassDeclaration,
    occurrences: List<CombineFromOccurrence>,
) {
    processContext.codeGenerator.createNewKotlinFile(
        dependencies =
            Dependencies(
                aggregating = true,
                targetDeclaration.containingFileOrThrow(),
            ),
        packageName = targetClass.packageName,
        fileName = "CombineFrom__${targetClass.underPackageName}",
    ) { appender ->
        occurrences.forEach { occurrence ->
            val generateSourceAnnotation = occurrence.generateSourceAnnotation
            val primarySource = occurrence.overload.primarySource
            appender.appendCombineToFunction(
                primarySource = primarySource,
                otherSources = occurrence.overload.otherSources,
                target = targetClass,
                generateSourceAnnotation = generateSourceAnnotation,
                findMappedSourceProperty = generateSourceAnnotation.findMappedSourceProperty,
                isExcluded = generateSourceAnnotation.isExcluded,
                skipsObjectTarget = generateSourceAnnotation.skipsObjectTarget(options.notCopyToObject),
                omitPackages = omitPackagesFor(primarySource.packageName),
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Diagnostic helpers
// ---------------------------------------------------------------------------

private fun KSPLogger.reportCombineFromNoSources(targetDeclaration: KSDeclaration) {
    reportCreamError(
        exception =
            InvalidCreamUsageException(
                message = "@$annotationName requires at least one source class.",
                solution = "Specify at least one source class in @$annotationName.sources of ${targetDeclaration.fullName}.",
            ),
        ksNode = targetDeclaration,
    )
}

private fun KSPLogger.reportCombineFromDuplicateOverload(
    targetDeclaration: KSDeclaration,
    targetClass: KSClassDeclaration,
    duplicate: CombineFromOverload,
) {
    // Spell out the colliding overload so the user can see WHICH function is duplicated: the
    // extension receiver and the leading parameter types.
    val receiver = duplicate.primarySource.simpleName.asString()
    val parameterTypes = duplicate.otherSources.joinToString { it.simpleName.asString() }
    val overload = "$receiver.${duplicate.funName}($parameterTypes)"
    reportCreamError(
        exception =
            InvalidCreamUsageException(
                message =
                    lines(
                        "@$annotationName on ${targetClass.fullName} generates the same overload more than once: $overload.",
                        "Stacked @$annotationName annotations are written to one file, so each must produce a distinct overload.",
                    ),
                solution =
                    lines(
                        "Give one of the duplicate @$annotationName a distinct funName, or change its sources.",
                    ),
            ),
        ksNode = targetDeclaration,
    )
}
