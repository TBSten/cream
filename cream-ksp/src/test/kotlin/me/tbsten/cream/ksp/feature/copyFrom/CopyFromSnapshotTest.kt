package me.tbsten.cream.ksp.feature.copyFrom

import io.kotest.core.spec.style.FreeSpec
import me.tbsten.cream.ksp.feature.copyFrom.scenario.constructorScenarios
import me.tbsten.cream.ksp.feature.copyFrom.scenario.excludeScenarios
import me.tbsten.cream.ksp.feature.copyFrom.scenario.funNameScenarios
import me.tbsten.cream.ksp.feature.copyFrom.scenario.genericsScenarios
import me.tbsten.cream.ksp.feature.copyFrom.scenario.itemDetailTransitionsFromTargetsUseCase
import me.tbsten.cream.ksp.feature.copyFrom.scenario.kdocScenarios
import me.tbsten.cream.ksp.feature.copyFrom.scenario.mapScenarios
import me.tbsten.cream.ksp.feature.copyFrom.scenario.matchingScenarios
import me.tbsten.cream.ksp.feature.copyFrom.scenario.nestingScenarios
import me.tbsten.cream.ksp.feature.copyFrom.scenario.propertyShapeScenarios
import me.tbsten.cream.ksp.feature.copyFrom.scenario.sourceKindScenarios
import me.tbsten.cream.ksp.feature.copyFrom.scenario.targetKindScenarios
import me.tbsten.cream.ksp.feature.copyFrom.scenario.valueClassMappingScenarios
import me.tbsten.cream.ksp.feature.copyFrom.scenario.visibilityScenarios
import me.tbsten.cream.ksp.options.CreamOptions
import me.tbsten.cream.ksp.testing.compile.runCompileSnapshotTest
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.generator.cream.validCreamOptions
import me.tbsten.cream.ksp.testing.generator.cream.valueClassMappingEnabledOnly
import me.tbsten.cream.ksp.testing.generator.labelOrThrow
import me.tbsten.cream.ksp.testing.generator.util.cartesian
import me.tbsten.cream.ksp.testing.generator.util.union

/**
 * Golden snapshot coverage for `@CopyFrom` (target-annotated 1→1 copy). See `.claude/skills/cream-snapshot-test`.
 *
 * Intentionally NOT covered as snapshot cases (and why):
 * - `typealias` source/target — `SnapshotScenario` holds only `List<TypeSpec>`, not `TypeAliasSpec`; covered by
 *   integration `test/.../copyFrom/TypeAliasTest.kt`.
 * - `@CopyFrom.Map` on a `TYPE_PARAMETER` — KotlinPoet can't render it; the VALUE_PARAMETER `map` family covers it.
 * - No `repeatable` / `multiSource` families — `@CopyFrom` is not `@Repeatable` and is 1→1.
 *
 * `targetKind/sealedInterfaceTarget` pins the sealed-target fan-out: each generated leaf copy function attributes
 * generation to the `@CopyFrom`-annotated target (`[Target]`), per issue #144.
 *
 * UseCase cases pin the doc/use-case examples with default options:
 * - "UseCase/ItemDetailUiState transitions declared on targets" — mirror of
 *   doc/use-case/ui-state-management-by-sealed-class/01.md with `@CopyFrom(Loading::class)` on Success / Error
 *   instead of `@CopyTo` on Loading (no doc article of its own; requested as the copyFrom counterpart).
 */
internal class CopyFromSnapshotTest :
    FreeSpec({
        "UseCase" - {
            "ItemDetailUiState transitions declared on targets" {
                runCompileSnapshotTest(
                    inputs = itemDetailTransitionsFromTargetsUseCase().files,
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
                            "exclude" case excludeScenarios()
                            "kdoc" case kdocScenarios()
                            "visibility" case visibilityScenarios()
                            "funName" case funNameScenarios()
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
                        a = union { "12--valueClassMapping" case valueClassMappingScenarios() },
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
