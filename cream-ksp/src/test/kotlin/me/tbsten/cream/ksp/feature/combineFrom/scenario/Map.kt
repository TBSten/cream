package me.tbsten.cream.ksp.feature.combineFrom.scenario

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.INT
import me.tbsten.cream.CombineFrom
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

private fun mapAnno(vararg sourcePropertyNames: String): AnnotationSpec =
    AnnotationSpec
        .builder(CombineFrom.Map::class)
        .apply {
            sourcePropertyNames.forEach {
                addMember(
                    "%S",
                    it,
                )
            }
        }.build()

internal fun mapScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "singleMapping" to
            combineFrom(
                target =
                    dataClass(
                        name = "Target",
                        Prop(
                            name = "targetName",
                            paramAnnotation = mapAnno("sourceName"),
                        ),
                        Prop("shared"),
                        Prop(
                            name = "extra",
                            type = INT,
                        ),
                    ),
                dataClass(
                    name = "SourceA",
                    Prop("sourceName"),
                    Prop("shared"),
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
            combineFrom(
                target =
                    dataClass(
                        name = "Target",
                        Prop(
                            name = "first",
                            paramAnnotation = mapAnno("a"),
                        ),
                        Prop(
                            name = "second",
                            paramAnnotation = mapAnno("b"),
                        ),
                        Prop(
                            name = "extra",
                            type = INT,
                        ),
                    ),
                dataClass(
                    name = "SourceA",
                    Prop("a"),
                    Prop("b"),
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
