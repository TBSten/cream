package me.tbsten.cream.ksp.feature.sealedCopy

import com.google.devtools.ksp.isAbstract
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSAnnotation
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.google.devtools.ksp.validate
import me.tbsten.cream.NonCopyableStrategy
import me.tbsten.cream.SealedCopy
import me.tbsten.cream.ksp.ProcessContext
import me.tbsten.cream.ksp.core.common.SealedCopySourceAnnotation
import me.tbsten.cream.ksp.core.common.annotationsOf
import me.tbsten.cream.ksp.core.common.createNewKotlinFile
import me.tbsten.cream.ksp.core.common.fullName
import me.tbsten.cream.ksp.core.common.funNameTemplate
import me.tbsten.cream.ksp.core.common.omitPackagesFor
import me.tbsten.cream.ksp.core.common.reportCreamError
import me.tbsten.cream.ksp.core.common.resolveSealedCopyFunName
import me.tbsten.cream.ksp.core.common.underPackageName
import me.tbsten.cream.ksp.core.error.InvalidCreamUsageException
import me.tbsten.cream.ksp.core.sealedCopy.SealedCopyViaError
import me.tbsten.cream.ksp.core.sealedCopy.appendSealedCopyFunction
import me.tbsten.cream.ksp.core.sealedCopy.collectAbstractProperties
import me.tbsten.cream.ksp.core.sealedCopy.collectSealedCopyViaErrors
import me.tbsten.cream.ksp.options.CreamOptions
import me.tbsten.cream.ksp.util.ksp.collectConcreteSubclasses
import me.tbsten.cream.ksp.util.ksp.containingFileOrThrow
import me.tbsten.cream.ksp.util.ksp.getArgument
import me.tbsten.cream.ksp.util.ksp.isSealed
import me.tbsten.cream.ksp.util.lines
import me.tbsten.cream.ksp.util.with

private val annotationName: String = SealedCopy::class.java.simpleName

/**
 * One `@SealedCopy` occurrence. `@SealedCopy` is `@Repeatable` and each occurrence is its own
 * variant, with kdoc / visibility / funName of its own.
 */
private data class SealedCopyVariant(
    val funName: String,
    val nonCopyableStrategy: NonCopyableStrategy,
    val generateSourceAnnotation: SealedCopySourceAnnotation,
)

context(processContext: ProcessContext)
internal fun processSealedCopy(): List<KSAnnotated> {
    val (annotatedSymbols, invalidSymbols) =
        processContext.resolver
            .getSymbolsWithAnnotation(annotationName = SealedCopy::class.fullName)
            .partition { it.validate() }

    with(
        a = processContext.logger,
        b = processContext.options,
    ) {
        annotatedSymbols.forEach { generateSealedCopyFunctions(annotated = it) }
    }

    return invalidSymbols
}

context(
    processContext: ProcessContext,
    options: CreamOptions,
    logger: KSPLogger,
)
private fun generateSealedCopyFunctions(annotated: KSAnnotated) {
    val sealedClass = annotated.asSealedClassOrReport() ?: return

    val variants =
        sealedClass
            .annotationsOf(SealedCopy::class)
            .map { it.toSealedCopyVariant(sealedClass = sealedClass) }
            .toList()
    // Defensive: getSymbolsWithAnnotation matched but no SealedCopy annotation could be resolved
    // (e.g. broken classpath entry).
    if (variants.isEmpty()) return

    val duplicateFunName = variants.duplicateFunNameOrNull()
    if (duplicateFunName != null) {
        logger.reportSealedCopyDuplicateFunName(
            sealedClass = sealedClass,
            duplicateFunName = duplicateFunName,
        )
        return
    }

    warnIneffectiveSealedCopyExcludes(sealedClass)

    val viaErrors = sealedClass.collectViaErrors()
    if (viaErrors.isNotEmpty()) {
        viaErrors.forEach {
            logger.error(
                message = it.message,
                symbol = it.node,
            )
        }
        return
    }

    writeSealedCopyFile(
        sealedClass = sealedClass,
        variants = variants,
    )
}

/** This symbol as the sealed type `@SealedCopy` requires; reports an error and returns `null` for anything else. */
context(logger: KSPLogger)
private fun KSAnnotated.asSealedClassOrReport(): KSClassDeclaration? =
    when {
        this is KSClassDeclaration && isSealed() -> this
        this is KSClassDeclaration -> {
            logger.reportSealedCopyNotSealed(this)
            null
        }
        else -> {
            logger.reportSealedCopyNotADeclaration(this)
            null
        }
    }

/**
 * Read from the raw [KSAnnotation] rather than via getAnnotationsByType: the typed proxy throws
 * NoSuchElementException on AA-backed KSP2 when accessing a field that wasn't given explicitly (the
 * bare `@SealedCopy` case). The raw arguments list correctly omits absent values, letting us fall
 * back to the documented defaults. The proxy also cannot tell stacked occurrences apart.
 */
context(options: CreamOptions)
private fun KSAnnotation.toSealedCopyVariant(sealedClass: KSClassDeclaration): SealedCopyVariant =
    SealedCopyVariant(
        funName =
            resolveSealedCopyFunName(
                funNameTemplate = funNameTemplate(),
                sealedClass = sealedClass,
                options = options,
            ),
        nonCopyableStrategy =
            getArgument<Any>("nonCopyableStrategy")
                ?.toNonCopyableStrategyOrNull()
                ?: NonCopyableStrategy.ERROR,
        generateSourceAnnotation = SealedCopySourceAnnotation(annotation = this),
    )

