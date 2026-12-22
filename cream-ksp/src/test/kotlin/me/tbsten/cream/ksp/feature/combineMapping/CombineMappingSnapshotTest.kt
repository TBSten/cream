package me.tbsten.cream.ksp.feature.combineMapping

import io.kotest.core.spec.style.FreeSpec
import me.tbsten.cream.ksp.feature.combineMapping.scenario.excludesScenarios
import me.tbsten.cream.ksp.feature.combineMapping.scenario.funNameScenarios
import me.tbsten.cream.ksp.feature.combineMapping.scenario.genericsScenarios
import me.tbsten.cream.ksp.feature.combineMapping.scenario.kdocScenarios
import me.tbsten.cream.ksp.feature.combineMapping.scenario.mapScenarios
import me.tbsten.cream.ksp.feature.combineMapping.scenario.matchingScenarios
import me.tbsten.cream.ksp.feature.combineMapping.scenario.multiSourceScenarios
import me.tbsten.cream.ksp.feature.combineMapping.scenario.propertyShapeScenarios
import me.tbsten.cream.ksp.feature.combineMapping.scenario.repeatableScenarios
import me.tbsten.cream.ksp.feature.combineMapping.scenario.sourceKindScenarios
import me.tbsten.cream.ksp.feature.combineMapping.scenario.sourceKindValidationScenarios
import me.tbsten.cream.ksp.feature.combineMapping.scenario.targetKindScenarios
import me.tbsten.cream.ksp.feature.combineMapping.scenario.valueClassMappingScenarios
import me.tbsten.cream.ksp.feature.combineMapping.scenario.visibilityScenarios
import me.tbsten.cream.ksp.testing.compile.runCompileSnapshotTest
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.generator.cream.validCreamOptions
import me.tbsten.cream.ksp.testing.generator.cream.valueClassMappingEnabledOnly
import me.tbsten.cream.ksp.testing.generator.labelOrThrow
import me.tbsten.cream.ksp.testing.generator.util.cartesian
import me.tbsten.cream.ksp.testing.generator.util.union

/**
 * Golden snapshot coverage for `@CombineMapping` (holder-annotated library N→1 combine). See `.claude/skills/cream-snapshot-test`.
 *
 * Intentionally NOT covered as snapshot cases (and why):
 * - `@Exclude` — `@CombineMapping` has none (sources/target are external classes you cannot annotate);
 *   the annotation-level `excludes` argument covers the same semantics (`excludes` family).
 * - `canReverse` — N→1 is not invertible. N/A.
 * - sealed / interface / object SOURCES — rejected by source-kind validation (`sourceKindValidation/nonClassSource`),
 *   so they are reject cases, not positive `sourceKind` cases.
 * - annotation-class source ACCEPTED — allowed but degenerate; the scenario builders don't emit one → EdgeUsage.
 * - No `zeroProps` — an empty `data class` is illegal Kotlin (and ≥2 sources are required anyway).
 * - `funName` is literal+token only (no multi-target reject) — exactly one function per annotation, so a plain
 *   literal is always legal.
 * - nesting / constructor families — redundant with combineTo's shared core (FQ resolution / per-ctor loop).
 * - `typealias` sources/target — `SnapshotScenario` can't carry a `TypeAliasSpec` → integration `TypeAliasTest`.
 * - cross-package `@Repeatable` multi-file grouping (`groupBy { sourceClasses.first().packageName }`) + the
 *   one-bad-annotation-suppresses-the-holder short-circuit — a single `GeneratedPackage` can't express
 *   multi-package input → EdgeUsage / InvalidUsage.
 * - #132 (combine target validation) is FROZEN as `// TODO(#132)` goldens, not patched.
 */
internal class CombineMappingSnapshotTest :
    FreeSpec({
        "All patterns" - {
            cartesian(
                a =
                    union {
                        withNumberPrefix(length = 2) {
                            "sourceKind" case sourceKindScenarios()
                            "targetKind" case targetKindScenarios()
                            "multiSource" case multiSourceScenarios()
                            "generics" case genericsScenarios()
                            "propertyShape" case propertyShapeScenarios()
                            "matching" case matchingScenarios()
                            "map" case mapScenarios()
                            "kdoc" case kdocScenarios()
                            "visibility" case visibilityScenarios()
                            "funName" case funNameScenarios()
                            "repeatable" case repeatableScenarios()
                            "sourceKindValidation" case sourceKindValidationScenarios()
                            "excludes" case excludesScenarios()
                        }
                    },
                b = Generator.validCreamOptions(),
                label = { scenarioLabel, optionsLabel -> "option=$optionsLabel/$scenarioLabel" },
            ).representativeValues()
                .plus(
                    // valueClassMapping asks for autoValueClassMapping=true (the conversion is
                    // opt-in) and runs under that one set alone: no other project option can move a
                    // conversion default, so further sets' goldens would differ in nothing but the
                    // echoed options, the generated name and its visibility modifier — each already
                    // pinned by this suite's own funName / visibility family.
                    cartesian(
                        a = union { "13--valueClassMapping" case valueClassMappingScenarios() },
                        b = Generator.valueClassMappingEnabledOnly(),
                        label = { scenarioLabel, optionsLabel -> "option=$optionsLabel/$scenarioLabel" },
                    ).representativeValues(),
                ).forEach { snapshotCase ->
                    val testCaseName = snapshotCase.labelOrThrow()
                    val (scenario, creamOptions) = snapshotCase.value

                    testCaseName {
                        runCompileSnapshotTest(
                            inputs = scenario.files,
                            options = creamOptions,
                        )
                    }
                }
        }
    })
