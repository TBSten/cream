package me.tbsten.cream.ksp.feature.copyToChildren

import com.google.devtools.ksp.isAbstract
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.symbol.ClassKind
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSDeclaration
import com.google.devtools.ksp.validate
import me.tbsten.cream.CopyToChildren
import me.tbsten.cream.ksp.ProcessContext
import me.tbsten.cream.ksp.core.common.CopyToChildrenSourceAnnotation
import me.tbsten.cream.ksp.core.common.annotationsOf
import me.tbsten.cream.ksp.core.common.createNewKotlinFile
import me.tbsten.cream.ksp.core.common.fullName
import me.tbsten.cream.ksp.core.common.omitPackagesFor
import me.tbsten.cream.ksp.core.common.onInvalid
import me.tbsten.cream.ksp.core.common.reportCreamError
import me.tbsten.cream.ksp.core.common.underPackageName
import me.tbsten.cream.ksp.core.common.validateFunName
import me.tbsten.cream.ksp.core.copyFun.appendCopyFunction
import me.tbsten.cream.ksp.core.error.InvalidCreamUsageException
import me.tbsten.cream.ksp.options.CreamOptions
import me.tbsten.cream.ksp.util.ksp.collectConcreteSubclasses
import me.tbsten.cream.ksp.util.ksp.containingFileOrThrow
import me.tbsten.cream.ksp.util.ksp.isSealed
import me.tbsten.cream.ksp.util.with

private val annotationName: String = CopyToChildren::class.java.simpleName

context(processContext: ProcessContext)
internal fun processCopyToChildren(): List<KSAnnotated> {
    val (annotatedSymbols, invalidSymbols) =
        processContext.resolver
            .getSymbolsWithAnnotation(annotationName = CopyToChildren::class.fullName)
            .partition { it.validate() }

    with(
        a = processContext.logger,
        b = processContext.options,
    ) {
        annotatedSymbols.forEach { generateCopyToChildrenFunctions(annotated = it) }
    }

    return invalidSymbols
}

context(
    processContext: ProcessContext,
    options: CreamOptions,
    logger: KSPLogger,
)
private fun generateCopyToChildrenFunctions(annotated: KSAnnotated) {
    val sourceSealedClass = annotated.asSealedClassOrReport() ?: return

    // GSA holds the raw annotation; its skipsObjectTarget() reads the @CopyToChildren
    // notCopyToObject argument, falling back to the cream.notCopyToObject option when unset.
    // Its funNameTemplate getter reads the @CopyToChildren funName argument, resolved per leaf.
    val copyToChildrenAnnotation = sourceSealedClass.annotationsOf(CopyToChildren::class).firstOrNull() ?: return
    val generateSourceAnnotation = CopyToChildrenSourceAnnotation(annotation = copyToChildrenAnnotation)
    val notCopyToObject = generateSourceAnnotation.skipsObjectTarget(options.notCopyToObject)

    generateSourceAnnotation
        .validateFunName(
            generatesMultipleFunctions = sourceSealedClass.hasMultipleGeneratedLeaves(notCopyToObject = notCopyToObject),
            declarationFullName = sourceSealedClass.fullName,
            ksNode = sourceSealedClass,
        ).onInvalid { return }

    warnIneffectiveCopyToChildrenExcludes(sourceSealedClass)

    writeCopyToChildrenFile(
        sourceSealedClass = sourceSealedClass,
        generateSourceAnnotation = generateSourceAnnotation,
        notCopyToObject = notCopyToObject,
    )
}

/** This symbol as the sealed type `@CopyToChildren` requires; reports an error and returns `null` for anything else. */
context(logger: KSPLogger)
private fun KSAnnotated.asSealedClassOrReport(): KSClassDeclaration? =
    when {
        this is KSClassDeclaration && isSealed() -> this
        this is KSClassDeclaration -> {
            logger.reportCopyToChildrenNotSealed(this)
            null
        }
        else -> {
            logger.reportCopyToChildrenNotADeclaration(this)
            null
        }
    }

