package me.tbsten.cream.ksp.feature.combineMapping.scenario

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.INT
import com.squareup.kotlinpoet.KModifier.VALUE
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeSpec
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.clazz
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios
import me.tbsten.cream.ksp.testing.poet.valueClass

private fun annotationClassSource(
    name: String,
    prop: String,
): TypeSpec =
    TypeSpec
        .annotationBuilder(name)
        .primaryConstructor(
            FunSpec
                .constructorBuilder()
                .addParameter(
                    name = prop,
                    type = STRING,
                ).build(),
        ).addProperty(
            PropertySpec
                .builder(
                    name = prop,
                    type = STRING,
                ).initializer(prop)
                .build(),
        ).build()

internal fun sourceKindScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "valueClassSource" labels
            combineMapping(
                holder = mappingHolder(),
                sources =
                    listOf(
                        valueClass("SourceA"),
                        partnerSource,
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("value"),
                        Prop(
                            name = "extra",
                            type = INT,
                        ),
                    ),
            ),
        "plainClassSource" labels
            combineMapping(
                holder = mappingHolder(),
                sources =
                    listOf(
                        clazz(
                            name = "SourceA",
                            Prop("name"),
                        ),
                        partnerSource,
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
        "annotationClassSource" labels
            combineMapping(
                holder = mappingHolder(),
                sources =
                    listOf(
                        annotationClassSource(
                            name = "SourceA",
                            prop = "value",
                        ),
                        partnerSource,
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("value"),
                        Prop(
                            name = "extra",
                            type = INT,
                        ),
                    ),
            ),
    )
