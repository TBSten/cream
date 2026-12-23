package me.tbsten.cream.ksp.feature.combineMapping.scenario

import com.squareup.kotlinpoet.BOOLEAN
import com.squareup.kotlinpoet.DOUBLE
import com.squareup.kotlinpoet.INT
import me.tbsten.cream.CombineMapping
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

internal fun multiSourceScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "twoSources" labels
            combineMapping(
                holder = mappingHolder(),
                sources =
                    listOf(
                        dataClass(
                            name = "SourceA",
                            Prop("propertyA"),
                        ),
                        dataClass(
                            name = "SourceB",
                            Prop(
                                name = "propertyB",
                                type = INT,
                            ),
                        ),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("propertyA"),
                        Prop(
                            name = "propertyB",
                            type = INT,
                        ),
                        Prop(
                            name = "propertyC",
                            type = BOOLEAN,
                        ),
                    ),
            ),
        "threeSources" labels
            combineMapping(
                holder = mappingHolder(),
                sources =
                    listOf(
                        dataClass(
                            name = "SourceA",
                            Prop("propertyA"),
                        ),
                        dataClass(
                            name = "SourceB",
                            Prop(
                                name = "propertyB",
                                type = INT,
                            ),
                        ),
                        dataClass(
                            name = "SourceC",
                            Prop(
                                name = "propertyC",
                                type = BOOLEAN,
                            ),
                        ),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("propertyA"),
                        Prop(
                            name = "propertyB",
                            type = INT,
                        ),
                        Prop(
                            name = "propertyC",
                            type = BOOLEAN,
                        ),
                        Prop(
                            name = "propertyD",
                            type = DOUBLE,
                        ),
                    ),
            ),
        "overlappingProperty" labels
            combineMapping(
                holder = mappingHolder(),
                sources =
                    listOf(
                        dataClass(
                            name = "SourceA",
                            Prop("shared"),
                            Prop(
                                name = "uniqueA",
                                type = INT,
                            ),
                        ),
                        dataClass(
                            name = "SourceB",
                            Prop("shared"),
                            Prop(
                                name = "uniqueB",
                                type = BOOLEAN,
                            ),
                        ),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("shared"),
                        Prop(
                            name = "uniqueA",
                            type = INT,
                        ),
                        Prop(
                            name = "uniqueB",
                            type = BOOLEAN,
                        ),
                    ),
            ),
        "mapAcrossSources" labels
            combineMapping(
                holder = mappingHolder(),
                sources =
                    listOf(
                        dataClass(
                            name = "SourceA",
                            Prop("fromA"),
                        ),
                        dataClass(
                            name = "SourceB",
                            Prop("originalB"),
                            Prop(
                                name = "extra",
                                type = INT,
                            ),
                        ),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("fromA"),
                        Prop("renamed"),
                        Prop(
                            name = "extra",
                            type = INT,
                        ),
                    ),
                properties =
                    listOf(
                        CombineMapping.Map(
                            source = "originalB",
                            target = "renamed",
                        ),
                    ),
            ),
    )
