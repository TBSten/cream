package me.tbsten.cream.ksp.feature.combineMapping.scenario

import com.squareup.kotlinpoet.INT
import com.squareup.kotlinpoet.STRING
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

internal fun matchingScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "typeIncompatible" labels
            combineMapping(
                holder = mappingHolder(),
                sources =
                    listOf(
                        dataClass(
                            name = "SourceA",
                            Prop(
                                name = "value",
                                type = STRING,
                            ),
                        ),
                        dataClass(
                            name = "SourceB",
                            Prop(
                                name = "extra",
                                type = INT,
                            ),
                        ),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop(
                            name = "value",
                            type = INT,
                        ),
                        Prop(
                            name = "extra",
                            type = INT,
                        ),
                    ),
            ),
    )
