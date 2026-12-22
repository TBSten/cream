package me.tbsten.cream.ksp.core.common

import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.google.devtools.ksp.symbol.KSValueParameter
import me.tbsten.cream.ksp.options.CreamOptions
import me.tbsten.cream.ksp.util.escapeKotlinIdentifier

/** The default value a target constructor parameter gets in the generated function. */
internal sealed interface AutoCopyDefault {
    /** The type-compatible [property] of [source] is copied as is: `= this.x`. */
    data class MatchedProperty(
        val source: KSClassDeclaration,
        val property: KSPropertyDeclaration,
    ) : AutoCopyDefault

    /** A property of [source] is copied through a value-class [conversion]: `= UserId(this.x)`. */
    data class ConvertedProperty(
        val source: KSClassDeclaration,
        val conversion: ValueClassConversion,
    ) : AutoCopyDefault

    /** A source could supply the value, but an `@Exclude` drops the default. */
    data object Excluded : AutoCopyDefault

    /**
     * No source supplies the value. [nearMiss] is the value-class conversion that almost did, or
     * `null` when there is none or an `@Exclude` opted out of it.
     */
    data class Unavailable(
        val nearMiss: ValueClassConversionOutcome.NearMiss?,
    ) : AutoCopyDefault
}

/** Whether the generated parameter has no default, so every call has to pass it. */
internal val AutoCopyDefault.isParameterRequired: Boolean
    get() =
        when (this) {
            is AutoCopyDefault.MatchedProperty,
            is AutoCopyDefault.ConvertedProperty,
            -> false

            is AutoCopyDefault.Excluded,
            is AutoCopyDefault.Unavailable,
            -> true
        }

/**
 * Decides the default of this target constructor parameter from the contributing [sources].
 *
 * A type-compatible match in any source wins over a value-class conversion (issue #21). When
 * several sources can supply the value, the last one wins.
 *
 * An `@Exclude` in ANY source that could supply the value drops the default — not only in the
 * "winning" source. With overlapping property names the winner differs per generated function, so
 * checking only the winner would make an explicit `@CombineTo.Exclude` silently ineffective in
 * some generated functions.
 */
context(options: CreamOptions)
internal fun KSValueParameter.resolveAutoCopyDefault(
    sources: List<KSClassDeclaration>,
    findMappedSourceProperty: FindMappedSourceProperty,
    isExcluded: IsExcluded,
): AutoCopyDefault =
    matchedDefaultOrNull(
        sources = sources,
        findMappedSourceProperty = findMappedSourceProperty,
        isExcluded = isExcluded,
    )
        ?: convertedDefaultOrNull(
            sources = sources,
            findMappedSourceProperty = findMappedSourceProperty,
            isExcluded = isExcluded,
        )
        ?: AutoCopyDefault.Unavailable(
            nearMiss =
                conversionNearMissOrNull(
                    sources = sources,
                    findMappedSourceProperty = findMappedSourceProperty,
                    isExcluded = isExcluded,
                ),
        )

private fun KSValueParameter.matchedDefaultOrNull(
    sources: List<KSClassDeclaration>,
    findMappedSourceProperty: FindMappedSourceProperty,
    isExcluded: IsExcluded,
): AutoCopyDefault? {
    val candidates =
        sources.mapNotNull { source ->
            findMatchedProperty(
                source = source,
                findMappedSourceProperty = findMappedSourceProperty,
            )?.let { property ->
                AutoCopyDefault.MatchedProperty(
                    source = source,
                    property = property,
                )
            }
        }
    val isExcludedByAnySource =
        candidates.any { candidate ->
            isExcludedFromCopy(
                matchedProperty = candidate.property,
                matchedSource = candidate.source,
                isExcluded = isExcluded,
            )
        }
    return if (isExcludedByAnySource) AutoCopyDefault.Excluded else candidates.lastOrNull()
}

context(options: CreamOptions)
private fun KSValueParameter.convertedDefaultOrNull(
    sources: List<KSClassDeclaration>,
    findMappedSourceProperty: FindMappedSourceProperty,
    isExcluded: IsExcluded,
): AutoCopyDefault? {
    val candidates =
        sources.mapNotNull { source ->
            findValueClassConversion(
                source = source,
                findMappedSourceProperty = findMappedSourceProperty,
            )?.let { conversion ->
                AutoCopyDefault.ConvertedProperty(
                    source = source,
                    conversion = conversion,
                )
            }
        }
    val isExcludedByAnySource =
        candidates.any { candidate ->
            isExcludedFromCopy(
                matchedProperty = candidate.conversion.sourceProperty,
                matchedSource = candidate.source,
                isExcluded = isExcluded,
            )
        }
    return if (isExcludedByAnySource) AutoCopyDefault.Excluded else candidates.lastOrNull()
}

/**
 * The near miss of the highest-priority source that has one, so a parameter is warned about once.
 * `null` when there is none, or when that candidate is `@Exclude`-marked (an explicit opt-out).
 */
context(options: CreamOptions)
private fun KSValueParameter.conversionNearMissOrNull(
    sources: List<KSClassDeclaration>,
    findMappedSourceProperty: FindMappedSourceProperty,
    isExcluded: IsExcluded,
): ValueClassConversionOutcome.NearMiss? {
    for (source in sources.asReversed()) {
        val outcome =
            findValueClassConversionOutcome(
                source = source,
                findMappedSourceProperty = findMappedSourceProperty,
            )
        val nearMiss = outcome as? ValueClassConversionOutcome.NearMiss ?: continue
        val isOptedOut =
            isExcludedFromCopy(
                matchedProperty = nearMiss.candidate,
                matchedSource = source,
                isExcluded = isExcluded,
            )
        return if (isOptedOut) null else nearMiss
    }
    return null
}

/**
 * Renders the default value, or returns `null` when the parameter has none. The properties of
 * [primarySource] are read through the receiver, those of any other source through the parameter
 * that carries it.
 */
internal fun AutoCopyDefault.defaultValueOrNull(
    primarySource: KSClassDeclaration,
    renderType: (KSType) -> String,
): String? =
    when (this) {
        is AutoCopyDefault.MatchedProperty ->
            property.accessedFrom(
                source = source,
                primarySource = primarySource,
            )

        is AutoCopyDefault.ConvertedProperty ->
            conversion.defaultValueExpression(
                sourceAccess =
                    conversion.sourceProperty.accessedFrom(
                        source = source,
                        primarySource = primarySource,
                    ),
                renderType = renderType,
            )

        is AutoCopyDefault.Excluded,
        is AutoCopyDefault.Unavailable,
        -> null
    }

private fun KSPropertyDeclaration.accessedFrom(
    source: KSClassDeclaration,
    primarySource: KSClassDeclaration,
): String {
    val qualifier =
        if (source == primarySource) {
            "this"
        } else {
            source.simpleName.asString().replaceFirstChar { it.lowercase() }
        }
    return "$qualifier.${simpleName.asString().escapeKotlinIdentifier()}"
}
