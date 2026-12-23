package me.tbsten.cream.ksp.feature.combineTo.scenario

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.INT
import com.squareup.kotlinpoet.KModifier.DATA
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.clazz
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

private fun deprecated(message: String): AnnotationSpec =
    AnnotationSpec
        .builder(Deprecated::class)
        .addMember(
            format = "%S",
            message,
        ).build()

internal fun deprecatedScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "perSourcePrecedence" labels
            combinedInto(
                target =
                    dataClass(
                        name = "Target",
                        Prop("shared"),
                        Prop(
                            name = "legacy",
                            type = INT,
                        ),
                        Prop(
                            name = "extra",
                            type = INT,
                        ),
                    ),
                dataClass(
                    name = "SourceA",
                    Prop("shared"),
                    Prop(
                        name = "legacy",
                        type = INT,
                        paramAnnotation = deprecated("a-prop"),
                    ),
                ),
                clazz(
                    name = "SourceB",
                    Prop(
                        name = "extra",
                        type = INT,
                    ),
                    modifiers = listOf(DATA),
                    annotations = listOf(deprecated("b-class")),
                ),
            ),
    )
