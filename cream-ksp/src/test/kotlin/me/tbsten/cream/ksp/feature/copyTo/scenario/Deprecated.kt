package me.tbsten.cream.ksp.feature.copyTo.scenario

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

private fun deprecated(
    message: String,
    level: DeprecationLevel? = null,
): AnnotationSpec =
    AnnotationSpec
        .builder(Deprecated::class)
        .addMember(
            format = "%S",
            message,
        ).apply {
            if (level != null) {
                addMember(
                    format = "level = %T.%L",
                    DeprecationLevel::class,
                    level.name,
                )
            }
        }.build()

internal fun deprecatedScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "deprecatedSourceClass" labels
            copyTo(
                source =
                    clazz(
                        name = "Source",
                        Prop("name"),
                        modifiers = listOf(DATA),
                        annotations = listOf(deprecated("use Target instead")),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("name"),
                    ),
            ),
        "deprecationLevelError" labels
            copyTo(
                source =
                    dataClass(
                        name = "Source",
                        Prop("name"),
                        Prop(
                            name = "legacy",
                            type = INT,
                            paramAnnotation =
                                deprecated(
                                    message = "removed",
                                    level = DeprecationLevel.ERROR,
                                ),
                        ),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("name"),
                    ),
            ),
        "deprecatedSourceProperty" labels
            copyTo(
                source =
                    dataClass(
                        name = "Source",
                        Prop("name"),
                        Prop(
                            name = "legacy",
                            type = INT,
                            paramAnnotation = deprecated("gone"),
                        ),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("name"),
                        Prop(
                            name = "legacy",
                            type = INT,
                        ),
                    ),
            ),
    )
