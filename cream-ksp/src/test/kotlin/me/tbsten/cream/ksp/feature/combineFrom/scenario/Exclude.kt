package me.tbsten.cream.ksp.feature.combineFrom.scenario

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.INT
import me.tbsten.cream.CombineFrom
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

private val EXCLUDE = AnnotationSpec.builder(CombineFrom.Exclude::class).build()

internal fun excludeScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "excludedProperty" to
            combineFrom(
                target =
                    dataClass(
                        name = "Target",
                        Prop("name"),
                        Prop(
                            name = "count",
                            type = INT,
                            paramAnnotation = EXCLUDE,
                        ),
                        Prop(
                            name = "extra",
                            type = INT,
                        ),
                    ),
                dataClass(
                    name = "SourceA",
                    Prop("name"),
                    Prop(
                        name = "count",
                        type = INT,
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
        "excludeNoEffect" to
            combineFrom(
                target =
                    dataClass(
                        name = "Target",
                        Prop("name"),
                        Prop(
                            name = "targetOnly",
                            type = INT,
                            paramAnnotation = EXCLUDE,
                        ),
                        Prop(
                            name = "extra",
                            type = INT,
                        ),
                    ),
                dataClass(
                    name = "SourceA",
                    Prop("name"),
                ),
                dataClass(
                    name = "SourceB",
                    Prop(
                        name = "extra",
                        type = INT,
                    ),
                ),
            ),
    )
