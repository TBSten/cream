package me.tbsten.cream.ksp.feature.parentOptional.scenario

import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.INT
import com.squareup.kotlinpoet.KModifier.DATA
import com.squareup.kotlinpoet.KModifier.SEALED
import com.squareup.kotlinpoet.ParameterSpec
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.TypeSpec
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

private fun sealedClassParent(): TypeSpec =
    TypeSpec
        .classBuilder("Source")
        .addModifiers(SEALED)
        .addType(sealedClassChild())
        .build()

private fun sealedClassChild(): TypeSpec =
    TypeSpec
        .classBuilder("Child")
        .addModifiers(DATA)
        .superclass(classNameOf("Source"))
        .primaryConstructor(
            FunSpec
                .constructorBuilder()
                .addParameter(
                    ParameterSpec
                        .builder(
                            name = "value",
                            type = INT,
                        ).addAnnotation(parentOptional())
                        .build(),
                ).build(),
        ).addProperty(
            PropertySpec
                .builder(
                    name = "value",
                    type = INT,
                ).initializer("value")
                .build(),
        ).build()

internal fun sealedParentKindScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "sealedInterfaceParent" labels
            SnapshotScenario(
                sealedInterfaceParent(
                    name = "Source",
                    children =
                        listOf(
                            childClass(
                                name = "Success",
                                parent = classNameOf("Source"),
                                props = listOf(parentOptionalProp("data")),
                            ),
                            objectChild(
                                name = "Loading",
                                parent = classNameOf("Source"),
                            ),
                        ),
                ),
            ),
        "sealedClassParent" labels SnapshotScenario(sealedClassParent()),
    )
