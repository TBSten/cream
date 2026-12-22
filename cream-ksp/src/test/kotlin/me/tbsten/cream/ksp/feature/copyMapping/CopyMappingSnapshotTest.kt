package me.tbsten.cream.ksp.feature.copyMapping

import io.kotest.core.spec.style.FreeSpec
import me.tbsten.cream.ksp.feature.copyMapping.scenario.canReverseScenarios
import me.tbsten.cream.ksp.feature.copyMapping.scenario.constructorScenarios
import me.tbsten.cream.ksp.feature.copyMapping.scenario.excludesScenarios
import me.tbsten.cream.ksp.feature.copyMapping.scenario.funNameScenarios
import me.tbsten.cream.ksp.feature.copyMapping.scenario.genericsScenarios
import me.tbsten.cream.ksp.feature.copyMapping.scenario.kdocScenarios
import me.tbsten.cream.ksp.feature.copyMapping.scenario.layerModelMappingUseCase
import me.tbsten.cream.ksp.feature.copyMapping.scenario.mapScenarios
import me.tbsten.cream.ksp.feature.copyMapping.scenario.matchingScenarios
import me.tbsten.cream.ksp.feature.copyMapping.scenario.nestingScenarios
import me.tbsten.cream.ksp.feature.copyMapping.scenario.propertyShapeScenarios
import me.tbsten.cream.ksp.feature.copyMapping.scenario.repeatableScenarios
import me.tbsten.cream.ksp.feature.copyMapping.scenario.sourceKindScenarios
import me.tbsten.cream.ksp.feature.copyMapping.scenario.targetKindScenarios
import me.tbsten.cream.ksp.feature.copyMapping.scenario.valueClassMappingScenarios
import me.tbsten.cream.ksp.feature.copyMapping.scenario.visibilityScenarios
import me.tbsten.cream.ksp.options.CreamOptions
import me.tbsten.cream.ksp.testing.compile.runCompileSnapshotTest
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.generator.cream.validCreamOptions
import me.tbsten.cream.ksp.testing.generator.cream.valueClassMappingEnabledOnly
import me.tbsten.cream.ksp.testing.generator.labelOrThrow
import me.tbsten.cream.ksp.testing.generator.util.cartesian
import me.tbsten.cream.ksp.testing.generator.util.union

/**
 * Golden snapshot coverage for `@CopyMapping` (holder-annotated library 1↔1 copy). See `.claude/skills/cream-snapshot-test`.
 *
 * Intentionally NOT covered as snapshot cases (and why):
 * - `@Exclude` — `@CopyMapping` has none (source/target are external classes you cannot annotate);
 *   the annotation-level `excludes` argument covers the same semantics (`excludes` family).
 * - `typealias` source/target — `SnapshotScenario` can't carry a `TypeAliasSpec`; covered by integration `TypeAliasTest`.
 * - cross-package emission (source/target in a different package than the holder) — the snapshot
 *   harness emits a single `GeneratedPackage`, so this is covered by `CopyMappingEdgeUsageTest`
 *   (issue #145: the copy function lands in the holder package, never the source package).
 * - one-bad-annotation-suppresses-the-holder short-circuit + missing source/target diagnostics — pure misuse
 *   diagnostics, belong in `CopyMappingInvalidUsageTest`.
 * - `canReverse` × sealed target — both feed one `generatesMultipleFunctions` boolean and are covered individually
 *   (`canReverse` family + `targetKind/sealedInterfaceTarget`); they share the multi-fn reject path.
 *
 * `targetKind/sealedInterfaceTarget` pins the sealed-target fan-out: each generated leaf copy function attributes
 * generation to the `@CopyMapping`-annotated holder (`[Mapping]`), not the source class, per issue #144.
 *
 * UseCase cases pin the doc/use-case examples with default options:
 * - "UseCase/GetItemApiResponse Item to domain Item mapping" ← doc/use-case/model-mapping.md
 *   (the doc's `@Serializable` is omitted — kotlinx.serialization is not on the test classpath and is
 *   irrelevant to generation; `Instant` is `java.time.Instant` since kctfork compiles for JVM).
 */
internal class CopyMappingSnapshotTest :
    FreeSpec({
        "UseCase" - {
            "GetItemApiResponse Item to domain Item mapping" {
                runCompileSnapshotTest(
                    inputs = layerModelMappingUseCase().files,
                    options = CreamOptions.default,
                )
            }
        }

        "All patterns" - {
            cartesian(
                a =
                    union {
                        withNumberPrefix(length = 2) {
                            "sourceKind" case sourceKindScenarios()
                            "targetKind" case targetKindScenarios()
                            "nesting" case nestingScenarios()
                            "generics" case genericsScenarios()
                            "constructor" case constructorScenarios()
                            "propertyShape" case propertyShapeScenarios()
                            "matching" case matchingScenarios()
                            "map" case mapScenarios()
                            "canReverse" case canReverseScenarios()
                            "kdoc" case kdocScenarios()
                            "visibility" case visibilityScenarios()
                            "funName" case funNameScenarios()
                            "repeatable" case repeatableScenarios()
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
                        a = union { "14--valueClassMapping" case valueClassMappingScenarios() },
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
