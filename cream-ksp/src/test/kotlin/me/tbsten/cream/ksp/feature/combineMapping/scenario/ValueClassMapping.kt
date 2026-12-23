package me.tbsten.cream.ksp.feature.combineMapping.scenario

import me.tbsten.cream.CombineMapping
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
 * Automatic value class mapping (issue #21, opt-in via `cream.autoValueClassMapping`) via `@CombineMapping` holders:
 * the N→1 combine wrap / unwrap picks the right source qualifier (`this.` for the primary source,
 * `sourceB.` for a secondary source).
 */
internal fun valueClassMappingScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        // Primary SourceA `id: String` -> Target `id: DomainId`: id gets `= DomainId(this.id)`.
        "wrapIntoValueClass" labels
            combineMapping(
                holder = mappingHolder(),
                sources =
                    listOf(
                        dataClass(
                            name = "SourceA",
                            Prop("id"),
                        ),
                        dataClass(
                            name = "SourceB",
                            Prop("name"),
                        ),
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
        // Secondary SourceB `id: DomainId` -> Target `id: String`: id gets `= sourceB.id.value`.
        "unwrapFromSecondarySource" labels
            combineMapping(
                holder = mappingHolder(),
                sources =
                    listOf(
                        dataClass(
                            name = "SourceA",
                            Prop("name"),
                        ),
                        dataClass(
                            name = "SourceB",
                            Prop(
                                name = "id",
                                type = classNameOf("DomainId"),
                            ),
                        ),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("id"),
                        Prop("name"),
                    ),
            ).plusDeclarations(valueClass("DomainId")),
        // properties = [Map("rawId", "id")] renames AND the types differ by the value class: the
        // remapped resolution converts too, `id: DomainId = DomainId(this.rawId)`.
        "propertiesRenamedWrap" labels
            combineMapping(
                holder = mappingHolder(),
                sources =
                    listOf(
                        dataClass(
                            name = "SourceA",
                            Prop("rawId"),
                        ),
                        dataClass(
                            name = "SourceB",
                            Prop("name"),
                        ),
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
                        CombineMapping.Map(
                            source = "rawId",
                            target = "id",
                        ),
                    ),
            ).plusDeclarations(valueClass("DomainId")),
    )
