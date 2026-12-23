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
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.sealedInterface
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios
import me.tbsten.cream.ksp.testing.poet.valueClass

internal fun sourceKindScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "valueClassSource" labels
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
                valueClass("SourceA"),
                dataClass(
                    name = "SourceB",
                    Prop(
                        name = "extra",
                        type = INT,
                    ),
                ),
            ),
        "plainClassSource" labels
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
        "sealedInterfaceSource" labels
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
