package me.tbsten.cream.ksp.feature.copyMapping.scenario

import me.tbsten.cream.CopyMapping
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.plusDeclarations
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios
import me.tbsten.cream.ksp.testing.poet.valueClass

/**
 * Automatic value class mapping (issue #21, opt-in via `cream.autoValueClassMapping`) via `@CopyMapping` holders:
 * library-to-library copies wrap / unwrap too, including the `canReverse` reverse-direction
 * function (forward wraps, reverse unwraps — same annotation, both directions in one golden).
 */
internal fun valueClassMappingScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        // Source `id: String` -> Target `id: DomainId`: id gets `= DomainId(this.id)`.
        "wrapIntoValueClass" labels
            copyMapping(
                holder = mappingHolder(),
                source =
                    dataClass(
                        name = "Source",
                        Prop("id"),
                        Prop("name"),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop(
                            name = "id",
                            type = classNameOf("DomainId"),
                        ),
                        Prop("name"),
                    ),
            ).plusDeclarations(valueClass("DomainId")),
        // Source `id: DomainId` -> Target `id: String`: id gets `= this.id.value`.
        "unwrapFromValueClass" labels
            copyMapping(
                holder = mappingHolder(),
                source =
                    dataClass(
                        name = "Source",
                        Prop(
                            name = "id",
                            type = classNameOf("DomainId"),
                        ),
                        Prop("name"),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("id"),
                        Prop("name"),
                    ),
            ).plusDeclarations(valueClass("DomainId")),
        // canReverse: the forward function wraps (`DomainId(this.id)`), the generated reverse
        // function unwraps (`this.id.value`).
        "canReverseWrapForwardUnwrapReverse" labels
            copyMapping(
                holder = mappingHolder(),
                source =
                    dataClass(
                        name = "Source",
                        Prop("id"),
                        Prop("name"),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop(
                            name = "id",
                            type = classNameOf("DomainId"),
                        ),
                        Prop("name"),
                    ),
                canReverse = true,
            ).plusDeclarations(valueClass("DomainId")),
        // properties = [Map("rawId", "id")] renames AND the types differ by the value class: the
        // remapped resolution converts too, `id: DomainId = DomainId(this.rawId)`.
        "propertiesRenamedWrap" labels
            copyMapping(
                holder = mappingHolder(),
                source =
                    dataClass(
                        name = "Source",
                        Prop("rawId"),
                        Prop("name"),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop(
                            name = "id",
                            type = classNameOf("DomainId"),
                        ),
                        Prop("name"),
                    ),
                properties =
                    listOf(
                        CopyMapping.Map(
                            source = "rawId",
                            target = "id",
                        ),
                    ),
            ).plusDeclarations(valueClass("DomainId")),
    )
