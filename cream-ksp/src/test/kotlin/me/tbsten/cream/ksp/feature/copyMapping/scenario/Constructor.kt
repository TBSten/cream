package me.tbsten.cream.ksp.feature.copyMapping.scenario

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.INT
import com.squareup.kotlinpoet.KModifier.VARARG
import com.squareup.kotlinpoet.ParameterSpec
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeSpec
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

private fun varargTarget(): TypeSpec =
    TypeSpec
        .classBuilder("Target")
        .primaryConstructor(
            FunSpec
                .constructorBuilder()
                .addParameter(
                    name = "name",
                    type = STRING,
                ).addParameter(
                    ParameterSpec
                        .builder(
                            name = "values",
                            type = INT,
                            VARARG,
                        ).build(),
                ).build(),
        ).addProperty(
            PropertySpec
                .builder(
                    name = "name",
                    type = STRING,
                ).initializer("name")
                .build(),
        ).build()

internal fun constructorScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "multipleConstructors" labels
            copyMapping(
                holder = mappingHolder(),
                source =
                    dataClass(
                        name = "Source",
                        Prop("name"),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("name"),
                        Prop(
                            name = "extra",
                            type = INT,
                        ),
                        secondaryConstructors =
                            listOf(
                                FunSpec
                                    .constructorBuilder()
                                    .addParameter(
                                        name = "name",
                                        type = STRING,
                                    ).callThisConstructor(
                                        "name",
                                        "0",
                                    ).build(),
                                FunSpec
                                    .constructorBuilder()
                                    .callThisConstructor(
                                        "\"\"",
                                        "0",
                                    ).build(),
                            ),
                    ),
            ),
        "varargParameter" labels
            copyMapping(
                holder = mappingHolder(),
                source =
                    dataClass(
                        name = "Source",
                        Prop("name"),
                    ),
                target = varargTarget(),
            ),
        "varargMatchedPrimitiveArray" labels
            copyMapping(
                holder = mappingHolder(),
                source =
                    dataClass(
                        name = "Source",
                        Prop("name"),
                        Prop(
                            name = "values",
                            type =
                                ClassName(
                                    packageName = "kotlin",
                                    "IntArray",
                                ),
                        ),
                    ),
                target = varargTarget(),
            ),
    )
