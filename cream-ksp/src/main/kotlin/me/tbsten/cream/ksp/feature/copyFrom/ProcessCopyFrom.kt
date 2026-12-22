package me.tbsten.cream.ksp.feature.copyFrom

import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSDeclaration
import com.google.devtools.ksp.validate
import me.tbsten.cream.CopyFrom
import me.tbsten.cream.ksp.ProcessContext
import me.tbsten.cream.ksp.core.common.CopyFromSourceAnnotation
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
import me.tbsten.cream.ksp.core.copyFun.appendCopyFunction
import me.tbsten.cream.ksp.options.CreamOptions
import me.tbsten.cream.ksp.util.ksp.containingFileOrThrow
import me.tbsten.cream.ksp.util.ksp.isSealed
import me.tbsten.cream.ksp.util.with

private val annotationName: String = CopyFrom::class.java.simpleName

context(processContext: ProcessContext)
internal fun processCopyFrom(): List<KSAnnotated> {
    val (annotatedSymbols, invalidSymbols) =
        processContext.resolver
            .getSymbolsWithAnnotation(annotationName = CopyFrom::class.fullName)
            .partition { it.validate() }

    with(
        a = processContext.logger,
        b = processContext.options,
    ) {
        annotatedSymbols.forEach { generateCopyFromFunctions(annotated = it) }
    }

    return invalidSymbols
}

context(
    processContext: ProcessContext,
    options: CreamOptions,
    logger: KSPLogger,
)
private fun generateCopyFromFunctions(annotated: KSAnnotated) {
    val targetDeclaration = annotated.asDeclarationOrReport(annotationName) ?: return
    val targetClass =
        targetDeclaration.resolveClassDeclarationOrReport(
            annotationName = annotationName,
            logger = logger,
        ) ?: return

    val copyFromAnnotations = annotated.annotationsOf(CopyFrom::class)

    // CopyFrom.sources: List<KClass<*>>. If any source cannot be resolved to a class, an error
    // has been reported and we skip this target so no partial file is emitted.
    val sourceClasses =
        copyFromAnnotations.resolveClassListOrReport(
            argumentName = "sources",
            annotationSimpleName = annotationName,
            anchorDeclaration = targetDeclaration,
        ) ?: return

    val copyFromAnnotation = copyFromAnnotations.firstOrNull() ?: return
    val generateSourceAnnotation = CopyFromSourceAnnotation(annotation = copyFromAnnotation)
    generateSourceAnnotation
        .validateFunName(
            generatesMultipleFunctions = 1 < sourceClasses.size || targetClass.isSealed(),
            declarationFullName = targetClass.fullName,
            ksNode = targetDeclaration,
        ).onInvalid { return }

    writeCopyFromFile(
        targetDeclaration = targetDeclaration,
        targetClass = targetClass,
        sourceClasses = sourceClasses,
        generateSourceAnnotation = generateSourceAnnotation,
    )
}

context(
    processContext: ProcessContext,
    options: CreamOptions,
    logger: KSPLogger,
)
private fun writeCopyFromFile(
    targetDeclaration: KSDeclaration,
    targetClass: KSClassDeclaration,
    sourceClasses: List<KSClassDeclaration>,
    generateSourceAnnotation: CopyFromSourceAnnotation,
) {
    processContext.codeGenerator.createNewKotlinFile(
        dependencies =
            Dependencies(
                aggregating = true,
                targetDeclaration.containingFileOrThrow(),
            ),
        packageName = targetClass.packageName,
        fileName = "CopyFrom__${targetClass.underPackageName}",
    ) { appender ->
        sourceClasses.forEach { sourceClass ->
            appender.appendCopyFunction(
                source = sourceClass,
                target = targetClass,
                generateSourceAnnotation = generateSourceAnnotation,
                findMappedSourceProperty = generateSourceAnnotation.findMappedSourceProperty,
                isExcluded = generateSourceAnnotation.isExcluded,
                skipsObjectTarget = generateSourceAnnotation.skipsObjectTarget(options.notCopyToObject),
                omitPackages = omitPackagesFor(targetClass.packageName),
            )
        }
    }
}
