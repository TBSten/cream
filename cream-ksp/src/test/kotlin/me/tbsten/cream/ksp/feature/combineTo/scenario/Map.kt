package me.tbsten.cream.ksp.feature.combineTo.scenario

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.INT
import me.tbsten.cream.CombineTo
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

private fun mapAnno(vararg targetPropertyNames: String): AnnotationSpec =
    AnnotationSpec
        .builder(CombineTo.Map::class)
        .apply {
            targetPropertyNames.forEach {
                addMember(
                    "%S",
                    it,
                )
            }
        }.build()

internal fun mapScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "singleMapping" to
            combinedInto(
                target =
                    dataClass(
                        name = "Target",
                        Prop("targetName"),
                        Prop(
                            name = "extra",
                            type = INT,
                        ),
                    ),
                dataClass(
                    name = "SourceA",
                    Prop(
                        name = "sourceName",
                        paramAnnotation = mapAnno("targetName"),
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
        "multipleMappings" to
            combinedInto(
                target =
                    dataClass(
                        name = "Target",
                        Prop("first"),
                        Prop("second"),
                        Prop(
                            name = "extra",
                            type = INT,
                        ),
                    ),
                dataClass(
                    name = "SourceA",
                    Prop(
                        name = "value",
                        paramAnnotation =
                            mapAnno(
                                "first",
                                "second",
                            ),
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
    )
