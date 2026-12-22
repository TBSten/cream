package me.tbsten.cream.ksp.feature.combineMapping.scenario

import com.squareup.kotlinpoet.INT
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

private val partnerSource =
    dataClass(
        name = "SourceB",
        Prop(
            name = "extra",
            type = INT,
        ),
    )

internal fun mapScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "singleMapping" to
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
                properties = listOf("sourceName" to "targetName"),
            ),
        "multipleMappings" to
            combineMapping(
                holder = mappingHolder(),
                sources =
                    listOf(
                        dataClass(
                            name = "SourceA",
                            Prop("firstSource"),
                            Prop(
                                name = "secondSource",
                                type = INT,
                            ),
                        ),
                        partnerSource,
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("firstTarget"),
                        Prop(
                            name = "secondTarget",
                            type = INT,
                        ),
                        Prop(
                            name = "extra",
                            type = INT,
                        ),
                    ),
                properties =
                    listOf(
                        "firstSource" to "firstTarget",
                        "secondSource" to "secondTarget",
                    ),
            ),
        "mapToNonexistentProperty" to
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
                properties = listOf("missing" to "targetName"),
            ),
        "mapOverridesNameMatch" to
            combineMapping(
                holder = mappingHolder(),
                sources =
                    listOf(
                        dataClass(
                            name = "SourceA",
                            Prop("alpha"),
                            Prop("beta"),
                        ),
                        partnerSource,
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("alpha"),
                        Prop(
                            name = "extra",
                            type = INT,
                        ),
                    ),
                properties = listOf("beta" to "alpha"),
            ),
    )
