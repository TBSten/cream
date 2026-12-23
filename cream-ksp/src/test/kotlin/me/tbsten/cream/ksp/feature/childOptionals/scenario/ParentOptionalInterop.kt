package me.tbsten.cream.ksp.feature.childOptionals.scenario

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.INT
import com.squareup.kotlinpoet.KModifier.SEALED
import com.squareup.kotlinpoet.ParameterSpec
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeSpec
import me.tbsten.cream.ParentOptional
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

/**
 * A transitive intermediate sealed type (`Middle`) declaring its own `@ParentOptional`
 * property: not visible on the swept parent and declared by no leaf, so only the
 * intermediate-type sweep can pick it up — with a single `is Middle` branch covering
 * every leaf below it. The leaf's own property keeps being swept as usual.
 */
private fun intermediateOwnPropertyScenario(): SnapshotScenario =
    childOptionals(
        sealedParent =
            sealedInterfaceParent(
                name = "Source",
                children =
                    listOf(
                        objectChild(
                            name = "Other",
                            parent = classNameOf("Source"),
                        ),
                    ),
            ),
        middleWithOwnProperty(),
        leafOfMiddle(),
    )

private fun middleWithOwnProperty(): TypeSpec =
    TypeSpec
        .classBuilder("Middle")
        .addModifiers(SEALED)
        .addSuperinterface(classNameOf("Source"))
        .primaryConstructor(
            FunSpec
                .constructorBuilder()
                .addParameter(
                    ParameterSpec
                        .builder(
                            name = "session",
                            type = STRING,
                        ).addAnnotation(parentOptional())
                        .build(),
                ).build(),
        ).addProperty(
            PropertySpec
                .builder(
                    name = "session",
                    type = STRING,
                ).initializer("session")
                .build(),
        ).build()

private fun leafOfMiddle(): TypeSpec =
    TypeSpec
        .classBuilder("Leaf")
        .superclass(classNameOf("Middle"))
        .addSuperclassConstructorParameter("session")
        .primaryConstructor(
            FunSpec
                .constructorBuilder()
                .addParameter(
                    name = "session",
                    type = STRING,
                ).addParameter(
                    name = "extra",
                    type = INT,
                ).build(),
        ).addProperty(
            PropertySpec
                .builder(
                    name = "extra",
                    type = INT,
                ).initializer("extra")
                .build(),
        ).build()

internal fun parentOptionalInteropScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "parentOptionalRenameRespected" labels
            childOptionals(
                sealedInterfaceParent(
                    name = "Source",
                    children =
                        listOf(
                            childClass(
                                name = "Success",
                                parent = classNameOf("Source"),
                                props =
                                    listOf(
                                        Prop(
                                            name = "data",
                                            paramAnnotation = parentOptional(propertyName = "dataOrNull"),
                                        ),
                                    ),
                            ),
                            objectChild(
                                name = "Loading",
                                parent = classNameOf("Source"),
                            ),
                        ),
                ),
            ),
        "ownershipSplitAcrossAncestors" labels
            childOptionals(
                sealedInterfaceParent(
                    name = "Root",
                    children =
                        listOf(
                            nestedSealed(
                                name = "Middle",
                                parent = classNameOf("Root"),
                                childClass(
                                    name = "Leaf",
                                    parent =
                                        classNameOf(
                                            "Root",
                                            "Middle",
                                        ),
                                    props =
                                        listOf(
                                            Prop(
                                                name = "data",
                                                paramAnnotation = parentOptional(),
                                            ),
                                        ),
                                ),
                            ),
                            objectChild(
                                name = "Other",
                                parent = classNameOf("Root"),
                            ),
                        ),
                ),
            ),
        // An override of a parent-visible property normally gets no accessor, but an explicit
        // @ParentOptional rename must generate the renamed accessor instead of dropping silently.
        "overrideRenameOnParentVisibleProperty" labels
            childOptionals(
                sealedInterfaceParent(
                    name = "Source",
                    abstractProps = listOf(Prop("data")),
                    children =
                        listOf(
                            childClass(
                                name = "Success",
                                parent = classNameOf("Source"),
                                overrides =
                                    listOf(
                                        Prop(
                                            name = "data",
                                            paramAnnotation = parentOptional(propertyName = "dataOrNull"),
                                        ),
                                    ),
                            ),
                            childClass(
                                name = "Failure",
                                parent = classNameOf("Source"),
                                overrides = listOf(Prop("data")),
                            ),
                        ),
                ),
            ),
        "intermediateSealedOwnProperty" labels intermediateOwnPropertyScenario(),
    )