/**
 * Whether `@CopyToChildren` on this sealed type generates more than one function.
 *
 * `@CopyToChildren` fans out to every *transitive* concrete leaf (recursing through intermediate
 * sealed nodes), and object leaves are dropped when [notCopyToObject] is on. A plain-literal funName
 * only collides when MORE THAN ONE of those leaves actually becomes a function, so this looks at the
 * real generated set — mirroring the generation loop — rather than the direct children (which would
 * over-reject a hierarchy whose single sealed child has just one concrete leaf, or whose surplus
 * leaves are all suppressed objects).
 */
private fun KSClassDeclaration.hasMultipleGeneratedLeaves(notCopyToObject: Boolean): Boolean =
    collectConcreteSubclasses()
        .filterNot { leaf -> notCopyToObject && leaf.classKind == ClassKind.OBJECT }
        // drop(1).any() answers "are there at least two" by short-circuiting at the second generated
        // leaf instead of counting them all.
        .drop(1)
        .any()

/** Non-abstract properties are not in the generated copy functions, so excluding one is a no-op. */
context(logger: KSPLogger)
private fun warnIneffectiveCopyToChildrenExcludes(sourceSealedClass: KSClassDeclaration) {
    sourceSealedClass
        .getAllProperties()
        .filterNot { it.isAbstract() }
        .filter { it.annotationsOf(CopyToChildren.Exclude::class).any() }
        .forEach { prop ->
            logger.warn(
                message = "@Exclude on '${prop.simpleName.asString()}' has no effect: not a matched property",
                symbol = prop,
            )
        }
}

context(
    processContext: ProcessContext,
    options: CreamOptions,
    logger: KSPLogger,
)
private fun writeCopyToChildrenFile(
    sourceSealedClass: KSClassDeclaration,
    generateSourceAnnotation: CopyToChildrenSourceAnnotation,
    notCopyToObject: Boolean,
) {
    processContext.codeGenerator.createNewKotlinFile(
        dependencies =
            Dependencies(
                aggregating = true,
                sourceSealedClass.containingFileOrThrow(),
            ),
        packageName = sourceSealedClass.packageName,
        fileName = "CopyToChildren__${sourceSealedClass.underPackageName}",
    ) { appender ->
        sourceSealedClass.getSealedSubclasses().forEach { targetClass ->
            appender.appendCopyFunction(
                source = sourceSealedClass,
                target = targetClass,
                generateSourceAnnotation = generateSourceAnnotation,
                findMappedSourceProperty = generateSourceAnnotation.findMappedSourceProperty,
                isExcluded = generateSourceAnnotation.isExcluded,
                skipsObjectTarget = notCopyToObject,
                omitPackages = omitPackagesFor(sourceSealedClass.packageName),
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Diagnostic helpers
// ---------------------------------------------------------------------------

private fun KSPLogger.reportCopyToChildrenNotADeclaration(annotated: KSAnnotated) {
    val declaration = annotated as? KSDeclaration
    val reason = declaration?.let { "${it.simpleName.asString()} is not sealed class/interface" }.orEmpty()
    reportCreamError(
        exception =
            InvalidCreamUsageException(
                message = "@$annotationName annotation must be applied to a sealed class/interface.$reason",
                solution = declaration?.let { "Make ${it.fullName} a sealed class/interface." },
            ),
        ksNode = annotated,
    )
}

private fun KSPLogger.reportCopyToChildrenNotSealed(annotated: KSClassDeclaration) {
    // Avoid `fullName`, which throws UnknownCreamException when qualifiedName is null
    // (e.g. local/anonymous declarations) and would mask this InvalidCreamUsageException.
    val displayName = annotated.qualifiedName?.asString() ?: annotated.simpleName.asString()
    reportCreamError(
        exception =
            InvalidCreamUsageException(
                message =
                    "@$annotationName annotation must be applied to a sealed class/interface, " +
                        "but $displayName is not sealed (classKind: ${annotated.classKind}).",
                solution = "Make $displayName a sealed class/interface.",
            ),
        ksNode = annotated,
    )
}