/**
 * All variants are written to one file, so two annotations that resolve to the same name would emit
 * conflicting overloads — rejected with a clear cream error instead of letting it fail at the
 * user's compiler.
 */
private fun List<SealedCopyVariant>.duplicateFunNameOrNull(): String? =
    groupingBy { it.funName }
        .eachCount()
        .entries
        .firstOrNull { 1 < it.value }
        ?.key

/** Non-abstract properties are not in the generated `copy()`, so excluding one is a no-op. */
context(logger: KSPLogger)
private fun warnIneffectiveSealedCopyExcludes(sealedClass: KSClassDeclaration) {
    sealedClass
        .getAllProperties()
        .filterNot { it.isAbstract() }
        .filter { it.annotationsOf(SealedCopy.Exclude::class).any() }
        .forEach { prop ->
            logger.warn(
                message = "@Exclude on '${prop.simpleName.asString()}' has no effect: not a matched property",
                symbol = prop,
            )
        }
}

/**
 * The errors of every `@SealedCopy.Via` delegate in this sealed hierarchy. Collected once per sealed
 * class, not inside appendSealedCopyFunction: each stacked `@SealedCopy` appends its own function,
 * so validating per occurrence would report the same errors once per annotation. A
 * signature-mismatched delegate would generate a call that infinitely recurses (StackOverflowError)
 * or fails at the user's compiler, so nothing is generated for a sealed class that has any.
 */
private fun KSClassDeclaration.collectViaErrors(): List<SealedCopyViaError> {
    val abstractProperties = collectAbstractProperties()
    return collectConcreteSubclasses()
        .flatMap { it.collectSealedCopyViaErrors(abstractProperties) }
        .toList()
}

context(
    processContext: ProcessContext,
    options: CreamOptions,
    logger: KSPLogger,
)
private fun writeSealedCopyFile(
    sealedClass: KSClassDeclaration,
    variants: List<SealedCopyVariant>,
) {
    processContext.codeGenerator.createNewKotlinFile(
        dependencies =
            Dependencies(
                aggregating = true,
                sealedClass.containingFileOrThrow(),
            ),
        packageName = sealedClass.packageName,
        fileName = "SealedCopy__${sealedClass.underPackageName}",
    ) { appender ->
        variants.forEach { variant ->
            appender.appendSealedCopyFunction(
                sealedClass = sealedClass,
                funName = variant.funName,
                nonCopyableStrategy = variant.nonCopyableStrategy,
                omitPackages = omitPackagesFor(sealedClass.packageName),
                generateSourceAnnotation = variant.generateSourceAnnotation,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Diagnostic helpers — each encapsulates one user-misuse error so call sites
// stay concise and the message text lives in exactly one place.
// ---------------------------------------------------------------------------

private fun KSPLogger.reportSealedCopyNotADeclaration(annotated: KSAnnotated) {
    reportCreamError(
        exception =
            InvalidCreamUsageException(
                message = "@$annotationName must be applied to a sealed class/interface.",
                solution = "Please apply @$annotationName to a `sealed class` or `sealed interface`.",
            ),
        ksNode = annotated,
    )
}

private fun KSPLogger.reportSealedCopyNotSealed(annotated: KSClassDeclaration) {
    // Avoid `fullName`, which throws UnknownCreamException when qualifiedName is null
    // (e.g. local/anonymous declarations) and would mask this InvalidCreamUsageException.
    val displayName = annotated.qualifiedName?.asString() ?: annotated.simpleName.asString()
    reportCreamError(
        exception =
            InvalidCreamUsageException(
                message =
                    "@$annotationName must be applied to a sealed class/interface, " +
                        "but $displayName is not sealed.",
                solution = "Make $displayName a `sealed class` or `sealed interface`.",
            ),
        ksNode = annotated,
    )
}

private fun KSPLogger.reportSealedCopyDuplicateFunName(
    sealedClass: KSClassDeclaration,
    duplicateFunName: String,
) {
    val displayName = sealedClass.qualifiedName?.asString() ?: sealedClass.simpleName.asString()
    reportCreamError(
        exception =
            InvalidCreamUsageException(
                message =
                    lines(
                        "@$annotationName on $displayName generates more than one function named \"$duplicateFunName\".",
                        "Stacked @$annotationName annotations are written to one file, so each must produce a distinct name.",
                    ),
                solution =
                    lines(
                        "Give each @$annotationName a distinct funName, e.g. funName = \"copyOrNull\".",
                    ),
            ),
        ksNode = sealedClass,
    )
}

/**
 * Read an annotation argument's value (as returned by KSP — typically a `KSType` or
 * `KSClassDeclaration` for enum entries, but [Enum] / [String] are also accepted as a
 * defensive fallback) and resolve it to a [NonCopyableStrategy] entry. Returns `null`
 * when the value's simple name does not match any entry.
 */
private fun Any.toNonCopyableStrategyOrNull(): NonCopyableStrategy? {
    val entryName =
        when (this) {
            is KSClassDeclaration -> simpleName.asString()
            is KSType -> declaration.simpleName.asString()
            is Enum<*> -> name
            is String -> this
            else -> return null
        }
    return NonCopyableStrategy.entries.firstOrNull { it.name == entryName }
}
