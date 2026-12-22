package me.tbsten.cream.ksp.feature.copyTo.scenario

import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.generator.util.union
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf

internal val DOMAIN_ID = classNameOf("DomainId")
internal val NULLABLE_DOMAIN_ID = DOMAIN_ID.copy(nullable = true)

/**
 * Automatic value class mapping (issue #21, opt-in via `cream.autoValueClassMapping`) through `@CopyTo`. This family carries the
 * full core semantics matrix once — the conversion logic is shared by every annotation, so the
 * sibling families only pin their annotation-specific resolution (`.Map` flavor, `.Exclude`
 * flavor, source qualifiers):
 *
 * - the plain wrap / unwrap / type-mismatch trio,
 * - every nullability cell (nullable source, nullable target, nullable underlying — supported
 *   cells get `?.let { V(it) }` / `?.` defaults, unsound cells stay required and warn),
 * - chained value classes (`V2(V1(x))` / `x.rawId.value`),
 * - a typealias parameter type (the constructor call renders the resolved class),
 * - `.Map`-renamed conversion, `.Exclude` precedence (suppresses the conversion, no warning),
 * - determinism when both directions apply (unwrap wins),
 * - constructor / underlying-property visibility (private skips + warns, internal in-module works),
 * - mixed conversion (unwrap + re-wrap between two value classes) never happens.
 */
internal fun valueClassMappingScenarios(): Generator<SnapshotScenario> =
    union(
        valueClassDirectionScenarios(),
        valueClassWrapNullabilityScenarios(),
        valueClassUnwrapNullabilityScenarios(),
        valueClassChainScenarios(),
        valueClassAnnotationScenarios(),
        valueClassVisibilityScenarios(),
    )
