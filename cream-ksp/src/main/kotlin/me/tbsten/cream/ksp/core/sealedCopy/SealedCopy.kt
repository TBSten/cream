package me.tbsten.cream.ksp.core.sealedCopy

import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import me.tbsten.cream.CopyVisibility
import me.tbsten.cream.NonCopyableStrategy
import me.tbsten.cream.SealedCopy
import me.tbsten.cream.ksp.core.common.SealedCopySourceAnnotation
import me.tbsten.cream.ksp.core.common.annotationsOf
import me.tbsten.cream.ksp.core.common.renderSealedReceiverType
import me.tbsten.cream.ksp.core.common.renderTypeParameterList
import me.tbsten.cream.ksp.core.common.renderWhenBranchType
import me.tbsten.cream.ksp.core.common.renderWhereClause
import me.tbsten.cream.ksp.core.common.toModifierString
import me.tbsten.cream.ksp.options.CreamOptions
import me.tbsten.cream.ksp.util.ksp.asString
import me.tbsten.cream.ksp.util.ksp.collectConcreteSubclasses

/**
 * Append a single `<sealedType>.<funName>(...)` extension that returns the sealed parent
 * type itself (or its nullable form), dispatching to each leaf subclass's `copy(...)`.
 *
 * Behaviour follows the contract documented on [me.tbsten.cream.SealedCopy]. The leaf analysis
 * lives in [SealedCopyLeaf.kt][classify], type-text rendering in
 * core/common's [SealedTypeRendering.kt][renderSealedReceiverType], KDoc in [appendSealedCopyKDoc] and the
 * non-copyable diagnostic in [reportNonCopyableLeaves].
 *
 * Callers must validate every subtype's `@SealedCopy.Via` delegate with [collectSealedCopyViaErrors]
 * (and generate nothing on errors) **before** calling — once per sealed class, not per annotation:
 * `@SealedCopy` is `@Repeatable` and this function runs once per occurrence, so validating here would
 * report the same errors once per stacked annotation. A signature-mismatched delegate would otherwise
 * generate a call that infinitely recurses (StackOverflowError) or fails at the user's compiler.
 */
context(
    options: CreamOptions,
    logger: KSPLogger,
)
internal fun Appendable.appendSealedCopyFunction(
    sealedClass: KSClassDeclaration,
    funName: String,
    nonCopyableStrategy: NonCopyableStrategy,
    omitPackages: List<String>,
    generateSourceAnnotation: SealedCopySourceAnnotation,
) {
    val abstractProperties = sealedClass.collectAbstractProperties()

    val classifiedLeaves =
        sealedClass
            .collectConcreteSubclasses()
            .map { it.classify(abstractProperties) }
            .toList()
    // On an error, emit nothing for this function so the transactional output buffer leaves no
    // partial file behind.
    val nullable =
        nonCopyableStrategy.returnsNullableOrReport(
            sealedClass = sealedClass,
            nonCopyableLeaves = classifiedLeaves.filterIsInstance<SealedCopyLeaf.NonCopyable>(),
            funName = funName,
        ) ?: return
    val returnTypeText =
        renderSealedReceiverType(
            sealedClass = sealedClass,
            omitPackages = omitPackages,
        ) + if (nullable) "?" else ""

    // A param is REQUIRED when it does NOT receive a `= this.x` default in the emitted header,
    // i.e. the abstract property is marked @SealedCopy.Exclude.
    val requiredParamNames =
        abstractProperties
            .filter { it.isExcludedFromSealedCopy() }
            .map { it.simpleName.asString() }

    appendSealedCopyKDoc(
        sealedClass = sealedClass,
        funName = funName,
        classifiedLeaves = classifiedLeaves,
        nullable = nullable,
        generateSourceAnnotation = generateSourceAnnotation,
        requiredParamNames = requiredParamNames,
    )
    appendSealedCopyHeader(
        sealedClass = sealedClass,
        funName = funName,
        returnTypeText = returnTypeText,
        abstractProperties = abstractProperties,
        omitPackages = omitPackages,
        visibility = generateSourceAnnotation.visibility,
    )
    appendSealedCopyBody(
        sealedClass = sealedClass,
        classifiedLeaves = classifiedLeaves,
        nonCopyableStrategy = nonCopyableStrategy,
    )
}

