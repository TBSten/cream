package me.tbsten.cream.ksp.feature.copyMapping.scenario

import com.squareup.kotlinpoet.BOOLEAN
import com.squareup.kotlinpoet.INT
import me.tbsten.cream.CopyMapping
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

internal fun excludesScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "excludeSharedProp" labels
            copyMapping(
                holder = mappingHolder(),
                source =
                    dataClass(
                        name = "Source",
                        Prop("shared"),
                        Prop(
                            name = "sourceOnly",
                            type = INT,
                        ),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("shared"),
                        Prop(
                            name = "targetOnly",
                            type = BOOLEAN,
                        ),
                    ),
                excludes = listOf("shared"),
            ),
        "excludeMappedProperty" labels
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
                excludes = listOf("targetName"),
            ),
        "excludeUnmatchedName" labels
            copyMapping(
                holder = mappingHolder(),
                source =
                    dataClass(
                        name = "Source",
                        Prop("shared"),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("shared"),
                        Prop(
                            name = "targetOnly",
                            type = BOOLEAN,
                        ),
                    ),
                excludes = listOf("missing"),
            ),
        "excludeSharedPropWithCanReverse" labels
            copyMapping(
                holder = mappingHolder(),
                source =
                    dataClass(
                        name = "Source",
                        Prop("shared"),
                        Prop(
                            name = "sourceOnly",
                            type = INT,
                        ),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("shared"),
                        Prop(
                            name = "targetOnly",
                            type = BOOLEAN,
                        ),
                    ),
                canReverse = true,
                excludes = listOf("shared"),
            ),
        "excludeMappedPropertyWithCanReverse" labels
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
                canReverse = true,
                properties =
                    listOf(
                        CopyMapping.Map(
                            source = "sourceName",
                            target = "targetName",
                        ),
                    ),
                excludes = listOf("targetName"),
            ),
        // The unmatched warning must fire ONCE (not once per direction) and name the entry as
        // the user wrote it, even though the reverse pass evaluates a Map-translated spelling.
        "excludeUnmatchedNameWithCanReverse" labels
            copyMapping(
                holder = mappingHolder(),
                source =
                    dataClass(
                        name = "Source",
                        Prop("shared"),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("shared"),
                        Prop(
                            name = "targetOnly",
                            type = BOOLEAN,
                        ),
                    ),
                canReverse = true,
                excludes = listOf("missing"),
            ),
    )
