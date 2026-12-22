package me.tbsten.cream.ksp.feature.combineTo.scenario

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.INT
import com.squareup.kotlinpoet.KModifier.VALUE
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.clazz
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.sealedInterface
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

private val JVM_INLINE =
    AnnotationSpec
        .builder(
            ClassName(
                "kotlin.jvm",
                "JvmInline",
            ),
        ).build()

internal fun sourceKindScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "valueClassSource" to
            combinedInto(
                target =
                    dataClass(
                        name = "Target",
                        Prop("value"),
                        Prop(
                            name = "extra",
                            type = INT,
                        ),
                    ),
                clazz(
                    name = "SourceA",
                    Prop("value"),
                    modifiers = listOf(VALUE),
                    annotations = listOf(JVM_INLINE),
                ),
                dataClass(
                    name = "SourceB",
                    Prop(
                        name = "extra",
                        type = INT,
                    ),
                ),
            ),
        "plainClassSource" to
            combinedInto(
                target =
                    dataClass(
                        name = "Target",
                        Prop("name"),
                        Prop(
                            name = "extra",
                            type = INT,
                        ),
                    ),
                clazz(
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
        "sealedInterfaceSource" to
            combinedInto(
                target =
                    dataClass(
                        name = "Target",
                        Prop("name"),
                        Prop(
                            name = "extra",
                            type = INT,
                        ),
                    ),
                sealedInterface(
                    name = "SourceA",
                    "name",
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
