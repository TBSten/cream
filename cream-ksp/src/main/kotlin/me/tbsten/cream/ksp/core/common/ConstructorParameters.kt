package me.tbsten.cream.ksp.core.common

import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSFunctionDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.google.devtools.ksp.symbol.KSValueParameter
import me.tbsten.cream.ksp.options.CreamOptions
import me.tbsten.cream.ksp.util.escapeKotlinIdentifier
import me.tbsten.cream.ksp.util.ksp.nameTextOrThrow

/** Decides the default of each parameter of this target constructor, in declaration order. */
context(options: CreamOptions)
internal fun KSFunctionDeclaration.resolveAutoCopyDefaults(
    sources: List<KSClassDeclaration>,
    findMappedSourceProperty: FindMappedSourceProperty,
    isExcluded: IsExcluded,
): Map<KSValueParameter, AutoCopyDefault> =
    parameters.associateWith { parameter ->
        parameter.resolveAutoCopyDefault(
            sources = sources,
            findMappedSourceProperty = findMappedSourceProperty,
            isExcluded = isExcluded,
        )
    }

/** The names of the parameters that every call of the generated function has to pass. */
internal fun Map<KSValueParameter, AutoCopyDefault>.requiredParameterNames(): List<String> =
    filterValues(AutoCopyDefault::isParameterRequired)
        .keys
        .map(KSValueParameter::nameTextOrThrow)

/**
 * Appends one `    name: Type = default,` line per target constructor parameter in [defaults],
 * warning about each parameter whose missing default is plausibly not what the user intended.
 *
 * [renderType] renders both the parameter type and any value-class constructor call in its
 * default, so the two can never disagree on omitted packages / type parameters.
 */
context(logger: KSPLogger)
internal fun Appendable.appendConstructorParameters(
    defaults: Map<KSValueParameter, AutoCopyDefault>,
    primarySource: KSClassDeclaration,
    generateSourceAnnotation: GenerateSourceAnnotation,
    renderType: (KSType) -> String,
) {
    defaults.forEach { (parameter, default) ->
        val modifiers = if (parameter.isVararg) "vararg " else ""
        val parameterName = parameter.nameTextOrThrow().escapeKotlinIdentifier()
        append("    $modifiers$parameterName: ${renderType(parameter.type.resolve())}")
        val defaultValue =
            default.defaultValueOrNull(
                primarySource = primarySource,
                renderType = renderType,
            )
        if (defaultValue != null) append(" = $defaultValue")
        append(",\n")

        when (default) {
            is AutoCopyDefault.Unavailable ->
                parameter.warnAboutUnavailableDefault(
                    nearMiss = default.nearMiss,
                    generateSourceAnnotation = generateSourceAnnotation,
                )

            is AutoCopyDefault.MatchedProperty,
            is AutoCopyDefault.ConvertedProperty,
            is AutoCopyDefault.Excluded,
            -> Unit
        }
    }
}

context(logger: KSPLogger)
private fun KSValueParameter.warnAboutUnavailableDefault(
    nearMiss: ValueClassConversionOutcome.NearMiss?,
    generateSourceAnnotation: GenerateSourceAnnotation,
) {
    warnIfTargetExcludeHasNoEffect(generateSourceAnnotation)
    if (nearMiss != null) {
        logger.warn(
            message = nearMiss.message,
            symbol = this,
        )
    }
}
