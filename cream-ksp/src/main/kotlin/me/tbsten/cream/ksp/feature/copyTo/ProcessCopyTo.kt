package me.tbsten.cream.ksp.feature.copyTo

import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSDeclaration
import com.google.devtools.ksp.symbol.KSValueParameter
import com.google.devtools.ksp.validate
import me.tbsten.cream.CopyTo
import me.tbsten.cream.ksp.ProcessContext
import me.tbsten.cream.ksp.core.common.CopyToSourceAnnotation
import me.tbsten.cream.ksp.core.common.annotationsOf
import me.tbsten.cream.ksp.core.common.asDeclarationOrReport
import me.tbsten.cream.ksp.core.common.createNewKotlinFile
import me.tbsten.cream.ksp.core.common.fullName
import me.tbsten.cream.ksp.core.common.omitPackagesFor
import me.tbsten.cream.ksp.core.common.onInvalid
import me.tbsten.cream.ksp.core.common.resolveClassDeclarationOrReport
import me.tbsten.cream.ksp.core.common.resolveClassListOrReport
import me.tbsten.cream.ksp.core.common.underPackageName
import me.tbsten.cream.ksp.core.common.validateFunName
import me.tbsten.cream.ksp.core.common.warnIfSourceExcludeHasNoEffect
import me.tbsten.cream.ksp.core.copyFun.appendCopyFunction
import me.tbsten.cream.ksp.options.CreamOptions
import me.tbsten.cream.ksp.util.ksp.containingFileOrThrow
import me.tbsten.cream.ksp.util.ksp.isSealed
import me.tbsten.cream.ksp.util.with

private val annotationName: String = CopyTo::class.java.simpleName

context(processContext: ProcessContext)
internal fun processCopyTo(): List<KSAnnotated> {
    val (annotatedSymbols, invalidSymbols) =
        processContext.resolver
            .getSymbolsWithAnnotation(annotationName = CopyTo::class.fullName)
            .partition { it.validate() }

    with(
        a = processContext.logger,
        b = processContext.options,
    ) {
        annotatedSymbols.forEach { generateCopyToFunctions(annotated = it) }
    }

    return invalidSymbols
}

context(
    processContext: ProcessContext,
    options: CreamOptions,
    logger: KSPLogger,
)
private fun generateCopyToFunctions(annotated: KSAnnotated) {
    val sourceDeclaration = annotated.asDeclarationOrReport(annotationName) ?: return
    val sourceClass =
        sourceDeclaration.resolveClassDeclarationOrReport(
            annotationName = annotationName,
            logger = logger,
        ) ?: return

    val copyToAnnotations = annotated.annotationsOf(CopyTo::class)

    // CopyTo.targets: List<KClass<*>>. If any target cannot be resolved to a class, an error has
    // been reported and we skip this source so no partial file is emitted.
    val targetClasses =
        copyToAnnotations.resolveClassListOrReport(
            argumentName = "targets",
            annotationSimpleName = annotationName,
            anchorDeclaration = sourceDeclaration,
        ) ?: return

    val copyToAnnotation = copyToAnnotations.firstOrNull() ?: return
    val generateSourceAnnotation = CopyToSourceAnnotation(annotation = copyToAnnotation)
    generateSourceAnnotation
        .validateFunName(
            generatesMultipleFunctions = 1 < targetClasses.size || targetClasses.any { it.isSealed() },
            declarationFullName = sourceClass.fullName,
            ksNode = sourceDeclaration,
        ).onInvalid { return }

    warnIneffectiveCopyToExcludes(
        sourceClass = sourceClass,
        targetClasses = targetClasses,
        generateSourceAnnotation = generateSourceAnnotation,
    )

    writeCopyToFile(
        sourceDeclaration = sourceDeclaration,
        sourceClass = sourceClass,
        targetClasses = targetClasses,
        generateSourceAnnotation = generateSourceAnnotation,
    )
}

/**
 * Warn for each `@CopyTo.Exclude` placed on a source property that matches no target constructor
 * parameter — there the exclude has no effect. Sealed interface targets have no primary constructor,
 * so they are expanded to their concrete subclasses' parameters (mirroring the fan-out done by
 * appendCopyToSealedClassFunction).
 */
context(
    options: CreamOptions,
    logger: KSPLogger,
)
private fun warnIneffectiveCopyToExcludes(
    sourceClass: KSClassDeclaration,
    targetClasses: List<KSClassDeclaration>,
    generateSourceAnnotation: CopyToSourceAnnotation,
) {
    val allTargetParams: List<KSValueParameter> =
        targetClasses.flatMap { target ->
            if (target.isSealed()) {
                target
                    .getSealedSubclasses()
                    .flatMap { it.primaryConstructor?.parameters.orEmpty() }
                    .toList()
            } else {
                target.primaryConstructor?.parameters.orEmpty()
            }
        }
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

context(
    processContext: ProcessContext,
    options: CreamOptions,
    logger: KSPLogger,
)
private fun writeCopyToFile(
    sourceDeclaration: KSDeclaration,
    sourceClass: KSClassDeclaration,
    targetClasses: List<KSClassDeclaration>,
    generateSourceAnnotation: CopyToSourceAnnotation,
) {
    processContext.codeGenerator.createNewKotlinFile(
        dependencies =
            Dependencies(
                aggregating = true,
                sourceDeclaration.containingFileOrThrow(),
            ),
        packageName = sourceClass.packageName,
        fileName = "CopyTo__${sourceClass.underPackageName}",
    ) { appender ->
        targetClasses.forEach { targetClass ->
            appender.appendCopyFunction(
                source = sourceClass,
                target = targetClass,
                generateSourceAnnotation = generateSourceAnnotation,
                findMappedSourceProperty = generateSourceAnnotation.findMappedSourceProperty,
                isExcluded = generateSourceAnnotation.isExcluded,
                skipsObjectTarget = generateSourceAnnotation.skipsObjectTarget(options.notCopyToObject),
                omitPackages = omitPackagesFor(sourceClass.packageName),
            )
        }
    }
}