/**
 * Whether the generated function returns a nullable type, or `null` after reporting that this
 * strategy does not allow [nonCopyableLeaves].
 */
context(logger: KSPLogger)
private fun NonCopyableStrategy.returnsNullableOrReport(
    sealedClass: KSClassDeclaration,
    nonCopyableLeaves: List<SealedCopyLeaf.NonCopyable>,
    funName: String,
): Boolean? =
    when (this) {
        NonCopyableStrategy.RETURN_AS_IS -> false

        NonCopyableStrategy.RETURN_NULL -> nonCopyableLeaves.isNotEmpty()

        NonCopyableStrategy.ERROR ->
            if (nonCopyableLeaves.isEmpty()) {
                false
            } else {
                reportNonCopyableLeaves(
                    sealedClass = sealedClass,
                    nonCopyableLeaves = nonCopyableLeaves,
                    funName = funName,
                )
                null
            }
    }

context(options: CreamOptions)
private fun Appendable.appendSealedCopyHeader(
    sealedClass: KSClassDeclaration,
    funName: String,
    returnTypeText: String,
    abstractProperties: List<KSPropertyDeclaration>,
    omitPackages: List<String>,
    visibility: CopyVisibility,
) {
    append(visibility.toModifierString(sealedClass))
    append(" fun ")
    append(
        renderTypeParameterList(
            typeParameters = sealedClass.typeParameters,
            omitPackages = omitPackages,
        ),
    )
    if (sealedClass.typeParameters.isNotEmpty()) append(" ")
    append(
        renderSealedReceiverType(
            sealedClass = sealedClass,
            omitPackages = omitPackages,
        ),
    )
    append(".")
    append(funName)
    append("(")
    appendLine()
    appendSealedCopyParameters(
        abstractProperties = abstractProperties,
        omitPackages = omitPackages,
    )
    append("): ")
    append(returnTypeText)
    append(
        renderWhereClause(
            typeParameters = sealedClass.typeParameters,
            omitPackages = omitPackages,
        ),
    )
    append(" = when (this) {")
    appendLine()
}

private fun Appendable.appendSealedCopyParameters(
    abstractProperties: List<KSPropertyDeclaration>,
    omitPackages: List<String>,
) {
    abstractProperties.forEach { prop ->
        val typeText = prop.type.resolve().asString(omitPackages)
        val propName = prop.simpleName.asString()
        if (prop.isExcludedFromSealedCopy()) {
            appendLine("    $propName: $typeText,")
        } else {
            appendLine("    $propName: $typeText = this.$propName,")
        }
    }
}

private fun KSPropertyDeclaration.isExcludedFromSealedCopy(): Boolean = annotationsOf(SealedCopy.Exclude::class).any()

private fun Appendable.appendSealedCopyBody(
    sealedClass: KSClassDeclaration,
    classifiedLeaves: List<SealedCopyLeaf>,
    nonCopyableStrategy: NonCopyableStrategy,
) {
    classifiedLeaves.forEach { leaf ->
        val branchType =
            renderWhenBranchType(
                leaf = leaf.declaration,
                sealedClass = sealedClass,
            )
        when (leaf) {
            is SealedCopyLeaf.Copyable -> {
                // Build the call from the delegate's own parameters (`parameterName = abstractProperty`) rather
                // than from all abstract properties, so a @Via delegate with renamed / subset parameters resolves
                // to the member function and never falls back to this generated extension (infinite recursion).
                val args =
                    leaf.argumentBindings.joinToString(", ") { binding ->
                        "${binding.parameterName} = ${binding.abstractPropertyName}"
                    }
                appendLine("    is $branchType -> this.${leaf.funName}($args)")
            }

            is SealedCopyLeaf.NonCopyable -> {
                appendLine("    is $branchType -> ${nonCopyableStrategy.whenBranchValue()}")
            }
        }
    }
    appendLine("}")
    appendLine()
}

/** What the generated `when` returns for a leaf that cannot be copied. */
private fun NonCopyableStrategy.whenBranchValue(): String =
    when (this) {
        NonCopyableStrategy.RETURN_AS_IS -> "this"
        NonCopyableStrategy.RETURN_NULL -> "null"
        // Such a leaf has already been reported as an error; behave as RETURN_AS_IS as a defensive default.
        NonCopyableStrategy.ERROR -> "this"
    }
