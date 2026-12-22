package me.tbsten.cream.ksp.feature.copyMapping.scenario

import com.squareup.kotlinpoet.INT
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

internal fun mapScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "singleMapping" to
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
                properties = listOf("sourceName" to "targetName"),
            ),
        "multipleMappings" to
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
                        "firstSource" to "firstTarget",
                        "secondSource" to "secondTarget",
                    ),
            ),
        "mapToNonexistentProperty" to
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
                properties = listOf("missing" to "targetName"),
            ),
        "mapOverridesNameMatch" to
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
                properties = listOf("beta" to "alpha"),
            ),
    )
