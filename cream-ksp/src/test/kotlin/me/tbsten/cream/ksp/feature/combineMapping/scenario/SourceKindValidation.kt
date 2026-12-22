package me.tbsten.cream.ksp.feature.combineMapping.scenario

import com.squareup.kotlinpoet.INT
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.sealedInterface
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

internal fun sourceKindValidationScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "insufficientSources" to
            combineMapping(
                holder = mappingHolder(),
                sources =
                    listOf(
                        dataClass(
                            name = "SourceA",
                            Prop("name"),
                        ),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("name"),
                        Prop(
                            name = "extra",
                            type = INT,
                        ),
                    ),
            ),
        "nonClassSource" to
            combineMapping(
                holder = mappingHolder(),
                sources =
                    listOf(
                        dataClass(
                            name = "SourceA",
                            Prop("name"),
                        ),
                        sealedInterface(
                            name = "SourceB",
                            "extra",
                        ),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("name"),
                        Prop("extra"),
                    ),
            ),
    )
