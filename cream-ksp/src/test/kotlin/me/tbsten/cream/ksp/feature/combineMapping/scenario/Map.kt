package me.tbsten.cream.ksp.feature.combineMapping.scenario

import com.squareup.kotlinpoet.INT
import me.tbsten.cream.CombineMapping
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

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
                properties =
                    listOf(
                        CombineMapping.Map(
                            source = "sourceName",
                            target = "targetName",
                        ),
                    ),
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
                        CombineMapping.Map(
                            source = "firstSource",
                            target = "firstTarget",
                        ),
                        CombineMapping.Map(
                            source = "secondSource",
                            target = "secondTarget",
                        ),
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
                properties =
                    listOf(
                        CombineMapping.Map(
                            source = "missing",
                            target = "targetName",
                        ),
                    ),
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
                properties =
                    listOf(
                        CombineMapping.Map(
                            source = "beta",
                            target = "alpha",
                        ),
                    ),
            ),
    )
