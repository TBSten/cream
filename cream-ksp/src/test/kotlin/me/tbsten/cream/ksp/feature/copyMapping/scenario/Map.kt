package me.tbsten.cream.ksp.feature.copyMapping.scenario

import com.squareup.kotlinpoet.INT
import me.tbsten.cream.CopyMapping
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

internal fun mapScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "singleMapping" labels
            copyMapping(
                holder = mappingHolder(),
                source =
                    dataClass(
                        name = "Source",
                        Prop("sourceName"),
                        Prop("shared"),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("targetName"),
                        Prop("shared"),
                    ),
                properties =
                    listOf(
                        CopyMapping.Map(
                            source = "sourceName",
                            target = "targetName",
                        ),
                    ),
            ),
        "multipleMappings" labels
            copyMapping(
                holder = mappingHolder(),
                source =
                    dataClass(
                        name = "Source",
                        Prop("firstSource"),
                        Prop(
                            name = "secondSource",
                            type = INT,
                        ),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("firstTarget"),
                        Prop(
                            name = "secondTarget",
                            type = INT,
                        ),
                    ),
                properties =
                    listOf(
                        CopyMapping.Map(
                            source = "firstSource",
                            target = "firstTarget",
                        ),
                        CopyMapping.Map(
                            source = "secondSource",
                            target = "secondTarget",
                        ),
                    ),
            ),
        "mapToNonexistentProperty" labels
            copyMapping(
                holder = mappingHolder(),
                source =
                    dataClass(
                        name = "Source",
                        Prop("sourceName"),
                        Prop("shared"),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("targetName"),
                        Prop("shared"),
                    ),
                properties =
                    listOf(
                        CopyMapping.Map(
                            source = "missing",
                            target = "targetName",
                        ),
                    ),
            ),
        "mapOverridesNameMatch" labels
            copyMapping(
                holder = mappingHolder(),
                source =
                    dataClass(
                        name = "Source",
                        Prop("alpha"),
                        Prop("beta"),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("alpha"),
                    ),
                properties =
                    listOf(
                        CopyMapping.Map(
                            source = "beta",
                            target = "alpha",
                        ),
                    ),
            ),
    )
