package me.tbsten.cream.ksp.feature.copyToChildren.scenario

import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.INT
import com.squareup.kotlinpoet.KModifier.DATA
import com.squareup.kotlinpoet.KModifier.SEALED
import com.squareup.kotlinpoet.ParameterSpec
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.TypeSpec
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.dataClass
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
                    name = "value",
                    type = INT,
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
            copyToChildren(
                sealedInterfaceParent(
                    name = "Source",
                    children =
                        listOf(
                            childClass(
                                name = "Child",
                                parent = classNameOf("Source"),
                                extras =
                                    listOf(
                                        Prop(
                                            name = "value",
                                            type = INT,
                                        ),
                                    ),
                            ),
                        ),
                ),
            ),
        "sealedClassParent" labels copyToChildren(sealedClassParent()),
        "nonSealedParentRejected" labels
            copyToChildren(
                dataClass(
                    name = "Source",
                    Prop("name"),
                ),
            ),
    )
