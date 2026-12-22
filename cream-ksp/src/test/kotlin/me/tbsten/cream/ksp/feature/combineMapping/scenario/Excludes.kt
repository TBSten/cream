package me.tbsten.cream.ksp.feature.combineMapping.scenario

import com.squareup.kotlinpoet.INT
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

private val excludePartnerSource =
    dataClass(
        name = "SourceB",
        Prop(
            name = "extra",
            type = INT,
        ),
    )

internal fun excludesScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "excludeSharedProp" to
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
                        excludePartnerSource,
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
        "excludeMappedProperty" to
            combineMapping(
                holder = mappingHolder(),
                sources =
                    listOf(
                        dataClass(
                            name = "SourceA",
                            Prop("sourceName"),
                            Prop("shared"),
                        ),
                        excludePartnerSource,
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
                properties = listOf("sourceName" to "targetName"),
                excludes = listOf("targetName"),
            ),
        "excludeUnmatchedName" to
            combineMapping(
                holder = mappingHolder(),
                sources =
                    listOf(
                        dataClass(
                            name = "SourceA",
                            Prop("shared"),
                        ),
                        excludePartnerSource,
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
