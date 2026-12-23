package me.tbsten.cream.ksp.feature.combineMapping.scenario

import com.squareup.kotlinpoet.INT
import me.tbsten.cream.CombineMapping
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

internal fun excludesScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "excludeSharedProp" labels
            combineMapping(
                holder = mappingHolder(),
                sources =
                    listOf(
                        dataClass(
                            name = "SourceA",
                            Prop("shared"),
                            Prop(
                                name = "sourceOnly",
                                type = INT,
                            ),
                        ),
                        partnerSource,
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("shared"),
                        Prop(
                            name = "sourceOnly",
                            type = INT,
                        ),
                        Prop(
                            name = "extra",
                            type = INT,
                        ),
                    ),
                excludes = listOf("shared"),
            ),
        "excludeMappedProperty" labels
            combineMapping(
                holder = mappingHolder(),
                sources =
                    listOf(
                        dataClass(
                            name = "SourceA",
                            Prop("sourceName"),
                            Prop("shared"),
                        ),
                        partnerSource,
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("targetName"),
                        Prop("shared"),
                        Prop(
                            name = "extra",
                            type = INT,
                        ),
                    ),
                properties =
                    listOf(
                        CombineMapping.Map(
                            source = "sourceName",
                            target = "targetName",
                        ),
                    ),
                excludes = listOf("targetName"),
            ),
        "excludeUnmatchedName" labels
            combineMapping(
                holder = mappingHolder(),
                sources =
                    listOf(
                        dataClass(
                            name = "SourceA",
                            Prop("shared"),
                        ),
                        partnerSource,
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("shared"),
                        Prop(
                            name = "extra",
                            type = INT,
                        ),
                    ),
                excludes = listOf("missing"),
            ),
    )
